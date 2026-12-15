# Jour 14 : Le planificateur des rennes

Seize fichiers et 56 tests pour trier neuf rennes. Lequel montreriez-vous au maître d'écurie pour lui prouver que
Rudolph est toujours en tête ? Commencez par là. C'est plus facile de supprimer du code quand on sait quels tests
protègent les règles du métier.

## Avant tout : vérifiez la formation de ce soir

Lancez le golden master. Il exécute `Main` et compare la formation affichée à celle du fichier de référence :

```
=== Sleigh Formation ===
  Position 1: Rudolph    (55.0 mph) [LEAD]
  Position 2: Comet      (44.1 mph)
  ...
```

**L'affichage doit rester strictement identique.** Vous pouvez changer la façon dont `Main` obtient la formation,
mais pas ce qu'il affiche.

Essayez de trier les rennes du plus lent au plus rapide. Le golden master passe au rouge ? Annulez la modification
et relancez le test.

## 1. Repérez les tests sociables

Pour chaque test, posez-vous la question : s'il passait au rouge, qu'est-ce que je dirais au maître d'écurie ?

Dans `ReindeerSchedulerServiceTest`, six tests vous donnent une réponse claire. Prenez celui-ci : Comet est plus
rapide, mais c'est bien Rudolph qui mène l'attelage.

```java
@Test
void shouldPlaceRudolphInLeadEvenWhenHeIsNotTheFastest() {
    SchedulingResult result = service().scheduleTeam(List.of(reindeer("Comet", 44.1), rudolph(30.0)));
    assertEquals("Rudolph", names(result).get(0));
}
```

Les cinq autres vérifient que les rennes suivent Rudolph du plus rapide au plus lent, que les inaptes restent
à l'écurie, qu'un seul renne ne suffit pas, que dix, c'est trop, et qu'il faut au moins deux rennes aptes à voler.

Ces tests sont **sociables** : ils appellent le même service que `Main` et laissent les classes travailler ensemble.
Marquez ces six tests et le golden master. Ce sont ces sept tests qui font foi.

**Pourquoi ?** Parmi les 49 autres tests, certains vérifient les mêmes règles dans `DefaultSleighPositionAssignerTest`.
D'autres testent les getters, le builder ou la publication d'événements. Avant de les supprimer, regardez qui se sert
encore du code qu'ils testent.

## 2. Supprimez le code dont personne ne se sert

Lisez le commentaire dans `SchedulingEventPublisher`. On garde cette classe « au cas où ». En dehors des tests,
qui écoute ces événements ? Personne. Supprimez la classe, le listener, le type d'événement et les tests associés.

Pour calculer la vitesse, il n'y a qu'une seule stratégie. Elle renvoie la vitesse telle quelle :

```java
@Override
public double calculateEffectiveSpeed(Reindeer reindeer) {
    return reindeer.getSpeedRating();
}
```

Autant trier directement les rennes par vitesse. Voici le comparateur qu'on utilisera avec le record `Reindeer`
de l'étape 4 :

```java
private static final Comparator<Reindeer> RUDOLPH_THEN_FASTEST =
        Comparator.comparing((Reindeer r) -> !r.name().equals("Rudolph"))
                .thenComparing(Comparator.comparingDouble(Reindeer::speed).reversed());
```

**Pourquoi ?** Chaque fois que vous cherchez à comprendre comment la vitesse est calculée, vous ouvrez une classe
de plus pour découvrir qu'elle ne calcule rien. Voilà ce que coûte une stratégie gardée « au cas où » (YAGNI).

**Pourquoi vérifier le nom ?** La règle dit que Rudolph est en tête. Avec un booléen, on pourrait tout aussi bien
mettre Comet à sa place. Personne ne nous l'a demandé.

## 3. Regroupez les règles dans une seule fonction

Le service demande à une autre classe de placer les rennes, puis range le résultat dans un `SchedulingResult`.
Une seule fonction suffit : elle renvoie la formation ou lève une exception qui explique pourquoi l'équipe ne peut
pas prendre le départ.

```java
public static List<Reindeer> formation(List<Reindeer> team) {
    if (team == null || team.size() < 2 || team.size() > 9) {
        throw new IllegalArgumentException("Team size must be 2-9, got: " + (team == null ? 0 : team.size()));
    }
    List<Reindeer> formation = team.stream()
            .filter(Reindeer::fitForDuty)
            .sorted(RUDOLPH_THEN_FASTEST)
            .toList();
    if (formation.size() < 2) {
        throw new IllegalArgumentException("Not enough fit reindeer for duty, got: " + formation.size());
    }
    return formation;
}
```

Dans `Main`, appelez `ReindeerScheduler.formation(ReindeerScheduler.STANDARD_TEAM)`. Relancez le golden master.

**Pourquoi ?** Les six tests couvrent déjà les règles. Maintenant que plus rien n'appelle la classe qui plaçait
les rennes, vous pouvez la supprimer avec ses tests.

**Attention :** si seuls les tests utilisent encore l'ancienne API, adaptez-les pour qu'ils appellent la même
fonction que `Main`.

## 4. Un renne tient en trois champs

Pour placer un renne, le planificateur a besoin de son nom et de sa vitesse. Il doit aussi savoir si le renne
est apte à voler. Un record suffit :

```java
public record Reindeer(String name, double speed, boolean fitForDuty) {
}
```

