# Jour 05 : Apprenez à utiliser une nouvelle stack

Alberon peut bien attendre encore un peu pour son bilan. À votre stand du Stack Market, prenez un test et voyez jusqu’où vous arrivez à l’expliquer. Voici le parcours au stand C#.

## Avant tout : lisez un test au vert avec votre tuteur

```csharp
        Assert.Equal(["Doll Shop"], WorkshopQuota.WorkshopsUnderQuota([Adj("Doll Shop", 30)]));
```

Avec xUnit, le résultat attendu vient en premier. Remplacez `30` par `50` sans toucher au résultat attendu. Que va afficher le test ? Lancez-le. La liste vide dans le message d’échec vous apprend qu’un atelier qui atteint tout juste son quota ne figure pas dans le bilan. Remettez `30`.

**C’est vous qui écrivez les tests.** Une question pour votre tuteur : « Je vois ce que ce test vérifie. Mais comment l’outil sait-il que c’est un test ? » Repérez `[Fact]` au-dessus de la méthode.

## 1. Faites apparaître le problème d’ordre

```csharp
        var result = WorkshopQuota.WorkshopsUnderQuota(
            [Adj("Train Shop", 10), Adj("Doll Shop", 20), Adj("Kite Shop", 30)]);

        Assert.Equal(["Doll Shop", "Kite Shop", "Train Shop"], result);
```

Lancez cet exemple avant de toucher au bilan. Les trois ateliers sont sous le quota, mais Train arrive en tête. Triez les noms, puis relancez le test. En C#, `.Order(StringComparer.Ordinal)` donne le même ordre pour ces noms, quelle que soit la langue de la machine.

*Pourquoi :* Avec trois ateliers distincts et aucun retour, le test rouge ne vous demande d’apprendre qu’une seule opération.

## 2. Comptez à l’échelle de l’atelier

```csharp
        var result = WorkshopQuota.WorkshopsUnderQuota(
            [Adj("Train Shop", 30), Adj("Kite Shop", 60), Adj("Train Shop", 30), Adj("Kite Shop", -25)]);

        Assert.Equal(["Kite Shop"], result);
```

Lancez le test avec le seul ajout du tri. Train apparaît deux fois alors qu’avec ses deux lots, il atteint 60 : il ne devrait pas apparaître du tout. Chez Kite, le retour ramène le total à 35. Enlever les doublons laisserait encore Train dans la liste.

Vous savez faire le calcul, mais la syntaxe LINQ vous échappe ? Demandez au tuteur : « Avec des tickets de caisse, comment calculer le total dépensé dans chaque magasin ? » Puis laissez les tickets de côté et écrivez vous-même la requête pour les ateliers.

```csharp
            .GroupBy(a => a.Workshop)
            .Where(g => g.Sum(a => a.Units) < Quota)
            .Select(g => g.Key)
```

*Pourquoi :* Après `GroupBy`, vous avez en main toutes les écritures d’un même atelier. C’est leur somme qui se compare au quota.

## Le code final

```csharp
namespace ChristmasTown.Quota;

public static class WorkshopQuota
{
    private const int Quota = 50;

    public static IReadOnlyList<string> WorkshopsUnderQuota(IReadOnlyList<Adjustment> adjustments) =>
        adjustments
            .GroupBy(a => a.Workshop)
            .Where(g => g.Sum(a => a.Units) < Quota)
            .Select(g => g.Key)
            .Order(StringComparer.Ordinal)
            .ToList();
}
```

[Java](../../solutions/day05/java/) · [C#](../../solutions/day05/csharp/) · [Kotlin](../../solutions/day05/kotlin/) · [TypeScript](../../solutions/day05/typescript/) · [Python](../../solutions/day05/python/) · [Rust](../../solutions/day05/rust/) · [Scala](../../solutions/day05/scala/) · [Prolog](../../solutions/day05/prolog/)

## Partagez votre expérience

- Quels skills avez-vous utilisés pour découvrir la stack ? Donnez un exemple de ce qu’ils vous ont aidé à comprendre.
- Qu’est-ce qui vous a plu dans votre stack en écrivant ce test ?

## À retenir

Partez d’un test que vous savez expliquer. Changez un exemple à la fois pour savoir ce qui l’a fait passer au rouge. Quand vous savez quoi faire mais que les mots de la stack vous manquent, c’est le bon moment pour appeler votre tuteur.
