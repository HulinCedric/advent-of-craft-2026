# Jour 04 : Mesurer l'impact d'un appel distant sur l'application de surveillance du réseau d'eau

Le rapport donne les bonnes pressions et les bonnes dates. Quand on modifie le code, qu’est-ce qui s’améliore : sa lisibilité, sa vitesse, ou les deux ? Mesurez le même rapport avant et après pour faire la différence.

## Étape 1 : Choisir des volumes réalistes

Depuis le dossier de départ C#, lancez les tests, puis mesurez le rapport à trois tailles. Dans votre application, choisissez ces tailles d’après l’usage : un petit réseau, une charge habituelle et une pointe plausible.

```shell
dotnet test
dotnet run --project tools/MeasureBaseline -- 10
dotnet run --project tools/MeasureBaseline -- 100
dotnet run --project tools/MeasureBaseline -- 1000
```

Gardez la durée médiane des dix exécutions et les compteurs d’un rapport pour chaque taille. La liste des stations est chargée une fois dans les trois cas. Les appels unitaires, eux, passent de 10 à 100 puis à 1 000.

Notez ces résultats dans un `bench.md` à côté du code, une section par état du code. Vous le compléterez après chaque changement. Un exemple pour 1 000 stations :

```markdown
## Avant toute modification

Stations: 1000
Median duration: 15622.95 ms
Repository calls: 1
Single measurement calls: 1000
Batch measurement calls: 0
```

## Étape 2 : Changer ce qui coûte un appel

Dans `GetHealthReport`, remplacer le `foreach` par un `Select` changerait la forme du code. Tant que la lecture distante reste dans la boucle, le compteur ne bougera pas. Chargez plutôt les mesures en une fois :

```csharp
        var stations = repository.GetAll();
        var measurements = repository.GetLatestMeasurements(
            stations.Select(station => station.Id).ToArray());
```

Pour construire les lignes, parcourez **les stations** et cherchez chaque mesure par identifiant dans le dictionnaire. Si vous parcourez les mesures, une station sans relevé disparaît. Testez le cas où la première station n’a pas de mesure et la seconde en a une : les deux noms doivent rester dans l’ordre, la première ligne avec une pression de `0` et une date `null`.

```csharp
    [Fact]
    public void Keeps_station_names_and_order_when_only_some_have_measurements()
    {
        var dry = new Station(Guid.NewGuid(), "Dry station");
        var pumping = new Station(Guid.NewGuid(), "Pumping station");
        var recordedAt = new DateTimeOffset(2026, 12, 24, 8, 0, 0, TimeSpan.Zero);
        var repository = new FakeStationRepository(
            [dry, pumping],
            new Dictionary<Guid, Measurement> { [pumping.Id] = new(pumping.Id, 4.2, recordedAt) });

        var report = new StationHealthService(repository).GetHealthReport();

        Assert.Equal(
            new[] { new StationHealth(dry.Name, 0, null), new StationHealth(pumping.Name, 4.2, recordedAt) },
            report);
    }
```

**Attention : paralléliser n’est pas supprimer.** Demandez « plus rapide » à une IA sans autre critère, elle lancera volontiers les lectures unitaires en parallèle (`Parallel.ForEach`, `AsParallel()`). La médiane baisse, mais le compteur reste à 1 000 appels unitaires, et le service distant les reçoit maintenant presque tous en même temps. Le temps d’attente diminue, la consommation de ressources ne baisse pas : le gain se mesure au nombre d’appels.

## Étape 3 : Rejouer le même benchmark

Relancez les tests et les trois commandes de mesure de l’étape 1, avec la même configuration. Ajoutez une section à `bench.md` et comparez les médianes à volume égal. Par exemple, sur un poste de développement :

| Stations | Médiane, avant → après | Chargements de la liste, avant → après | Appels unitaires, avant → après | Appels groupés, avant → après |
|---:|---:|---:|---:|---:|
| 10 | 171 ms → 31 ms | 1 → 1 | 10 → 0 | 0 → 1 |
| 100 | 1 576 ms → 32 ms | 1 → 1 | 100 → 0 | 0 → 1 |
| 1 000 | 15 623 ms → 32 ms | 1 → 1 | 1 000 → 0 | 0 → 1 |

Vos durées dépendent de votre machine ; les compteurs, non.

Regardez aussi les médianes d’une taille à l’autre. Avant, elles grandissaient avec le nombre de stations. Après, elles restent à peu près les mêmes à 10, 100 et 1 000 stations : le rapport fait deux appels distants, quelle que soit la taille du réseau. Une durée qui ne dépend plus du volume, c’est la signature d’un N+1 supprimé.

Une durée plus courte ne prouve pas à elle seule que les appels ont disparu. Les compteurs le montrent ; les tests vérifient que le rapport reste juste. Vous pouvez vous arrêter ici.

Pour comparer aussi le temps de calcul et les allocations, exécutez BenchmarkDotNet avant et après la modification :

```shell
dotnet run -c Release --project benchmarks/WaterNetwork.Benchmarks
```

Ce benchmark ne simule pas la latence distante. Comparez ses résultats entre eux, pas avec les durées de `MeasureBaseline`.

## Pour aller plus loin

Encore cinq minutes ? Donnez un nom à la construction d’une ligne. `StationHealth.From` dit ce qu’on fabrique et rassemble les deux valeurs par défaut au même endroit :

```csharp
    public static StationHealth From(Station station, Measurement? measurement)
        => new(station.Name, measurement?.Pressure ?? 0, measurement?.RecordedAt);
```

Relancez les tests. Les compteurs doivent rester identiques : cette fois, le gain recherché est de comprendre le code à la lecture.

## Vous devriez arriver à

Les modèles (`Models.cs`) :

```csharp
namespace WaterNetwork;

public sealed record Station(Guid Id, string Name);
public sealed record Measurement(Guid StationId, double Pressure, DateTimeOffset RecordedAt);
public sealed record StationHealth(string StationName, double Pressure, DateTimeOffset? RecordedAt)
{
    public static StationHealth From(Station station, Measurement? measurement)
        => new(station.Name, measurement?.Pressure ?? 0, measurement?.RecordedAt);
}
```

Le service (`StationHealthService.cs`) :

```csharp
namespace WaterNetwork;

public sealed class StationHealthService(IStationRepository repository)
{
    public IReadOnlyList<StationHealth> GetHealthReport()
    {
        var stations = repository.GetAll();
        var measurements = repository.GetLatestMeasurements(
            stations.Select(station => station.Id).ToArray());

        return stations
            .Select(station => StationHealth.From(station, measurements.GetValueOrDefault(station.Id)))
            .ToList();
    }
}
```

Solutions : [C#](../../solutions/day04/csharp) · [Java](../../solutions/day04/java) · [Kotlin](../../solutions/day04/kotlin) · [TypeScript](../../solutions/day04/typescript) · [Python](../../solutions/day04/python)

## Partagez votre expérience

- Quel résultat vous a fait changer d’avis sur le code ?
- Quel refactoring garderiez-vous même si le chronomètre ne bougeait pas ? Pourquoi ?

## Récap

**À retenir :**

1. Mesurez à des volumes différents et réalistes pour votre application.
2. Utilisez un benchmark avant et après un refactoring pour évaluer son effet.
3. Un refactoring peut changer la forme du code, améliorer un nom, révéler une intention ou augmenter les performances. Choisissez votre critère de réussite en fonction du gain recherché.
