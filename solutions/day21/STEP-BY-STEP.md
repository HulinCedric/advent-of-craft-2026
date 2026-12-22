# Jour 21 : Une nouvelle brèche dans l'architecture du réseau d'eau

Vous allez ajouter une règle qui révèle une fuite de modèle entre deux contexts, puis traduire les données à la frontière. Le but n'est pas de remplacer les alertes : il faut protéger le modèle du tableau de bord sans changer son comportement.

## 1. Vérifiez que les tests voient tout, sauf cette fuite

Lancez les tests de départ et lisez les règles d'architecture. Elles protègent les couches de la distribution d'eau, mais leur périmètre ne couvre pas encore le domaine du tableau de bord.

```bash
dotnet test
```

*Pourquoi*: une suite verte ne garantit que les frontières qu'elle sélectionne explicitement.

**Détour dangereux** : une règle qui ne sélectionne aucun type peut échouer sans montrer quelle dépendance elle a trouvée. Couvrir les sous-namespaces avec `ResideInNamespaceMatching`.

## 2. Faites échouer une règle pour le tableau de bord

Ajoutez une règle qui prend tous les types du domaine `XmasTown.Dashboard.Domain` et les interdit de dépendre de `XmasTown.WaterDistribution`.

```csharp
[Fact]
public void Dashboard_domain_does_not_depend_on_water_distribution() =>
    Types().That().Are(DashboardDomain)
        .Should().NotDependOnAny(WaterDistribution)
        .Check(Architecture);
```

Le test doit échouer sur `AllocationNotificationPolicy`, qui importe `WaterAllocation` depuis la distribution.

*Pourquoi*: écrivez d'abord la frontière attendue, puis laissez la dépendance existante produire une preuve rouge.

**Variation** : en Java, Kotlin ou Python, utilisez ArchUnit, Konsist, `import-linter` ou le contrat équivalent de votre stack. Limitez la règle au domaine du tableau de bord ou étendez-la à tous ses sous-domaines.

## 3. Donnez au tableau de bord son modèle local

Remplacez les types de la distribution dans `AllocationNotificationPolicy` par un modèle propre au tableau de bord. Dans la référence C#, `ZoneSupply` porte les informations nécessaires à une notification.

```csharp
public sealed class AllocationNotificationPolicy
{
    public IReadOnlyList<Notification> ForSupplies(
        IReadOnlyList<ZoneSupply> supplies) =>
        supplies.Select(supply => new Notification(
            supply.Zone,
            supply.Litres,
            supply.Priority)).ToArray();
}

public sealed record ZoneSupply(string Zone, int Litres, string Priority);
```

*Pourquoi*: deux contextes peuvent partager des informations sans partager leurs types internes.

**Détour dangereux — Déplacer dans `Shared`** : déplacer `WaterAllocation` dans un espace commun rendrait les dépendances moins visibles sans restaurer l'indépendance des contextes.

## 4. Traduisez dans l'adaptateur aval

Faites traduire `WaterAllocation` en `ZoneSupply` dans `ConsoleDashboardNotifier`, qui implémente le port de la distribution d'eau.

```csharp
public Task NotifyAsync(
    IReadOnlyList<WaterAllocation> allocations,
    CancellationToken cancellationToken)
{
    var supplies = allocations
        .Select(allocation => new ZoneSupply(
            allocation.ZoneName,
            allocation.Litres,
            allocation.Priority.ToString()))
        .ToArray();

    foreach (var notification in policy.ForSupplies(supplies))
    {
        output.WriteLine(
            $"Tableau de bord : {notification.Zone}, {notification.Litres} L ({notification.Priority})");
    }

    return Task.CompletedTask;
}
```

Retirez la référence du projet du domaine Dashboard vers la distribution. Lancez toute la suite : les tests fonctionnels doivent rester verts et le texte affiché doit rester identique.

*Pourquoi*: la traduction appartient à l'adaptateur aval, au point où un contexte reçoit les données de l'autre.

**Détour dangereux** : traduire dans le domaine ou l'application de la distribution changerait son port et ferait dépendre l'autre sens de l'architecture.