Remplacez `ReindeerFactory` par `STANDARD_TEAM`, la liste des neuf rennes qui voleront le soir de Noël.

**Pourquoi ?** Pas besoin d'une interface et d'un builder pour trois valeurs. Les tests du planificateur utilisent
déjà le record. Supprimez les tests des getters, du builder et de `equals` en même temps que les anciennes classes.

**Variante :** si vous préférez une exception métier, un seul type d'exception suffit pour tous les motifs de refus.

## 5. Adaptez les six tests sociables

Gardez les six exemples dans une même classe de test et appelez directement `formation`. Quand une équipe est
refusée, vérifiez aussi le motif du refus :

```java
@Test
void a_team_of_one_is_refused() {
    var refusal = assertThrows(IllegalArgumentException.class,
            () -> ReindeerScheduler.formation(List.of(fit("Rudolph", 55.0))));
    assertEquals("Team size must be 2-9, got: 1", refusal.getMessage());
}
```

**Pourquoi ?** Avec un seul renne, impossible d'avoir deux rennes aptes à voler. Si vous vérifiez seulement qu'une
exception a été levée, le test peut passer pour la mauvaise raison.

Remplacez `team.size() < 2` par `team.size() < 1`. Quel message obtenez-vous maintenant ? Annulez la modification.

## Le code final

Trois fichiers au lieu de seize, sept tests au lieu de 56.

```java
package com.christmastown.scheduling;

public record Reindeer(String name, double speed, boolean fitForDuty) {
}
```

```java
package com.christmastown.scheduling;

import java.util.Comparator;
import java.util.List;

public final class ReindeerScheduler {

    static final List<Reindeer> STANDARD_TEAM = List.of(
            new Reindeer("Rudolph", 55.0, true),
            new Reindeer("Comet", 44.1, true),
            new Reindeer("Prancer", 43.2, true),
            new Reindeer("Dasher", 42.5, true),
            new Reindeer("Donner", 42.0, true),
            new Reindeer("Blitzen", 41.7, true),
            new Reindeer("Dancer", 41.0, true),
            new Reindeer("Cupid", 40.5, true),
            new Reindeer("Vixen", 39.8, true));

    private static final Comparator<Reindeer> RUDOLPH_THEN_FASTEST =
            Comparator.comparing((Reindeer r) -> !r.name().equals("Rudolph"))
                    .thenComparing(Comparator.comparingDouble(Reindeer::speed).reversed());

    private ReindeerScheduler() {
    }

    public static List<Reindeer> formation(List<Reindeer> team) {
        if (team == null || team.size() < 2 || team.size() > 9) {
            throw new IllegalArgumentException("Team size must be 2-9, got: " + (team == null ? 0 : team.size()));
        }
        List<Reindeer> formation = team.stream()
                .filter(Reindeer::fitForDuty)
                .sorted(RUDOLPH_THEN_FASTEST)
                .toList();
        if (formation.size() < 2) {
            throw new IllegalArgumentException("Not enough fit reindeer for duty, got: " + formation.size());
        }
        return formation;
    }
}
```

```java
package com.christmastown.scheduling;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        List<Reindeer> formation = ReindeerScheduler.formation(ReindeerScheduler.STANDARD_TEAM);
        System.out.println("=== Sleigh Formation ===");
        for (int i = 0; i < formation.size(); i++) {
            Reindeer r = formation.get(i);
            String label = (i == 0) ? " [LEAD]" : "";
            System.out.printf("  Position %d: %-10s (%.1f mph)%s%n", i + 1, r.name(), r.speed(), label);
        }
    }
}
```

[Tests du planificateur (Java)](../../solutions/day14/java/src/test/java/com/christmastown/scheduling/ReindeerSchedulerTest.java)

Solutions complètes : [Java](../../solutions/day14/java) · [C#](../../solutions/day14/csharp) · [Kotlin](../../solutions/day14/kotlin) · [TypeScript](../../solutions/day14/typescript) · [Python](../../solutions/day14/python) · [Rust](../../solutions/day14/rust) · [Scala](../../solutions/day14/scala)

## Partagez votre expérience

- Quel test avez-vous hésité à supprimer ? Qu'est-ce qui vous a fait trancher ?
- Qu'avez-vous ressenti en supprimant du code qui marchait ?
- Où vous êtes-vous arrêté ? Avec cinq minutes de plus, que supprimeriez-vous encore ?

## Récapitulatif

**Si vous avez travaillé avec un agent, qui prenait les décisions ?**

- Vous avez choisi les tests à garder avant que l'agent ne supprime quoi que ce soit.
- Avant de supprimer du code, l'agent vous a montré qui s'en servait encore, ou a vérifié que plus personne ne s'en servait.
- Le golden master était au vert après chaque modification.
- L'agent n'a ajouté ni méthode ni paramètre pour les seuls besoins d'un test.
- Il vous a proposé une modification à la fois. C'est vous qui avez tranché.

### À retenir

- **Repérez les tests sociables.** Avec le golden master, ce sont eux qui font foi.
- **Gardez les tests qui expriment une règle métier.** Rudolph reste en tête, même si la classe qui l'y plaçait disparaît.
- **Supprimez le code dont personne ne se sert.** Quand une classe disparaît, supprimez aussi les tests qui n'ont
  de sens que pour elle.
- **Un modèle n'a pas besoin d'abstraction.** Ici, un renne tient en trois champs. Testez-le via le planificateur.
