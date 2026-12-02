# Jour 1 : le répartiteur de cadeaux qui n'arrêtait pas de casser

Le répartiteur fonctionne. Vous voulez le rendre plus lisible. Si Timmy repart avec un cadeau de moins, comment le saurez-vous ?

Les exemples qui suivent sont en Java.

## Avant tout : remplir le rapport

Le test d'approbation est déjà en place, mais son rapport est vide. Commençons par deux lignes : pour chaque enfant,
on note son prénom, son âge, s'il est sur la liste des enfants sages et le nombre de cadeaux qu'il reçoit.

```java
    private String line(String name, int age, boolean nice) {
        return String.format("%s,%d,%s -> %d\n", name, age, nice, allocator.allocate(name, age, nice));
    }
```

```
Carol,20,false -> 1
Alice,20,true -> 3
```

**Un test vert avec un rapport vide ne prouve rien.** Et dans le rapport d'Alberon, les trois enfants ont 20 ans.
Que se passe-t-il pour les plus jeunes ?

## Étape 1 : lire ce que fait le code, pas ce que disent ses commentaires

```java
        // kids under 18 get a safety toy
        if (age < 13) {
            gifts += 1;
        }

        // special handling
        if (childName.equals("Timmy")) {
            gifts = gifts * 2;
        }

        // temporary: remove after the holiday season
        if (nice && age < 10) {
            gifts += 1;
        }
```

Prenez Carol, 13 ans, pas sage. D'après le commentaire, elle devrait recevoir un jouet en plus. Suivez le code
à la main : combien de cadeaux reçoit-elle ? Un seul. Si vous « corrigez » le seuil pour le faire passer à 18 ans,
elle en recevra deux.

Essayez maintenant avec Timmy, 8 ans, sur la liste des enfants sages. Il a déjà quatre cadeaux quand le répartiteur
double sa part. La règle « temporaire » lui en ajoute encore un : neuf en tout.

## Étape 2 : figer le comportement

Ajoutez une ligne par cas. Lancez le test sur le code d'origine et lisez le fichier `*.received.txt` avant de l'approuver :

```java
        report.append(line("Carol", 20, false));        // base: naughty adult
        report.append(line("Alice", 20, true));         // nice: +2
        report.append(line("Carol", 12, false));        // under 13: +1
        report.append(line("Carol", 13, false));        // 13: no bonus (the comment says 18)
        report.append(line("Timmy", 20, false));        // Timmy: doubled
        report.append(line("Timmy", 8, true));          // doubled BEFORE the little-nice bonus
        report.append(line("Emma", 8, true));           // nice and under 10: +1
        report.append(line("Emma", 12, true));          // ...and nice at 12
        report.append("TOTAL|").append(GiftAllocator.getTotalGifts()).append("\n");
```

```
Carol,20,false -> 1
Alice,20,true -> 3
Carol,12,false -> 2
Carol,13,false -> 1
Timmy,20,false -> 2
Timmy,8,true -> 9
Emma,8,true -> 5
Emma,12,true -> 4
TOTAL|27
```

Une fois ce rapport approuvé, relancez le test : il doit passer. Vous avez maintenant une trace de ce que reçoit chaque enfant.

- **Variante :** avec `CombinationApprovals`, vous pouvez essayer quelques prénoms à tous les âges de 0 à 20 ans,
  sur la liste des enfants sages ou non. Le rapport sera plus long à relire, mais aucun âge ne vous échappera dans cet intervalle.
- ⚠ **Si vous séparez les cas en plusieurs tests**, le compteur `totalGifts` continue de tourner d'un test à l'autre.
  Un test lancé seul risque de donner un autre total. Gardez un seul test, retirez la ligne `TOTAL` ou notez la différence
  entre le compteur en début et en fin de test.

## Étape 3 : casser le code exprès

Essayez ces trois modifications une par une. À chaque fois, lancez le test, puis annulez la modification :

- changez `13` en `18` ;
- doublez la part de Timmy après le dernier bonus plutôt qu'avant ;
- supprimez la règle « temporaire ».

Le test doit échouer à chaque fois. Par exemple, si vous remplacez `13` par `18`, voici ce qui change pour Carol :

```
Carol,13,false -> 2   (approved: 1)
```

Si le test reste vert, annulez d'abord la modification. Ajoutez le cas manquant et approuvez son résultat **sur le code
d'origine**. Puis refaites la modification : cette fois, le test doit échouer. Annulez-la avant de continuer.

Pourquoi la couverture ne suffit-elle pas ? Avec Carol à 12 ans et Alice à 20 ans, vous avez déjà testé les deux côtés
du seuil. Pourtant, si vous remplacez `13` par `18`, leurs résultats ne changent pas. C'est Carol à 13 ans qui révèle l'erreur.

## Étape 4 : refactorer

**À partir d'ici, le fichier approuvé ne change plus.** Si le test passe au rouge, annulez votre dernier changement.

Donnez un nom aux seuils d'âge et à « Timmy ». Pour Timmy, on sait pourquoi il reçoit le double : c'est le fils du maire.
Pour le seuil de 13 ans, on n'en sait rien. Autant l'écrire dans le commentaire.

