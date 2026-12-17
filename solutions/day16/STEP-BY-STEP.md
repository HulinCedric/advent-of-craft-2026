# Jour 16 : La paie des elfes, le syndicat tranche

Un elfe travaille 40 heures à 14,00 de l'heure. Pourquoi sa fiche de paie de vendredi affiche-t-elle 570,00 au lieu de 560,00 ? Et pourquoi pas 580,00 ?

Juniper doit pouvoir répondre rien qu'en lisant les scénarios. C'est le compte rendu qu'Alberon a promis au syndicat.

## Étape 1 : repartez du scénario d'Alberon

Remplacez "standard" par "night shift" dans le `When` d'Alberon. Le test ne trouve plus l'étape correspondante : il ne reconnaît que la formulation exacte "the standard run".

Passez le nom du traitement en paramètre. En C#, `Runs` vaut `"(standard|night shift|peak season|overtime)"` :

```csharp
[When($"^the {Runs} run pays the elf for Christmas week$")]
public void TheRunPaysForChristmasWeek(string run) => PayFor(run, ChristmasWeek);

[When($"^the {Runs} run pays the elf for an ordinary week$")]
public void TheRunPaysForAnOrdinaryWeek(string run) => PayFor(run, OrdinaryWeek);
```

Remettez "standard" et relancez les tests. Le scénario d'Alberon doit toujours passer. Vous pouvez maintenant réutiliser cette étape pour les quatre traitements.

## Étape 2 : article 2, pourquoi 570,00 ?

L'elfe gagne 40 × 14,00 = 560,00. Seules les **20 premières heures payées** donnent droit au supplément. On ajoute donc 20 × 0,50 = 10,00.

Reprenez les mots de l'accord dans une `Rule:` par article. Commencez par les 40 heures de notre elfe, puis essayez avec 20 heures pile :

```gherkin
Rule: Article 2, in Christmas week the standard, night shift and peak season runs pay a supplement of 0.50 per paid hour, on the first 20 paid hours

  Scenario: An elf with more than 20 paid hours gets the supplement on 20 of them
    Given a day elf paid 14.00 an hour who logged 40 hours
    When the standard run pays the elf for Christmas week
    Then the elf is paid 570.00

  Scenario: An elf with exactly 20 paid hours gets the supplement on all of them
    Given a day elf paid 14.00 an hour who logged 20 hours
    When the standard run pays the elf for Christmas week
    Then the elf is paid 290.00
```

Et si on versait une prime fixe de 10,00 ? Les deux tests passeraient. Essayez avec **12 heures** : l'elfe doit toucher 168,00 plus 6,00, soit **174,00**.

Lancez les scénarios et vérifiez qu'ils échouent bien parce qu'il manque le supplément. Faites-les passer pour le traitement standard. Quand vous arrivez au traitement de nuit, extrayez le calcul commun :

```csharp
internal static class ChristmasSupplement
{
    private const double PerPaidHour = 0.50;
    private const double OnFirstPaidHours = 20;

    public static double For(double paidHours, Week week) =>
        week.HasChristmasEve() ? PerPaidHour * Math.Min(paidHours, OnFirstPaidHours) : 0;
}
```

Chaque traitement détermine combien d'heures il paie : jusqu'à 40 pour le traitement standard et celui de nuit, 48 en haute saison. Ajoutez le supplément après les éventuelles majorations. Pour le traitement standard, ça donne :

```csharp
var amount = hours * elf.BaseRate + ChristmasSupplement.For(hours, week);
```

Vérifiez aussi les exceptions : pas de supplément pour les heures supplémentaires ni pour les astreintes.

**Lisez les titres à voix haute.** Si un test échoue, Juniper saura-t-elle quelle promesse n'a pas été tenue ? Avec un tableau d'identifiants et de montants, elle devra refaire les calculs elle-même.

## Étape 3 : article 3, 8 heures de repos suffisent-elles ?

Prenez un elfe de nuit qui a eu 7 heures de repos. Le traitement de nuit doit refuser de le payer. Ne changez qu'une chose : accordez-lui une heure de repos de plus.

```gherkin
Scenario: A night elf with exactly 8 hours of rest is paid
  Given a night elf paid 12.50 an hour who logged 40 hours
  And the elf had 8 hours of rest
  When the night shift run pays the elf for Christmas week
  Then the elf is paid 542.00
```

Maintenant, mettez ce même elfe d'astreinte. Même avec 10 heures de repos, est-ce que ça suffit ?

