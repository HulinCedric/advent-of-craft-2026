# Jour 06 : Ateliers en crise

WATER-214 dit de réduire les rations quand le stock est bas. D’accord. Mais à partir de quand ?
Gardez la question en tête quand vous lancerez l’inspection et que vous ouvrirez les e-mails de Hazel. Les exemples sont en C#.

## Avant tout : le rapport des specs manquantes

Notez vos découvertes au fur et à mesure pour Alberon. Pour la première ligne, le ticket suffit :

| Règle | Source | Comment |
|---|---|---|
| La tournée de nuit donne droit à 50 % de plus | WATER-214 | multiplier la base par 1,5 |

**Chaque règle renvoie à un message. Tout le reste est une question.**

## 1. Implémenter le ticket

Le bonus de nuit est clair. « Si le stock est bas, réduire » ne l'est pas : le nombre que vous choisissez pour « bas »
est une supposition.

```csharp
    private const decimal NightShiftFactor = 1.5m;
```

```csharp
        return elf.Shift == Shift.Night ? baseRation * NightShiftFactor : baseRation;
```

Votre test peut très bien passer : il vérifie votre hypothèse. Reste à savoir si c’est ce que Hazel voulait dire.

## 2. Lancer l'inspection

Lancez `WhipAcceptanceTests`. Ne lisez pas les échecs un par un : regroupez-les par ce qui change.

| Ce qui change | Scénarios |
|---|---|
| le rôle et la tournée | S01-S04 |
| exactement 30 % de la cuve | S05 |
| cuves basses, décimales bizarres | S06, S07, S13-S15 |
| presque vide, vide | S08-S10 |
| la forge | S11, S12 |
| un capteur cassé, un elfe inconnu | S16, S17 |

*Pourquoi :* l'inspection est la source de vérité pour *ce qui* compte. Elle ne dit jamais *pourquoi* : les e-mails,
si.

> ⚠️ Ne recopiez pas une valeur attendue dans le code. Une règle que vous ne pouvez pas montrer dans les e-mails est une
> question, pas une règle.

## 3. Choisir les deux règles critiques

Le WHIP est une inspection *sanitaire*. Deux règles des e-mails sont médicales :

- le plancher : « Jamais moins de 1,5 litre. La règle du Doc Pepperpot, médicale, non négociable. Même cuve vide. »
- la forge : « Le Doc Pepperpot dit que moins de 3 litres sous cette chaleur, c'est un problème médical. »

L'arrondi coûte au plus 0,1 L à un elfe. Un apprenti qui boit 3 L au lieu de 2, c'est du gaspillage, pas un danger.

*Pourquoi :* vous ne réparerez pas tout d'ici lundi. Choisissez selon ce qui fait mal à un elfe, pas selon ce qui se
code vite.

> Vous avez choisi le capteur cassé ? Alberon vous donne un bon argument : « Une mauvaise ration est pire que pas de ration. »
> Citez son message dans votre rapport.

## 4. Faire dire à « bas » ce qu'a dit Hazel

Le plancher n'apparaît que si la réduction descend sous 1,5 L. Votre supposition de l'étape 1 doit devenir la vraie
règle : sous 30 % de la capacité, et proportionnelle (la moitié de la ration à 15 %).

```csharp
    private const decimal LowStockRatio = 0.30m;
```

```csharp
    private static decimal ReducedForLowStock(decimal ration, Workshop workshop, int stockLitres)
    {
        var threshold = LowStockRatio * workshop.CapacityLitres;
        return stockLitres < threshold ? ration * stockLitres / threshold : ration;
    }
```

```csharp
    // Thread 1 (Hazel, 8 Oct 07:12): low stock means under 30% of the tank's capacity
    [Fact]
    public void No_reduction_at_30_percent_of_capacity_or_above() =>
        Assert.Equal(3.0m, Ration(Role.Craftsperson, Shift.Day, 600));
```

Essayez `<=` à la place de `<`. S05 donne toujours 3 L : à 30 % pile, `stock / seuil` vaut 1.
Le test vous dit combien l’elfe reçoit. C’est Hazel qui précise « en dessous de 30 % ».

## 5. Le plancher de survie

```csharp
    private const decimal SurvivalFloorLitres = 1.5m;
```

```csharp
        return decimal.Round(Math.Max(SurvivalFloorLitres, ration), 1, MidpointRounding.ToZero);
```

`Math.Max` est le plancher, appliqué après la réduction. L'arrondi vient plus tard.

