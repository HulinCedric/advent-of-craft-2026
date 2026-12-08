# Jour 07 : Faire du pair avec un agent

Le besoin tient en trois lignes de code.

Mais l'exercice ne porte pas sur le code : il porte sur la façon dont vous et un agent y arrivez ensemble.
Votre skill et vos étapes peuvent être différentes, et c'est très bien.

## Avant tout : écrire l'accord

Vous avez écrit une skill qui commence par une règle :

> Avant de toucher un fichier, le pilote annonce la prochaine étape en une phrase et le navigateur dit « go ».
> Une étape est assez petite pour faire un commit à elle seule.

Voici une skill courte qui fait le travail. La vôtre peut ajouter un minuteur, une question avant chaque action,
ou des notes de passation.

La skill se co-crée d'abord avec un agent, en utilisant la skill *skill-creator* et le prompt ci-dessus, ou à
partir de votre propre conversation.
Voici un exemple de skill :

```markdown
---
name: pair-with-agent
description: Pair-program with the user in explicit driver and navigator roles. Use when the user says "let's pair", "you drive" or "my turn".
---

Before touching any file, the driver states the next step in one sentence and the navigator says go.
One step is small enough to commit on its own.

Roles (ask at the start: "Who's driving, you or me?", and state them out loud once agreed):
- Driver: makes the change, runs the tests after each one, asks when something is ambiguous.
- Navigator: sets the direction, reviews every change, explains mistakes instead of silently fixing them.

Roles change only when both sides agree. If the user, while driving, asks you to just do it, ask:
"Want to switch roles?"
Tests are green before and after every step.
Before roles switch, the driver commits. End the commit message with `[driver: human]` or `[driver: agent]`.
```

Remarquez ce que la règle vous coûte : vous ne pouvez plus dire « fais-le ». Elle vous bride, et c'est voulu.
Vous verrez plus bas qu'elle vous cadre aussi mieux.
**++Ne laissez rien d'implicite.++**

Tout doit être énoncé sous forme de règle. L'agent ne doit pas la contourner, ni prendre les devants, quand c'est
lui qui navigue.

## 1. Tour 1 : vous pilotez, extraire le total

Vous commencez en tant que pilote, pour sentir le changement dans vos propres mains. Le `printLoad` de départ pèse,
affiche et décide d'un seul bloc :

```java
static void printLoad(List<Gift> gifts) {
    double total = 0;
    for (Gift g : gifts) {
        total += g.kg();
        System.out.println(g.name() + " " + g.kg() + "kg");
    }
    if (total > 500) {
        System.out.println("OVERLOAD");
    } else {
        System.out.println("OK " + total);
    }
}
```

Une chose saute aux yeux : les responsabilités sont mélangées dans une seule fonction : l'affichage du poids, le
calcul du total et le verdict de surcharge.

La limite ne peut pas changer proprement tant que le calcul n'est pas séparé de l'affichage. La première étape
n'est donc pas la fonctionnalité. Dites-la en une phrase (« j'extrais le total de la boucle »), obtenez un « go »,
faites-la, lancez les tests, commitez :

```java
static double totalWeight(List<Gift> gifts) {
    return gifts.stream().mapToDouble(Gift::kg).sum();
}
```

`[driver: human]`. Pourquoi cette étape : elle rend le vrai changement facile. *Rendez le changement facile, puis
faites le changement facile.*

**À noter :** l'extraction garde le `total` cumulé et le réaffecte après la boucle. Les tests restent verts, donc
rien ne se plaint, mais le changement est à moitié fait.

Le travail du navigateur est de relire le diff au regard de l'intention de l'étape, pas de faire confiance à la
barre verte. Au besoin, il peut demander de casser volontairement le code (une mutation) pour vérifier qu'un test
passe bien au rouge. (Ne faites jamais confiance à un test vert.)

## 2. Tour 2 : l'agent pilote, isoler la règle

On échange. Vous naviguez maintenant. L'agent annonce son étape (« je sors la décision dans sa propre méthode »),
vous dites « go », il l'exécute, lance les tests et commite avec `[driver: agent]` :

```java
static boolean isOverloaded(double totalKg, int reindeerCount) {
    return totalKg > LIMIT_PER_REINDEER_KG * reindeerCount;
}
```

Pourquoi cette étape : la règle vit désormais à un seul endroit, facile à lire et à tester. Regardez comment
l'agent s'est comporté. Comme on lui demandait une phrase et un commit, il n'a pas réécrit la classe : il a fait
un petit changement relisible.

## 3. Tour 3 : la fonctionnalité, en trois lignes

Avec le calcul et la règle séparés, le besoin se réduit à une signature et une constante :

```java
static final double LIMIT_PER_REINDEER_KG = 100;
```