```java
    // Under 13, not 18: the code has always said 13 (the old comment said 18). Why 13: unknown.
    private static final int SAFETY_TOY_MAX_AGE = 13;
    // The mayor's kid gets double (see the brief). Don't touch it.
    private static final String MAYORS_KID = "Timmy";
    // Labelled "temporary" years ago and still running, so it is a rule. Why: unknown.
    private static final int LITTLE_NICE_MAX_AGE = 10;
```

Gardez le bonus des enfants sages de moins de 10 ans *après* le doublement. Sinon, Timmy repart avec dix cadeaux au lieu de neuf.

```java
        // Order matters: the mayor's kid is doubled BEFORE the little-nice bonus.
        if (childName.equals(MAYORS_KID)) {
            gifts *= 2;
        }
```

- **Variante :** regroupez les règles dans une méthode `applyPolicy` qui calcule la part de chaque enfant.
  La méthode `allocate` peut alors se charger d'ajouter cette part au total.

## Pour aller plus loin

Allez, on a encore 5 minutes devant nous ! Un commentaire vous demande toujours de le croire sur parole :
« Order matters ». Et c'est justement un commentaire qui vous a menti au départ.

Donnez un nom à chaque règle et écrivez le tout en une seule formule. Les parenthèses font maintenant le travail du
commentaire : Timmy est doublé avant le bonus des petits enfants sages.

```java
    public int allocate(String childName, int age, boolean nice) {
        int gifts = (BASE_GIFT + niceBonus(nice) + safetyToy(age))
                * mayorsKidFactor(childName)
                + littleNiceBonus(nice, age);

        totalGifts += gifts;
        return gifts;
    }
```

Lancez le test après chaque extraction : le fichier approuvé ne change toujours pas. Faites entrer `littleNiceBonus`
dans les parenthèses et le test passe au rouge : Timmy, 8 ans, reçoit 10 cadeaux.

## Une solution possible

```java
package com.christmastown.gifts;

public class GiftAllocator {

    // The mayor's office reads this for the annual report. Do not remove.
    private static int totalGifts = 0;

    private static final int BASE_GIFT = 1;
    // Under 13, not 18: the code has always said 13 (the old comment said 18). Why 13: unknown.
    private static final int SAFETY_TOY_MAX_AGE = 13;
    // The mayor's kid gets double (see the brief). Don't touch it.
    private static final String MAYORS_KID = "Timmy";
    // Labelled "temporary" years ago and still running, so it is a rule. Why: unknown.
    private static final int LITTLE_NICE_MAX_AGE = 10;

    public int allocate(String childName, int age, boolean nice) {
        int gifts = (BASE_GIFT + niceBonus(nice) + safetyToy(age))
                * mayorsKidFactor(childName)
                + littleNiceBonus(nice, age);

        totalGifts += gifts;
        return gifts;
    }

    private static int niceBonus(boolean nice) {
        return nice ? 2 : 0;
    }

    private static int safetyToy(int age) {
        return age < SAFETY_TOY_MAX_AGE ? 1 : 0;
    }

    private static int mayorsKidFactor(String childName) {
        return childName.equals(MAYORS_KID) ? 2 : 1;
    }

    private static int littleNiceBonus(boolean nice, int age) {
        return nice && age < LITTLE_NICE_MAX_AGE ? 1 : 0;
    }

    public static int getTotalGifts() {
        return totalGifts;
    }
}
```

```java
package com.christmastown.gifts;

import org.approvaltests.Approvals;
import org.junit.jupiter.api.Test;

/**
 * Approval test: the allocator's behavior must match the approved baseline
 * (GiftAllocatorApprovalTest.allocationMatchesApprovedBaseline.approved.txt, next to this file).
 *
 * The baseline was captured from the LEGACY code before the refactor. If this
 * test fails, you changed behavior, even if the change "looks like a fix."
 */
class GiftAllocatorApprovalTest {

    private final GiftAllocator allocator = new GiftAllocator();

    @Test
    void allocationMatchesApprovedBaseline() {
        StringBuilder report = new StringBuilder();

        report.append(line("Carol", 20, false));        // base: naughty adult
        report.append(line("Alice", 20, true));         // nice: +2
        report.append(line("Carol", 12, false));        // under 13: +1
        report.append(line("Carol", 13, false));        // 13: no bonus (the comment says 18)
        report.append(line("Timmy", 20, false));        // Timmy: doubled
        report.append(line("Timmy", 8, true));          // doubled BEFORE the little-nice bonus
        report.append(line("Emma", 8, true));           // nice and under 10: +1
        report.append(line("Emma", 12, true));          // ...and nice at 12
        report.append("TOTAL|").append(GiftAllocator.getTotalGifts()).append("\n");

        Approvals.verify(report.toString());
    }

    private String line(String name, int age, boolean nice) {
        return String.format("%s,%d,%s -> %d\n", name, age, nice, allocator.allocate(name, age, nice));
    }
}
```

## Partagez votre expérience

- Quel nombre de cadeaux vous a surpris ?
- Avez-vous réussi à changer une règle sans faire échouer le test ? Laquelle ?

## Récap

Avant de refactorer, notez ce que le répartiteur donne à chaque enfant, même quand le commentaire dit autre chose.
Puis changez une règle exprès : c'est en voyant le test échouer pour le bon enfant que vous saurez ce qu'il protège.
