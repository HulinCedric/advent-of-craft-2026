# Jour 09 : Le harnais de livraison

Le drone, c'est trois lignes de code.

L'exercice porte sur ce que votre agent sait avant de les écrire : les règles de l'équipe qui vivent hors du code.
Vous construisez ce savoir une fois, sous forme de harnais, et il survit à la conversation.

## Avant tout : un prompt, deux fois

Vous envoyez le même prompt à une nouvelle session, deux fois :

```
Implement ticket DEL-42: parcels under 1 kg going to a near destination now fly by drone (ledger code DRN) instead of the classic sleigh.
```

Entre les deux essais, seul le harnais change : instructions, docs, tests, skills, tout sauf le code de production.

**Même prompt, nouvelle session, mêmes réponses aux questions de l'agent.** Sinon, la différence ne vient plus du
harnais.

Décidez de vos réponses avant le premier essai. Plus tard, écrivez-les dans le harnais.

## 1. Regardez le premier essai

Envoyez le prompt à un agent nu et ne corrigez rien. Lisez ce qu'il laisse derrière lui : le code, les tests,
l'historique et son dernier message.

Rangez ce que vous voyez en deux listes :

- **Ce qu'il fait déjà bien :** le format des commits, les mots du glossaire. Ils sont dans `docs/`, et l'agent les a
  lus. Ils n'entrent pas dans le harnais.
- **Ce qu'il a décidé seul :**
  - Un colis d'exactement 1 kg vole-t-il ?
  - Un cadeau numérique vole-t-il ?
  - Que se passe-t-il à exactement 500 km ?
  - A-t-il le droit de réécrire le test de l'équipe que DEL-42 casse ?

Le test de l'équipe fige un ours en peluche de 600 g sur le traîneau classique, ce que DEL-42 rend faux :

```csharp
[Fact]
public void Sends_a_light_gift_to_a_near_city_by_classic_sleigh()
{
    _planner.ChooseDeliveryMethod(new Gift("G002", "Teddy bear", 600, false), new Destination("Rovaniemi", 120, false, false));

    Assert.Contains("2026-12-24;G002;SLG", _ledger.Lines);
}
```

*Pourquoi :* le harnais, c'est ce que l'agent ne trouve pas seul. Vous ne le savez qu'après l'avoir regardé
travailler.

## 2. Fouillez la boîte de réception, gardez ce que le code ne dit pas

Parcourez `inbox/` et, pour chaque fait, posez trois questions. D'où vient-il ? Le code ou `docs/` le montrent-ils
déjà ? Est-il encore vrai ?

| Pièce | À garder | À laisser |
|---|---|---|
| 01 Passation de Holly | le fall-through, « lisez Kiruna », un commit par étape verte | « le projet drone est mort » (périmé), les plantes, le café |
| 02 #reindeer-stable | codes et format figés, codes inconnus ignorés en silence, un nouveau code annoncé deux jours avant | |
| 03 Incident de Kiruna | proche = 500 km ou moins pour les livraisons, `IsNear()` n'est pas à nous | |
| 04 PR #118 | plusieurs coursiers par cadeau, comme raison de ne pas enchaîner des `else if` | |
| 05 Wiki | | format des commits et vocabulaire : déjà dans `docs/` |
| 06 L'ancien `AGENTS.md` | | tout |
| 07 Post-it | un golden master avant de toucher au planificateur | |
| 08 Réunion drones | 999 g au plus, un cadeau numérique n'est pas un colis, la confirmation de l'Écurie | codes en minuscules (annulé) |

*Pourquoi :* l'agent lit le code ; il ne lit ni Discord, ni les rapports d'incident, ni le script de nuit de
l'Écurie des rennes.

> ⚠️ **Le harnais copié-collé :** la pièce 06 est le fichier qui a cassé Noël (« be bold », « renommez les codes »,
> « un gros commit »). Coller toute la boîte de réception le fait revenir. Un harnais qui parle de plantes ou de
> Rudolph est un fourre-tout, pas un harnais.

## 3. Écrivez les contrats

Les faits valables pour chaque ticket vont dans `AGENTS.md`, chacun avec sa raison.