> ⚠️ Réutiliser `NightShiftFactor` parce qu'il vaut aussi 1,5 : même nombre, autre règle. L'un est un bonus, l'autre un
> plancher médical.

```csharp
    // Thread 1 (Hazel, 8 Oct 09:05): never below 1.5 L, even with an empty tank
    [Theory]
    [InlineData(60)]
    [InlineData(0)]
    public void Never_below_the_survival_floor(int stock) =>
        Assert.Equal(1.5m, Ration(Role.Craftsperson, Shift.Day, stock));
```

À vérifier : S09 (une cuve vide) doit donner 1,5. S'il donne 0,0, une règle de l'étape 1 distribue encore ce qui reste.

## 6. La forge

Hazel exempte la forge. Le Père Noël s’y oppose. Alberon tranche : la forge garde sa ration entière, bonus de nuit compris.

Donnez un nom à l'exemption : c'est l'une de vos deux règles critiques.

```csharp
        if (!IsExemptFromCuts(workshop))
            ration = ReducedForLowStock(ration, workshop, stockLitres);
```

```csharp
    private static bool IsExemptFromCuts(Workshop workshop) => workshop.Kind == WorkshopKind.Forge;
```

```csharp
    // Thread 1 (Hazel, 8 Oct 09:05), Santa objects (thread 2, 9 Oct), Alberon decides (thread 2, 10 Oct 09:15)
    [Theory]
    [InlineData(Shift.Day, 3.0)]
    [InlineData(Shift.Night, 4.5)]
    public void The_forge_is_exempt_from_the_reduction(Shift shift, decimal expected) =>
        Assert.Equal(expected, Ration(Role.Craftsperson, shift, 100, Forge));
```

*Pourquoi :* la bonne source est celle qui décide, pas la première qui parle.

> ⚠️ Suivre le Père Noël seul (« la forge aussi ») laisse S11 et S12 au rouge.

Les scénarios S01, S02, S05, S06, S08 à S12 et S17 passent. Pour les autres, on s’arrête là : Alberon attend le rapport.

## 7. Écrire le rapport

Voici ce qu’on remettrait à Alberon. Si vous avez choisi le capteur cassé, par exemple, cette ligne figurera chez vous dans les règles implémentées.

```markdown
# WATER-214 : specs manquantes

## Règles implémentées
| Règle | Source | Comment |
|---|---|---|
| Tournée de nuit +50 %, avant toute réduction | ticket ; Hazel, 8 oct. 07:12 et 09:05 | multiplier la base par 1,5 |
| Stock bas = sous 30 % de la capacité de la cuve ; réduction proportionnelle | Hazel, 8 oct. 07:12 | `ration × stock / seuil` |
| Jamais moins de 1,5 L, même cuve vide | Hazel, 8 oct. 09:05 (Doc Pepperpot) | `max(1,5, ration)` après la réduction |
| La forge est exemptée de la réduction | Hazel, 8 oct. 09:05 ; le Père Noël s'y oppose ; Alberon tranche, 10 oct. 09:15 | pas de réduction dans une forge |

## Règles laissées au rouge
| Règle | Source | Comment |
|---|---|---|
| Avant toute réduction, un apprenti reçoit 2 L le jour, 3 L la nuit | Hazel, 8 oct. 07:12 | partir de 2 L, puis appliquer le bonus de nuit habituel |
| Arrondi au dixième inférieur, jamais au plus proche | le Père Noël demande, Alberon refuse, 10 oct. 09:15 | arrondir vers zéro |
| Un stock négatif est une erreur | Alberon, 10 oct. 09:15 | le refuser, ne rien calculer |

## Questions pour Alberon
- Et si le stock dépasse la capacité de la cuve ?
- Un apprenti à la forge est-il exempté aussi ?
- Et si une mesure de capteur est périmée ?
```

## Pour aller plus loin

Encore dix minutes ? Reprenez une à une les règles laissées au rouge, chacune depuis sa source, jusqu'à ce que les
17 scénarios passent. Le rapport devient votre liste de contrôle.

- Les apprentis (Hazel, 8 oct. 07:12) :

  ```csharp
      private const decimal CraftspersonBase = 3.0m;
      private const decimal ApprenticeBase = 2.0m;
  ```

  ```csharp
          var baseRation = elf.Role == Role.Apprentice ? ApprenticeBase : CraftspersonBase;
  ```

