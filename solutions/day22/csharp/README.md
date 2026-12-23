# The Last Litre (C#)

**Requirements:** .NET SDK 10 (`dotnet --version`).

From this folder:

```bash
dotnet test                                        # example tests and properties (FsCheck on xUnit)
dotnet run --project src/WaterNetwork              # tonight's network, then 10,000 simulated winter nights
dotnet run --project src/WaterNetwork -- 100000    # a longer winter
```

One test class: `dotnet test --filter "FullyQualifiedName~WaterAgreementProperties"`.

- Your properties go in `tests/WaterNetwork.Tests/WaterAgreementProperties.cs`. The generators are ready in
  `Generators.cs`: a `[Property]` method asks for a `Reservoir`, some `Proposals` or a whole `WaterNetwork` as a
  parameter. A property can take several parameters, of the same type or not.
- When a property fails, FsCheck prints the **Original** input, then the **Shrunk** one: a smaller input that still
  breaks the rule. Start from that one. The next run draws new inputs; to replay the same failure, copy the pair of
  numbers at the end of the "Falsifiable" line: `[Property(Replay = "(123,456)")]`.
- Keep the signatures of `Distribution.Distribute(int, IReadOnlyList<AllocationProposal>)` and
  `ChristmasTown.Night(WaterNetwork)`: the simulator calls the first one. The simulator itself
  (`src/WaterNetwork/Simulation/`) is not part of the exercise.
- FsCheck documentation: https://fscheck.github.io/FsCheck/

---

**Prérequis :** SDK .NET 10 (`dotnet --version`).

Depuis ce dossier :

```bash
dotnet test                                        # tests par exemples et propriétés (FsCheck sur xUnit)
dotnet run --project src/WaterNetwork              # le réseau de cette nuit, puis 10 000 nuits d'hiver simulées
dotnet run --project src/WaterNetwork -- 100000    # un hiver plus long
```

Une seule classe de tests : `dotnet test --filter "FullyQualifiedName~WaterAgreementProperties"`.

- Vos propriétés vont dans `tests/WaterNetwork.Tests/WaterAgreementProperties.cs`. Les générateurs sont prêts dans
  `Generators.cs` : une méthode `[Property]` demande un `Reservoir`, des `Proposals` ou un `WaterNetwork` complet en
  paramètre. Une propriété peut prendre plusieurs paramètres, du même type ou non.
- Quand une propriété échoue, FsCheck affiche l'entrée d'origine (**Original**), puis l'entrée réduite (**Shrunk**) :
  une entrée plus petite qui casse encore la règle. Partez de celle-là. Le prochain lancement tire de nouvelles
  entrées ; pour rejouer le même échec, copiez les deux nombres à la fin de la ligne « Falsifiable » :
  `[Property(Replay = "(123,456)")]`.
- Gardez les signatures de `Distribution.Distribute(int, IReadOnlyList<AllocationProposal>)` et de
  `ChristmasTown.Night(WaterNetwork)` : le simulateur appelle la première. Le simulateur lui-même
  (`src/WaterNetwork/Simulation/`) ne fait pas partie de l'exercice.
- Documentation de FsCheck : https://fscheck.github.io/FsCheck/