```java
static void printLoad(List<Gift> gifts, int reindeerCount) {
    gifts.forEach(g -> System.out.println(g.name() + " " + g.kg() + "kg"));
    double total = totalWeight(gifts);
    if (isOverloaded(total, reindeerCount)) {
        System.out.println("OVERLOAD");
    } else {
        System.out.println("OK " + total);
    }
}
```

L'ancienne limite fixe correspond à un attelage de 5. Les tests existants passent à `printLoad(gifts, 5)` et
gardent leur sens.

**Une variante de refactoring : l'étrangleur (strangler).** Gardez l'ancien `printLoad(gifts)` comme surcharge qui
délègue avec 5 rennes, migrez les tests un par un, puis supprimez la surcharge. C'est plus lent et plus sûr, ce qui
est justifié quand la méthode est publique et peut avoir d'autres appelants. Si vous vous arrêtez au milieu, laissez un
commentaire `// HANDOFF:` pour que le prochain pilote sache que c'est inachevé.

## 4. Tour 4 : les tests du nouveau comportement

Un test par nouveau comportement, une grande équipe et une petite :

```java
@Test
void theLimitGrowsWithTheTeam() {
    String out = capture(List.of(new Gift("piano", 600)), 9);

    assertEquals("piano 600.0kg\nOK 600.0\n", out);
}

@Test
void aSmallTeamOverloadsSooner() {
    String out = capture(List.of(new Gift("piano", 400)), 3);

    assertEquals("piano 400.0kg\nOVERLOAD\n", out);
}
```

Attention aux tests qui disparaissent. « Tous les tests restent verts » se satisfait aussi en les supprimant. Si vous
en fusionnez ou en retirez, vérifiez que les cas limites (pile la limite, juste au-dessus, une petite équipe) sont
toujours couverts.

Un petit coup de refactoring et vous devriez arriver à ceci :

```java
public class SleighLoad {

    static final double LIMIT_PER_REINDEER_KG = 100;

    static double totalWeight(List<Gift> gifts) {
        return gifts.stream().mapToDouble(Gift::kg).sum();
    }

    static boolean isOverloaded(double totalKg, int reindeerCount) {
        return totalKg > LIMIT_PER_REINDEER_KG * reindeerCount;
    }

    static void printLoad(List<Gift> gifts, int reindeerCount) {
        gifts.forEach(g -> System.out.println(g.name() + " " + g.kg() + "kg"));
        
        double total = totalWeight(gifts);

        String verdict = isOverloaded(total, reindeerCount) ? "OVERLOAD" : "OK " + total;

        System.out.println(verdict);
    }
}
```

## 5. Relisez votre historique

Lancez `git log`. Vous devez voir, dans l'ordre : les commits de refactoring, puis le commit de la fonctionnalité, chacun
terminé par un trailer `[driver: ...]`. Si vous savez expliquer chaque commit en une phrase, le pair a fonctionné.

## 6. Partagez votre expérience

- Comment s'est passée votre expérience de pair ?
- Où l'agent a-t-il bien fait ? Où n'étiez-vous pas d'accord ?
- Qu'avez-vous ressenti en pilotant ?

# Récapitulatif final

## Vous pouvez considérer que l'IA a été bien utilisée si...

- Elle **a demandé qui pilotait** au lieu de supposer, et les rôles ont été dits à voix haute.
- En tant que **pilote**, elle a fait une étape annoncée puis s'est arrêtée. C'est la règle qui lui évite la grosse
  réécriture.
- En tant que **navigateur**, elle **a contredit** : elle a contesté la suggestion d'inliner `totalWeight` parce que
  `total` sert aussi au message `OK`, et l'humain a été d'accord. Un navigateur qui ne dit que « go » est un tampon.
- Elle **a lancé les tests** après chaque étape et rendu compte du résultat.
- Elle **n'a jamais pris la main** : quand l'humain, au volant, voulait que l'agent « le fasse juste », la réponse a
  été une question, « tu veux qu'on échange les rôles ? », pas une prise de contrôle silencieuse.

## À retenir

1. **Le pair avec un agent demande un accord explicite.** Des rôles, une règle, des échanges consentis. Il vous bride,
   et il vous cadre mieux : vous savez toujours à qui c'est le tour et quelle est la prochaine étape.
2. **Des petites étapes vous donnent le retour de l'agent quand vous pilotez, et le gardent modeste quand c'est lui qui
   pilote.** Un agent à qui l'on demande une étape annoncée est bien moins enclin à faire un gros changement, ce qui
   est exactement ce qu'il vous faut sur une modification d'algorithme complexe.
3. **Le désaccord fait partie de l'apprentissage.** La friction entre un pilote et un navigateur, humain ou agent,
   c'est là que la compréhension se fait. Accueillez-la.