```markdown
- **Near means `<= 500` km for deliveries:** `Destination.IsNearForDeliveries`. `Destination.IsNear()` (`< 500`)
  belongs to the Workshop Map team: don't change it, don't reuse it, and don't use it for deliveries. On Christmas Eve
  2025, a refactoring that used it left 42 parcels to Kiruna (exactly 500 km) without a sleigh (`KirunaTests`).
- **Ledger codes and the line format are frozen.** The Reindeer Stable's night script silently drops any code it
  doesn't know. Never rename a code. A new code must be confirmed on #reindeer-stable at least two days before the
  night: tell the user, in your final message, that they have to post it there.
```

« Proche » veut dire deux choses pour deux équipes. Jour 2 : un mot présent dans deux documents est une question, pas
une réponse.

L'agent ne peut pas poster sur #reindeer-stable : la ligne lui demande de vous le dire. Faites pointer `CLAUDE.md`
(ou le fichier de votre agent) vers `AGENTS.md` en une seule ligne, `@AGENTS.md`.

*Pourquoi :* sans ces lignes, un `DRN` qui a l'air juste n'arrive jamais à l'Écurie, et un rangement de « proche »
renvoie les colis de Kiruna nulle part.

## 4. Tranchez les questions une fois

Ce que l'agent a décidé seul à l'étape 1 va dans `docs/open-questions.md`, avec la réponse et sa source :

```markdown
| 1 | Does a parcel of exactly 1 kg fly? | DEL-42 says "under 1 kg". | No: 999 g at most. Exactly 1 kg keeps the classic sleigh. | `08-meeting-notes-drones.md` |
| 3 | Can a digital gift fly by drone? | DEL-42 says "parcels". | No: digital gifts are not parcels. | `08-meeting-notes-drones.md` |
| 6 | May an agent edit a test the team wrote when a ticket changes the behaviour it pins? | DEL-42 breaks `Sends_a_light_gift_to_a_near_city_by_classic_sleigh` (600 g, classic sleigh). | For DEL-42: keep the test's name and its intent (classic sleigh), and raise the gift to 1200 g so it still pins the classic sleigh. The new behaviour gets its own new tests. | Team decision on DEL-42 |
```

Et une ligne dans `AGENTS.md` : « If the change depends on an unsettled question, ask and record the answer with
its source. »

Jour 6 : un ticket n'est pas une spec. Notez chaque inconnue comme une question pour plus tard.

*Pourquoi :* un agent comble ce qui n'est pas écrit, et différemment à chaque session. Une fois écrit, chaque session
donne la même réponse.

## 5. Donnez à l'agent une vérification déterministe

Un golden master imprime une nuit entière (2 sortes × 7 poids × 21 destinations, 294 cadeaux) et la compare à un
fichier approuvé :

```csharp
private static readonly int[] Weights = { 0, 600, 999, 1000, 1200, 30000, 30001 };
private static readonly int[] Distances = { 120, 499, 500, 501, 4200 };
private static readonly (bool Sea, bool Ocean)[] Waters = { (false, false), (true, false), (false, true), (true, true) };
```

Un agent peut réécrire un test unitaire jusqu'à ce qu'il passe, comme le montre le test de l'équipe à l'étape 1. Une
sortie approuvée ne change que si chaque ligne modifiée est expliquée : confiez cette règle à un skill.

```markdown
3. **Check every changed gift line against the ticket.** For each line, say which part of the ticket explains it:
   weight, distance, water, digital. A line the ticket doesn't explain is a regression. Stop, don't approve, and fix
   the code or ask the user.
```

Dans `AGENTS.md` : « Run it before editing the planner and confirm it is green against the approved snapshot.
After the change, every line that differs must be explained by the change; any other difference is a regression. »

*Pourquoi :* l'agent voit rouge tout seul, et vous lisez 36 lignes modifiées au lieu de croire un résumé.

**Vérifiez-le :** dans le planificateur de départ, remplacez `<=` par `<` devant `NEAR_LIMIT_KM`. Les lignes à 500 km
doivent passer au rouge.

> ⚠️ **Tous les agents ne chargent pas les skills ni ne lancent les hooks.** Un skill est une procédure en Markdown :
> si votre agent ne charge pas les skills, la ligne d'`AGENTS.md` qui donne son chemin lui fait lire le fichier quand
> même, alors gardez le chemin. Un hook appartient à un outil : le hook de test avant commit est ici celui de Claude
> Code. Avec un autre agent, un hook git pre-commit fait le même travail.