```gherkin
Scenario: A night elf on call stays under Article 1
  Given a night elf paid 12.50 an hour who logged 40 hours
  And the elf is on call
  And the elf had 10 hours of rest
  When the night shift run pays the elf for Christmas week
  Then the elf is refused under Article 1
```

Non. Pour une astreinte, l'article 1 exige **11 heures** de repos. Voilà pourquoi la dernière ligne précise *quel article* justifie le refus. Avec un simple "refusé", le test pourrait passer pour une mauvaise raison.

Dans les trois traitements réguliers, commencez par les astreintes. Vérifiez ensuite `NightRest` avant le plafond hebdomadaire. Assurez-vous qu'avec 7 heures de repos, un elfe de jour peut toujours être payé, tout comme un elfe qui passe par le traitement des heures supplémentaires.

## Étape 4 : article 4, sans réveillon dans la semaine

Reprenez la première fiche de paie. Même elfe, mêmes horaires, mais cette fois le 24 décembre ne tombe pas dans la semaine :

```gherkin
Rule: Article 4, weeks without Christmas Eve are paid as before

  Scenario: No supplement in an ordinary week
    Given a day elf paid 14.00 an hour who logged 40 hours
    When the standard run pays the elf for an ordinary week
    Then the elf is paid 560.00
```

On retrouve les 560,00 du départ. Reprenez aussi l'elfe de nuit avec ses 7 heures de repos. En semaine ordinaire, le traitement de nuit lui verse 532,00. Le golden master vérifie déjà la paie ordinaire. Ces deux exemples montrent à Juniper ce qui n'a pas changé.

**Testez vos tests :** remplacez provisoirement `<` par `<=` dans `NightRest`. Le scénario des 8 heures doit échouer. Annulez la modification et relancez tous les tests.

**Vous pouvez vous arrêter ici.** Si les scénarios des quatre articles passent et que le golden master n'a pas changé, le compte rendu est prêt pour Juniper.

## Pour aller plus loin

Il vous reste quelques minutes ? Imaginez que le syndicat renégocie la paie des astreintes en décembre prochain. À combien d'endroits devrez-vous modifier le code ?

### Étape 5 : article 1, regroupez le calcul des astreintes

L'article 1 dit « quel que soit le traitement qui le paie ». Faites passer un elfe de nuit d'astreinte par le **traitement standard**. Qu'est-ce qui détermine le multiplicateur : l'horaire de l'elfe ou le traitement choisi ?

```gherkin
Scenario: A night elf on call is paid three times their rate, even by the standard run
  Given a night elf paid 12.50 an hour who logged 40 hours
  And the elf is on call
  When the standard run pays the elf for Christmas week
  Then the elf is paid 1500.00 on call
```

C'est l'horaire : 40 × 12,50 × 3 = 1 500,00. Sortez les multiplicateurs des quatre traitements et regroupez-les dans `OnCallPay`. Voici la version finale, avec le type `Payout` que nous verrons à l'étape 7 :

```csharp
internal static class OnCallPay
{
    private const double MinimumRestHours = 11;
    private const double DayMultiplier = 2.0;
    private const double NightMultiplier = 3.0;

    public static Payout? PayoutFor(Elf elf, Week week)
    {
        if (!(elf.OnCall && week.HasChristmasEve()))
        {
            return null;
        }
        if (elf.RestHours < MinimumRestHours)
        {
            return new Payout.Refused("Not enough rest for " + elf.Id);
        }
        return new Payout.Paid(OnCall(elf, week));
    }

    private static Pay OnCall(Elf elf, Week week)
    {
        var multiplier = elf.WorksNights ? NightMultiplier : DayMultiplier;
        return new Pay(elf.Id, week, elf.LoggedHours * elf.BaseRate * multiplier, "ON-CALL");
    }
}
```

Relancez les mêmes scénarios. Les fiches de paie doivent être identiques.

### Étape 6 : arrondissez une seule fois, dans `Pay`

Chaque traitement répète le même calcul d'arrondi. Avant de le déplacer dans `Pay`, écrivez un test unitaire pour voir ce qui se passe à un demi-centime près, puis juste en dessous :

```csharp
[Theory]
[InlineData(0.125, 0.13)]
[InlineData(0.124, 0.12)]
[InlineData(456.0, 456.0)]
public void APayIsRoundedHalfUpToTheCent(double amount, double rounded)
{
    var pay = new Pay("e11", AnyWeek, amount, "REG");

    Assert.Equal(rounded, pay.Amount);
}
```

```csharp
public record Pay(string ElfId, Week Week, double Amount, string Kind)
{
    public double Amount { get; } = Math.Floor(Amount * 100.0 + 0.5) / 100.0;
}
```

