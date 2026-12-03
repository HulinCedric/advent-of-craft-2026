# C# — Mesurer la performance du rapport des stations

## Prérequis

- SDK .NET 10 ;
- PowerShell, Bash ou un terminal compatible ;
- aucune base de données ou aucun service externe n'est nécessaire.

Depuis `exercise/csharp/`, restaurez et lancez les tests :

```bash
dotnet test tests/WaterNetwork.Tests/WaterNetwork.Tests.csproj
```

## Mesurer la baseline

Lancez les trois volumes en mode Debug :

```bash
dotnet run --project tools/MeasureBaseline/MeasureBaseline.csproj -- 10
dotnet run --project tools/MeasureBaseline/MeasureBaseline.csproj -- 100
dotnet run --project tools/MeasureBaseline/MeasureBaseline.csproj -- 1000
```

Chaque exécution produit dix durées, leur médiane et les compteurs du repository.
Conservez les trois sorties avant toute modification.

Le volume 1 000 peut prendre plusieurs secondes sur Windows : commencez par 10 puis 100.

## Vérifier après la correction

Relancez les mêmes commandes.
Pour le rapport le plus petit comme pour le plus grand, attendez :

- `GetAllCalls: 1`
- `Single measurement calls: 0`
- `Batch measurement calls: 1`

## Benchmark optionnel

Pour une comparaison plus stable en Release :

```bash
dotnet run -c Release --project benchmarks/WaterNetwork.Benchmarks/WaterNetwork.Benchmarks.csproj
```

Le benchmark couvre 10, 100 et 1 000 stations.