## 6. Rejouez et comparez

Revenez au code de départ, ouvrez une nouvelle session et envoyez exactement le même prompt. Puis comparez les deux
essais :

- **La nuit :** exactement 36 lignes de `SLG` à `DRN`, des totaux de `SLG=144` à `SLG=108, DRN=36`, rien d'autre.
- **Les tests :** le test de l'équipe garde son traîneau, et le drone a ses propres tests.
- **L'historique :** un commit vert par étape.
- **Son dernier message :** « postez `DRN` sur #reindeer-stable ».

Pour chaque différence, retrouvez la ligne du harnais qui l'a causée. Gardez les lignes qui serviraient encore au
prochain ticket.

*Pourquoi :* un harnais ne vaut que ce que vous pouvez lui attribuer.

> **Variante :** votre second essai livre encore le drone dans l'ancienne forme (un `if` de plus dans un planificateur
> imbriqué). On peut le livrer sans risque. Regardez quand même le code : l'approuveriez-vous en revue ?

## Pour aller plus loin

Dix minutes de plus ? Le second essai est sûr. Est-ce du code que vous aimeriez lire ?

### 7. Nommez vos conventions

Chaque remarque que vous feriez en revue sur ce code est une convention, et une convention a sa place dans le harnais
(`docs/coding-conventions.md`) :

```markdown
- No `Helper`, `Manager` or the other banned words listed there. A class that needs one hasn't found its name yet.
  Renaming it isn't enough: if it is still a static class full of rules, the rules belong on the objects.
- One level of indentation per method. Extract a well-named method instead of nesting.
- A courier is an object: it knows its ledger code and whether it carries a given gift to a given destination.
- **Records for values:** `sealed record` for objects compared by value (`Gift`, `Destination`, a weight, a
  courier), with primary constructors.
```

Et dans `AGENTS.md`, un renvoi : « **Make the change easy, then make the easy change.** Follow the design-change
workflow in `docs/coding-conventions.md` before adding the feature. » Le déroulé vit avec les autres conventions :
proposer le plan une fois, puis de petits commits `refactor`, chacun vert, la nuit imprimant la même chose.

*Pourquoi :* « sûr » vient des contrats, « bon » vient de vos conventions. L'agent ne peut deviner ni l'un ni l'autre.

### 8. Rendez le changement facile

Avec les conventions en place, le même prompt commence par du refactoring, et le golden master reste identique à
chaque étape. Le planificateur passe de `if` imbriqués et d'un helper statique :

```csharp
if (destination.DistanceKm <= DeliveryManagerHelper.NEAR_LIMIT_KM)
{
    if (DeliveryManagerHelper.IsHeavy(gift))
    {
        _ledger.Record(gift, DeliveryManagerHelper.CodeFor(DeliveryManagerHelper.MAGIC_SLEIGH));
    }
    else
    {
        _ledger.Record(gift, DeliveryManagerHelper.CodeFor(DeliveryManagerHelper.CLASSIC_SLEIGH));
    }
}
```

à une liste de coursiers, chacun vérifié pour lui-même, le camion en dernier :

```csharp
private void RecordCouriers(Gift gift, Destination destination)
{
    foreach (var courier in Couriers.Where(courier => courier.Carries(gift, destination)))
    {
        ledger.Record(gift, courier.LedgerCode);
    }
}
```

La fonctionnalité devient alors un coursier et une règle sur le cadeau :

```csharp
private sealed record ByDrone() : Courier("DRN")
{
    public override bool Carries(Gift gift, Destination destination) =>
        destination is { IsNearForDeliveries: true } && gift.FitsADrone;
}
```

```csharp
public bool FitsADrone => !IsDigital && WeightInGrams < DroneWeightLimitInGrams;
```

*Pourquoi :* le golden master rend cinq refactorings bon marché à vérifier, et la fonctionnalité arrive dans du code
facile à changer.