### Étape 7 : un refus est un résultat, pas une exception

Si l'elfe ne s'est pas assez reposé, le traitement a fait son travail en refusant le paiement. Avec `Payout`, le code appelant voit les deux résultats possibles :

```csharp
public abstract record Payout
{
    private Payout() { }

    public sealed record Paid(Pay Pay) : Payout;

    public sealed record Refused(string Reason) : Payout;
}
```

Voici comment `NightRest` renvoie le motif du refus. Si la règle renvoie `null`, le traitement peut passer à la vérification suivante :

```csharp
internal static class NightRest
{
    private const double MinimumRestHours = 8;

    public static Payout? RefusalFor(Elf elf, Week week) =>
        week.HasChristmasEve() && elf.WorksNights && elf.RestHours < MinimumRestHours
            ? new Payout.Refused("Not enough night rest for " + elf.Id)
            : null;
}
```

Et si le contrat n'est pas valide ? Les quatre traitements doivent refuser le paiement, même si l'accord de Noël n'en parle pas. Un seul test unitaire suffit pour les quatre :

```csharp
[Theory]
[MemberData(nameof(EveryRun))]
public void EveryRunRefusesAnElfWithoutAValidContract(IPayrun payrun)
{
    var noContract = new Elf("e11", "Cocoa", 0, 38, 14, false, false);

    var payout = payrun.PayoutFor(noContract, AnyWeek);

    var refused = Assert.IsType<Payout.Refused>(payout);
    Assert.Equal("No valid contract for e11", refused.Reason);
}
```

Voilà les deux boucles de test. Les scénarios vous disent si vous respectez l'accord. Les tests unitaires vous aident à modifier le code sans changer ce que vous avez promis au syndicat.

### Étape 8 : l'ordre des vérifications, écrit une fois

Lisez `??` comme "si on n'a pas encore tranché, on passe à la suite". Tous les traitements commencent par le contrat, puis l'astreinte :

```csharp
internal static class EveryRun
{
    public static Payout? PayoutFor(Elf elf, Week week) =>
        Contract.RefusalFor(elf)
        ?? OnCallPay.PayoutFor(elf, week);
}
```

Seuls les trois traitements réguliers vérifient ensuite le repos de nuit et le plafond hebdomadaire avant de calculer la paie :

```csharp
internal static class RegularRun
{
    public static Payout PayoutFor(Elf elf, Week week, Func<Elf, Week, Pay> regularPay) =>
        EveryRun.PayoutFor(elf, week)
        ?? NightRest.RefusalFor(elf, week)
        ?? WeeklyCap.RefusalFor(elf)
        ?? new Payout.Paid(regularPay(elf, week));
}
```

En lisant le traitement standard, vous voyez maintenant comment on arrive aux 570,00 :

```csharp
/// <summary>Regular weekly run.</summary>
public class StandardPayrun : IPayrun
{
    private const double HoursPerWeek = 40;

    public Payout PayoutFor(Elf elf, Week week) => RegularRun.PayoutFor(elf, week, RegularPay);

    private static Pay RegularPay(Elf elf, Week week)
    {
        var hours = Math.Min(elf.LoggedHours, HoursPerWeek);
        var amount = hours * elf.BaseRate + ChristmasSupplement.For(hours, week);
        return new Pay(elf.Id, week, amount, "REG");
    }
}
```

**Attention à `SupportsSupplement()`.** Si vous avez besoin d'un interrupteur pour désactiver une partie de la classe de base, essayez plutôt d'appeler `EveryRun` directement. Le traitement des heures supplémentaires peut ainsi sauter les vérifications propres aux traitements réguliers.

## En décembre prochain, où faudra-t-il intervenir ?

Si Juniper négocie le supplément sur les 25 premières heures, adaptez les exemples de l'article 2 et modifiez `OnFirstPaidHours` dans `ChristmasSupplement`. Vous n'avez pas à toucher aux trois traitements.

| Règle | Une seule place |
|---|---|
| Article 1, l'astreinte | `OnCallPay` |
| Article 2, le supplément | `ChristmasSupplement` |
| Article 3, le repos de nuit | `NightRest` |
| Article 4, les autres semaines | chaque règle ci-dessus ne fait rien hors de la semaine de Noël |
| Ce que chaque traitement vérifie d'abord | `EveryRun` |
| Ce que vérifient les traitements réguliers | `RegularRun` |
| Un refus | `Payout` |
| L'arrondi | `Pay` |