## Pour aller plus loin

Vous avez quelques minutes de plus ? Protégez aussi le sens inverse.

Ajoutez une règle qui interdit à la distribution d'eau de dépendre de `XmasTown.Dashboard`. Dans C#, sélectionnez `WaterDistribution` et interdisez `DashboardContext`.

```csharp
[Fact]
public void Water_distribution_does_not_depend_on_dashboard() =>
    Types().That().Are(WaterDistribution)
        .Should().NotDependOnAny(DashboardContext)
        .Check(Architecture);
```

*Pourquoi*: une règle entre deux contextes doit pouvoir empêcher les deux sens de dépendance.

## Code final C#

Vous devriez terminer avec ces fichiers principaux. Les noms et types peuvent varier selon votre stack.

### `src/XmasTown.Dashboard.Domain/AllocationNotificationPolicy.cs`

```csharp
namespace XmasTown.Dashboard.Domain;

public sealed class AllocationNotificationPolicy
{
    public IReadOnlyList<Notification> ForSupplies(
        IReadOnlyList<ZoneSupply> supplies) =>
        supplies.Select(supply => new Notification(
            supply.Zone,
            supply.Litres,
            supply.Priority)).ToArray();
}

public sealed record ZoneSupply(string Zone, int Litres, string Priority);

public sealed record Notification(string Zone, int Litres, string Priority);
```

### `src/XmasTown.Dashboard.Adapters/ConsoleDashboardNotifier.cs`

```csharp
using XmasTown.Dashboard.Domain;
using XmasTown.WaterDistribution.Domain;
using XmasTown.WaterDistribution.Domain.SecondaryPorts;

namespace XmasTown.Dashboard.Adapters;

public sealed class ConsoleDashboardNotifier(TextWriter output) : IDashboardNotifier
{
    private readonly AllocationNotificationPolicy policy = new();

    public Task NotifyAsync(
        IReadOnlyList<WaterAllocation> allocations,
        CancellationToken cancellationToken)
    {
        var supplies = allocations
            .Select(allocation => new ZoneSupply(
                allocation.ZoneName,
                allocation.Litres,
                allocation.Priority.ToString()))
            .ToArray();

        foreach (var notification in policy.ForSupplies(supplies))
        {
            output.WriteLine(
                $"Tableau de bord : {notification.Zone}, {notification.Litres} L ({notification.Priority})");
        }

        return Task.CompletedTask;
    }
}
```

### `tests/XmasTown.Tests/ArchitectureTests.cs`

```csharp
    [Fact]
    public void Dashboard_domain_does_not_depend_on_water_distribution() =>
        Types().That().Are(DashboardDomain)
            .Should().NotDependOnAny(WaterDistribution)
            .Check(Architecture);

    [Fact]
    public void Water_distribution_does_not_depend_on_dashboard() =>
        Types().That().Are(WaterDistribution)
            .Should().NotDependOnAny(DashboardContext)
            .Check(Architecture);
```

Solutions par stack : [C#](../../solutions/day21/csharp), [Java](../../solutions/day21/java), [Kotlin](../../solutions/day21/kotlin), [Python](../../solutions/day21/python), [TypeScript](../../solutions/day21/typescript).

## Partagez votre expérience

- À quel moment avez-vous réalisé que la suite verte ne disait pas que tous les contextes étaient protégés ?
- Où avez-vous placé la traduction, et pourquoi cet endroit appartient-il à ce contexte ?
- Qu'est-ce qui vous a surpris dans la différence entre partager des informations et partager un modèle ?

## Vous pouvez supposer que l'IA a été utilisée correctement si

- Vous lui avez demandé de révéler la dépendance avec une règle rouge avant de corriger.
- Vous avez vérifié que le modèle du tableau de bord ne réutilise aucun type de la distribution.
- Vous avez gardé le port et les tests fonctionnels inchangés.
- Vous avez lancé toute la suite après la traduction.

## Ce qu'il faut retenir

- Une suite verte ne protège que les frontières qu'elle couvre explicitement.
- Chaque contexte garde son propre modèle métier.
- La traduction appartient à l'adaptateur aval.