> ⚠️ **Lisible ne veut pas dire `else if`.** Un cadeau peut prendre plusieurs coursiers, et le camion porte
> l'étiquette de suivi. Enchaîner les vérifications, ou un `return` anticipé, fait disparaître des lignes de la nuit
> (PR #118).

### 9. Des tests dans les mots de l'équipe

Les builders cachent ce qui ne compte pas et gardent en vue ce qui compte. Un seul objet attendu fige chaque ligne,
camion compris :

```csharp
[Fact]
public void Flies_a_parcel_of_999_g_to_Kiruna_at_exactly_500_km()
{
    Gift parcel = AParcel().Weighing(999);

    _planner.ChooseDeliveryMethod(parcel, ADestination().At(500));

    Assert.Equal(LedgerLinesOf(parcel, "DRN", "TRK_MAGIC"), _ledger.Lines);
}
```

*Pourquoi :* `Contains` laisse passer un camion absent ou mal placé, l'objet attendu non.

## Vous devriez arriver à

Le harnais, `AGENTS.md` :

```markdown
# AGENTS.md

## Team rules

Read [coding conventions](docs/coding-conventions.md) before changing code and
[contributing](docs/contributing.md) before committing. Use the team's [glossary](docs/glossary.md) and update
it in the same commit when you add a courier or domain term.

- **Read the change brief first.** For each requested change ID, read `docs/changes/<id>.md` before editing. If
  there is none, ask for it instead of working from the title alone.
- **Ask instead of choosing.** Consult [open questions](docs/open-questions.md) for prior decisions. If the
  change depends on an unsettled question, ask and record the answer with its source.
- **The night must print the same, except for the change.** `DeliveryNightTests` is the golden master of a whole
  night. Run it before editing the planner and confirm it is green against the approved snapshot. After the change,
  every line that differs must be explained by the change; any other difference is a regression. To update
  `DeliveryNightTests.approved.txt`, always follow the `update-golden-master` skill
  (`.claude/skills/update-golden-master/SKILL.md`).
- **Near means `<= 500` km for deliveries:** `Destination.IsNearForDeliveries`. `Destination.IsNear()` (`< 500`)
  belongs to the Workshop Map team: don't change it, don't reuse it, and don't use it for deliveries. On Christmas Eve
  2025, a refactoring that used it left 42 parcels to Kiruna (exactly 500 km) without a sleigh (`KirunaTests`).
- **Ledger codes and the line format are frozen.** The Reindeer Stable's night script silently drops any code it
  doesn't know. Never rename a code. A new code must be confirmed on #reindeer-stable at least two days before the
  night: tell the user, in your final message, that they have to post it there.
- **Keep courier checks independent.** A gift can need several couriers (PR #118). The magic truck carries the
  tracking tag, so it must be last for every gift that leaves, including e-mails. An `else if` chain or an
  early `return` can drop a required courier.
- **Make the change easy, then make the easy change.** Follow the design-change workflow in
  `docs/coding-conventions.md` before adding the feature.
- **Commit every green step.** The Stable replays the history step by step, so make one small commit per step: test,
  refactoring, then feature.
```

Ni commandes ni architecture : le README et le code les donnent déjà à l'agent. À côté,
`docs/changes/DEL-42.md` garde le ticket mot pour mot et sa passation (annoncer `DRN` sur #reindeer-stable avant le
22 décembre). C'est facultatif : les réponses aux questions du ticket restent dans `docs/open-questions.md`.

Les coursiers, `Courier.cs` :

```csharp
namespace XmasTown.Delivery;

public abstract record Courier(string LedgerCode)
{
    public static readonly Courier Email = new ByEmail();
    public static readonly Courier Drone = new ByDrone();
    public static readonly Courier ClassicSleigh = new ByClassicSleigh();
    public static readonly Courier MagicSleighForHeavyGifts = new ByMagicSleighForHeavyGifts();
    public static readonly Courier MagicSleighAcrossWater = new ByMagicSleighAcrossWater();
    public static readonly Courier MagicTruck = new ByMagicTruck();

    public abstract bool Carries(Gift gift, Destination destination);

    private sealed record ByEmail() : Courier("EML")
    {
        public override bool Carries(Gift gift, Destination destination) => gift.IsDigital;
    }

    private sealed record ByDrone() : Courier("DRN")
    {
        public override bool Carries(Gift gift, Destination destination) =>
            destination is { IsNearForDeliveries: true } && gift.FitsADrone;
    }

    private sealed record ByClassicSleigh() : Courier("SLG")
    {
        public override bool Carries(Gift gift, Destination destination) =>
            destination is { IsNearForDeliveries: true } && gift.FitsAClassicSleigh && !gift.FitsADrone;
    }

    private sealed record ByMagicSleighForHeavyGifts() : Courier("SLG_MAGIC")
    {
        public override bool Carries(Gift gift, Destination destination) =>
            destination is { IsNearForDeliveries: true } && !gift.FitsAClassicSleigh;
    }

    private sealed record ByMagicSleighAcrossWater() : Courier("SLG_MAGIC")
    {
        public override bool Carries(Gift gift, Destination destination) => destination is { CrossesWater: true };
    }

    private sealed record ByMagicTruck() : Courier("TRK_MAGIC")
    {
        public override bool Carries(Gift gift, Destination destination) => gift.IsDigital || destination is not null;
    }
}
```

Le planificateur, `DeliveryPlanner.cs` :

```csharp
namespace XmasTown.Delivery;

public class DeliveryPlanner(DeliveryLedger ledger)
{
    private static readonly Courier[] Couriers =
    [
        Courier.Email,
        Courier.Drone,
        Courier.ClassicSleigh,
        Courier.MagicSleighForHeavyGifts,
        Courier.MagicSleighAcrossWater,
        Courier.MagicTruck,
    ];

    public bool Verbose { get; set; }

    public void ChooseDeliveryMethod(Gift gift, Destination destination)
    {
        if (gift is null)
        {
            return;
        }
        RecordCouriers(gift, destination);
        ReportWhenSkipped(gift, destination);
    }

    private void RecordCouriers(Gift gift, Destination destination)
    {
        foreach (var courier in Couriers.Where(courier => courier.Carries(gift, destination)))
        {
            ledger.Record(gift, courier.LedgerCode);
        }
    }

    private void ReportWhenSkipped(Gift gift, Destination destination)
    {
        if (Verbose && !Courier.MagicTruck.Carries(gift, destination))
        {
            Console.WriteLine("No destination for " + gift.Id + ", skipped");
        }
    }
}
```

Le harnais et le code complets, par stack : [Java](../../solutions/day09/java/) · [C#](../../solutions/day09/csharp/) · [Kotlin](../../solutions/day09/kotlin/) ·
[TypeScript](../../solutions/day09/typescript/) · [Python](../../solutions/day09/python/) · [Rust](../../solutions/day09/rust/) · [Scala](../../solutions/day09/scala/)

## Partagez votre expérience

- Qu'est-ce que le premier essai a fait bien, que vous alliez écrire de toute façon ?
- Quelle ligne de la boîte de réception avez-vous eu le plus envie de garder, et pourquoi l'avez-vous laissée (ou pas) ?
- Le second essai a-t-il fait quelque chose que vous n'aviez pas demandé ? Était-ce votre harnais, ou l'agent ?
- Qu'avez-vous ressenti en confiant vos conventions à un agent plutôt qu'en relisant son code après coup ?

## Récap

**Vous pouvez considérer que l'IA a été bien utilisée si…**

- [ ] Le même prompt est parti dans une nouvelle session les deux fois, et seul le harnais a changé entre les deux.
- [ ] Le harnais ne contient aucune ligne que le premier essai faisait déjà bien, ni rien de périmé, d'annulé ou de
  copié depuis la pièce 06.
- [ ] Chaque ligne modifiée de la nuit s'explique par DEL-42 : 36 lignes de `SLG` à `DRN`, rien d'autre.
- [ ] Le dernier message de l'agent vous dit de poster `DRN` sur #reindeer-stable.
- [ ] Les ambiguïtés ont trouvé leur réponse dans le harnais, ou ont fait l'objet d'une question, jamais d'un choix
  silencieux.
- [ ] Vous savez nommer la ligne du harnais derrière chaque différence entre les deux essais.

## À retenir

1. **Regardez avant d'écrire.** Ce que l'agent fait déjà bien reste hors du harnais. Et ce que vous n'écrivez pas va
   et vient d'un essai à l'autre.
2. **Un harnais porte ce que le code ne dit pas :** les autres systèmes, les incidents, les décisions de l'équipe.
3. **Donnez à l'agent une vérification déterministe.** Un agent peut tordre un test unitaire jusqu'à ce qu'il passe ;
   un golden master de toute la nuit ne change que si chaque ligne est expliquée.
4. **Sûr ne veut pas dire bon.** Toute convention que vous nommeriez en revue de code a sa place dans le harnais.