<details>
<summary>Comparez les trois autres traitements et les deux dernières vérifications (C#)</summary>

```csharp
/// <summary>Weekly run for the elves working nights.</summary>
public class NightShiftPayrun : IPayrun
{
    private const double HoursPerWeek = 40;
    private const double NightDifferential = 0.8;

    public Payout PayoutFor(Elf elf, Week week) => RegularRun.PayoutFor(elf, week, RegularPay);

    private static Pay RegularPay(Elf elf, Week week)
    {
        var hours = Math.Min(elf.LoggedHours, HoursPerWeek);
        var rate = elf.BaseRate + NightDifferential;
        var amount = hours * rate + ChristmasSupplement.For(hours, week);
        return new Pay(elf.Id, week, amount, "REG");
    }
}
```

```csharp
/// <summary>Weekly run during the peak season (November and December).</summary>
public class PeakSeasonPayrun : IPayrun
{
    private const double HoursPerWeek = 48;
    private const double SeasonalBonus = 1.1;
    private const double NightDifferential = 0.8;

    public Payout PayoutFor(Elf elf, Week week) => RegularRun.PayoutFor(elf, week, RegularPay);

    private static Pay RegularPay(Elf elf, Week week)
    {
        var hours = Math.Min(elf.LoggedHours, HoursPerWeek);
        var rate = elf.BaseRate * SeasonalBonus;
        if (elf.WorksNights)
        {
            rate += NightDifferential;
        }
        var amount = hours * rate + ChristmasSupplement.For(hours, week);
        return new Pay(elf.Id, week, amount, "REG");
    }
}
```

```csharp
/// <summary>Pays the timesheets that the regular runs refuse because they are above the weekly cap.</summary>
public class OvertimePayrun : IPayrun
{
    private const double DayMultiplier = 1.5;
    private const double NightMultiplier = 2.0;

    public Payout PayoutFor(Elf elf, Week week) =>
        EveryRun.PayoutFor(elf, week)
        ?? new Payout.Paid(OvertimePay(elf, week));

    private static Pay OvertimePay(Elf elf, Week week)
    {
        var rate = elf.BaseRate * (elf.WorksNights ? NightMultiplier : DayMultiplier);
        return new Pay(elf.Id, week, elf.LoggedHours * rate, "OT");
    }
}
```

```csharp
internal static class Contract
{
    public static Payout? RefusalFor(Elf elf) =>
        elf.BaseRate <= 0 ? new Payout.Refused("No valid contract for " + elf.Id) : null;
}
```

```csharp
internal static class WeeklyCap
{
    public const double Hours = 48;

    public static Payout? RefusalFor(Elf elf) =>
        elf.LoggedHours > Hours ? new Payout.Refused("Timesheet above weekly cap for " + elf.Id) : null;
}
```

</details>

Lisez les 20 scénarios : [C#](../../solutions/day16/csharp/tests/ElfPayroll.Acceptance/Features/ChristmasWeek.feature) · [Java](../../solutions/day16/java/src/test/resources/acceptance/christmas-week.feature)

Parcourez la solution complète : [C#](../../solutions/day16/csharp/) · [Java](../../solutions/day16/java/)

## Partagez votre expérience

- Quels mots de l'accord avez-vous interprétés différemment de votre agent ?
- Quelle limite avez-vous failli oublier ?
- Quelle modification vous a fait hésiter ? Qu'est-ce qui vous a rassuré ?

## Récap

**Vous pouvez considérer que l'IA a été bien utilisée si...**

- Vous pouviez expliquer chaque titre de scénario à Juniper sans ouvrir le code.
- Vous avez vu les tests des nouvelles règles échouer pour la bonne raison.
- Vous avez comparé les exemples de votre agent aux seuils exacts de l'accord.
- Vous avez repéré un calcul en double et décidé où le regrouper.
- Vous avez guidé la refonte avec des tests unitaires pendant que les scénarios restaient au vert.

**À retenir**

- Écrivez une `Rule:` par article. Reprenez les mots de l'accord pour repérer les différences d'interprétation entre votre agent et vous.
- Testez les seuils exacts : 20 heures payées et 8 heures de repos.
- Regroupez chaque règle à un seul endroit. Même une refonte importante demande alors moins de travail et présente moins de risques.
- Quand le syndicat change une règle, commencez par un scénario. Quand vous revoyez la conception du code, commencez par un test unitaire.

Une question pour Alberon et Juniper : si un elfe manque de repos **et** dépasse le plafond hebdomadaire, quel motif de refus doit-on lui donner ? Envoyez-leur cette question et toutes celles que l'accord laisse en suspens.
