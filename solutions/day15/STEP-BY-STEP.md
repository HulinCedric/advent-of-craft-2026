# Jour 15 : La vanne au mauvais endroit

Vous allez diagnostiquer une fuite de règle entre le domaine et l'infrastructure. L'objectif n'est pas de modifier le programme, mais de rendre explicite qui décide de quoi.

## 1. Reformulez la règle comme une règle vérifiable

Écrivez les données qui déclenchent la décision, l'ordre de traitement et ce qui arrive lorsque l'eau manque.

```text
L'atelier de réparation passe avant les usages non essentiels.
Avec 30 litres disponibles, cet atelier reçoit 20 litres avant les décorations.
Une zone ne reçoit pas plus que sa demande.
```

*Pourquoi*: garder ces faits ensemble évite qu'une question d'architecture produise une couche sans règle observable.

## 2. Tracez le flux sans suivre les dossiers

Suivez `DistributionEndpoint` jusqu'au port entrant, puis chaque appel du cas d'usage vers les ports sortants.

```csharp
var candidates = await zones.ListDemandingZonesAsync(cancellationToken);
var allocations = DistributionRule.Plan(candidates, request.AvailableLitres);

await zones.SaveAllocationsAsync(allocations, cancellationToken);
await valves.ApplyAsync(allocations, cancellationToken);
await dashboard.NotifyAsync(allocations, cancellationToken);
```

*Pourquoi*: le sens des dépendances compte davantage que les noms des dossiers `PrimaryAdapters` et `SecondaryAdapters`.

**Variation**: utilisez une carte Mermaid ou une liste des appels. Conservez l'adaptateur HTTP à l'entrée, le stockage, les vannes et le tableau de bord à la sortie.

## 3. Comparez le contrat au domaine

Dans `IZoneRepository`, distinguez la liste des zones de toute garantie sur leur ordre.

```csharp
Task<IReadOnlyList<WaterZone>> ListDemandingZonesAsync(
    CancellationToken cancellationToken);
```

L'implémentation SQL trie déjà les zones, mais le contrat ne le garantit pas. Si une autre implémentation renvoie les zones dans un autre ordre, `DistributionRule.Plan` peut changer le résultat.

*Pourquoi*: si l'implémentation technique décide de l'ordre, elle porte une règle métier implicitement.

**Détour dangereux — Se fier au tri SQL**: remplacer SQLite ou changer son ordre rendrait le comportement du domaine dépendant de l'adaptateur.

Dans votre proposition, précisez où cette priorité doit être garantie : par une règle du domaine ou par un contrat explicite du port. Justifiez votre choix sans modifier l'application.

## 4. Proposez une décision et le test qui la protège

Une décision de référence : le dépôt lit et traduit les zones, rien de plus, et le domaine décide de l'ordre de service. L'ordre quitte le `ORDER BY` pour entrer dans `DistributionRule`, et le port n'a plus de garantie implicite à tenir.

Le test qui protège la règle ne passe pas par SQLite. Il donne les zones au domaine **dans le mauvais ordre** :

```csharp
[Theory]
//          disponible  réparation  décorations
[InlineData(30,         20,         10)]   // pénurie partielle
[InlineData(15,         15,         0)]    // pénurie sévère
[InlineData(100,        20,         40)]   // pas de pénurie
public void Repair_workshop_is_served_before_non_essential_uses_whatever_the_input_order(
    int availableLitres, int expectedRepair, int expectedDecorations)
{
    var decorations = new WaterZone("decorations", "Atelier de décorations", 40, ZonePriority.NonEssential);
    var repair = new WaterZone("network-repair", "Atelier de réparation du réseau", 20, ZonePriority.RepairWorkshop);

    var allocations = DistributionRule.Plan([decorations, repair], availableLitres);

    Assert.Equal(expectedRepair, allocations.SingleOrDefault(a => a.ZoneId == "network-repair")?.Litres ?? 0);
    Assert.Equal(expectedDecorations, allocations.SingleOrDefault(a => a.ZoneId == "decorations")?.Litres ?? 0);
}
```

Écrit aujourd'hui, ce test est rouge sur les deux cas de pénurie : avec 30 litres, les décorations sont servies d'abord. Le cas sans pénurie passe déjà, et c'est normal. Les deux autres passeront dès que le domaine portera l'ordre.

*Pourquoi*: le test porte le nom de la règle, pas de la plomberie. Changer de base de données ou de système de vannes ne peut ni le faire passer ni le faire échouer.

**Variation**: faire du port un contrat explicite, « zones déjà ordonnées pour la distribution », protégé par un test de l'adaptateur. C'est défendable si vous le justifiez, mais chaque nouvel adaptateur doit alors réimplémenter la règle.

**Détour dangereux : déplacer le `OrderBy` sans test.** Retirer le tri du dépôt seul casse la règle : sans `ORDER BY`, les zones reviennent dans l'ordre d'insertion. Le tri du domaine et son test partent ensemble.

## Pour aller plus loin

Vous avez quelques minutes de plus ? Poussez la proposition jusqu'au modèle du domaine.

Si le domaine décide de l'ordre, il peut aussi décider de **qui participe**. Aujourd'hui, `WaterZone` mélange une zone (stable) et sa demande du moment, et le filtre « demande > 0 » existe deux fois : un `WHERE` en SQL et un `continue` dans `DistributionRule`.

```csharp
public sealed class DemandingZones : IEnumerable<DemandingZone>
{
    public static DemandingZones From(IEnumerable<WaterZone> zones) => ...; // ne garde que les zones qui demandent, triées en ordre de service
}

public static IReadOnlyList<WaterAllocation> Plan(DemandingZones demands, int availableLitres)
```

- **Le compilateur protège la règle** : `Plan` n'accepte plus une liste quelconque, le seul chemin d'entrée trie lui-même.
- **Une catégorie plutôt qu'un entier** : `ZonePriority { NonEssential = 0, RepairWorkshop = 1 }` cache l'ordre dans des valeurs numériques. Une liste explicite, de la première catégorie servie à la dernière, se lit comme la règle métier. Changer l'ordre ne touche alors qu'une ligne, et une catégorie oubliée est une erreur, pas une supposition.
- **La responsabilité de l'adaptateur se réduit** : `ListDemandingZonesAsync` devient `ListZonesAsync`, car « demandeuse » est une notion métier.

*Pourquoi*: chaque type porte une règle que le brief demande de protéger. C'est plus de types pour un petit domaine, et c'est le prix d'une règle qu'aucun adaptateur ne peut plus casser.

## Partagez votre expérience

- Où l'architecture semblait-elle correcte alors que son contrat restait encore ambigu ?
- Quel compromis avez-vous proposé entre priorité dans le domaine et garantie dans le port ?
- Qu'est-ce qui vous a surpris dans la distinction entre adaptateur technique et règle métier ?

## Ce qu'il faut retenir

- Reformulez la règle métier en données vérifiables avant de dessiner l'architecture.
- Distinguez les ports des adaptateurs en suivant le sens des dépendances.
- Dans votre proposition, justifiez où garantir la priorité sans dépendre implicitement du tri SQL.