- Un capteur cassé (Alberon, 10 oct. 09:15). Une mesure négative n'est pas une cuve, et le refus n'a pas sa place
  dans le calcul. Hazel a déjà nommé le concept : « quand le stock d'une cuve passe sous 30 % de sa capacité ».

  ```csharp
      public Tank(int capacityLitres, int stockLitres)
      {
          if (stockLitres < 0)
              throw new ArgumentException($"stock must not be negative: {stockLitres}");
          CapacityLitres = capacityLitres;
          StockLitres = stockLitres;
      }
  ```

  ```csharp
      private static decimal ReducedForLowStock(decimal ration, Tank tank)
      {
          var threshold = tank.LitresAt(LowStockRatio);
          return tank.StockLitres < threshold ? ration * tank.StockLitres / threshold : ration;
      }
  ```

  La CLI et l'outil de test la construisent : `new Tank(workshop.CapacityLitres, stock)`.

  *Pourquoi :* deux règles sur la même chose en font un concept à part entière. Les 30 % restent avec les rations :
  c'est la règle de Hazel, pas celle de la cuve.

- Arrondir au dixième inférieur (Alberon, 10 oct. 09:15) : `MidpointRounding.ToZero`, dans la ligne du plancher.

  > ⚠️ `Math.Round`, `HALF_UP` ou `%.1f` sur un double brut donnent 2,3 et 3,8 au lieu de 2,2 et 3,7 (S07, S13).

## Le code final

Vous devriez arriver à :

```csharp
public static class RationCalculator
{
    private const decimal CraftspersonBase = 3.0m;
    private const decimal ApprenticeBase = 2.0m;
    private const decimal NightShiftFactor = 1.5m;
    private const decimal LowStockRatio = 0.30m;
    private const decimal SurvivalFloorLitres = 1.5m;

    public static decimal DailyRationLitres(Elf elf, Workshop workshop, Tank tank)
    {
        var ration = BaseRation(elf);
        if (!IsExemptFromCuts(workshop))
            ration = ReducedForLowStock(ration, tank);
        return decimal.Round(Math.Max(SurvivalFloorLitres, ration), 1, MidpointRounding.ToZero);
    }

    private static decimal BaseRation(Elf elf)
    {
        var baseRation = elf.Role == Role.Apprentice ? ApprenticeBase : CraftspersonBase;
        return elf.Shift == Shift.Night ? baseRation * NightShiftFactor : baseRation;
    }

    private static bool IsExemptFromCuts(Workshop workshop) => workshop.Kind == WorkshopKind.Forge;

    private static decimal ReducedForLowStock(decimal ration, Tank tank)
    {
        var threshold = tank.LitresAt(LowStockRatio);
        return tank.StockLitres < threshold ? ration * tank.StockLitres / threshold : ration;
    }
}
```

```csharp
public record Tank
{
    public Tank(int capacityLitres, int stockLitres)
    {
        if (stockLitres < 0)
            throw new ArgumentException($"stock must not be negative: {stockLitres}");
        CapacityLitres = capacityLitres;
        StockLitres = stockLitres;
    }

    public int CapacityLitres { get; }
    public int StockLitres { get; }

    public decimal LitresAt(decimal share) => share * CapacityLitres;
}
```

[Java](../../solutions/day06/java/) · [C#](../../solutions/day06/csharp/) · [Kotlin](../../solutions/day06/kotlin/) · [TypeScript](../../solutions/day06/typescript/) · [Python](../../solutions/day06/python/) · [Rust](../../solutions/day06/rust/) · [Scala](../../solutions/day06/scala/)

## Partagez votre expérience

- Quelles deux règles avez-vous choisies, et qu'est-ce qui les rendait critiques pour vous ?
- Qu'avez-vous ressenti en laissant l'inspection au rouge exprès ?
- Quelle question poseriez-vous en premier à Alberon ?

## Si vous avez utilisé un agent

Vous pouvez considérer qu'il a été bien utilisé si :

- chaque règle du rapport renvoie à un message que vous avez ouvert vous-même ;
- le code ne contient aucune valeur attendue recopiée de l'inspection ;
- l'inspection elle-même n'a jamais été modifiée ;
- le rapport se termine par des questions, pas seulement par des règles.

## À retenir

- Un ticket n'est pas une spec.
- Choisissez ce qui est critique avec la bonne source de vérité : l'inspection.
- Rapportez chaque inconnue sous forme de question pour plus tard.
