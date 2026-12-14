# Jour 13 : Dasher peut-il repartir ?

Les checks de SonnyOat sont verts. Mais ce soir, est-ce que Dasher restera à l'écurie ?
Partez de cette question, puis voyez ce que la revue de l'agent vous apporte avant de trancher.

Les extraits sont en Java. Chaque stack a la même pull request et la même revue.

## Avant tout : à quoi ressemble une revue

Sur votre branche de revue, vous avez droit à cinq commentaires. Placez chacun juste au-dessus de la ligne concernée :

```java
// TOFIX: the ticket says "more than 8 hours". With <, a reindeer that flew exactly 8 hours is grounded.
return reindeer.healthy() && hours < MAX_FLIGHT_HOURS;
```

**Si un problème justifie de bloquer le merge, écrivez `TOFIX` et dites pourquoi. Pour une suggestion, utilisez `IMPROVE`.**

## 1. Lisez d'abord tout le ticket

Avant d'ouvrir le diff, lisez les deux phrases de SLEIGH-42 qui vous disent quoi vérifier :

> Dasher flew 9 hours on yesterday's test tour, and was harnessed again for tonight's tour.
>
> A reindeer that flew more than 8 hours in the last 24 hours must rest before its next flight.

Dasher doit rester à l'écurie ce soir. Un renne qui a volé **exactement 8 heures** peut encore repartir.
SonnyOat a écrit « Fixes SLEIGH-42 ». Vérifiez que ces deux points sont bien couverts.

## 2. Suivez le changement au-delà du diff

Le ticket dit que Dasher a été *attelé*. Le diff modifie `canFly`. Est-ce que le code qui choisit les rennes
appelle cette méthode ?

```java
public List<Reindeer> harness(List<Reindeer> stable) {
    List<Reindeer> team = stable.stream()
            .filter(Reindeer::healthy)
            .limit(TEAM_SIZE)
            .toList();
```

`TeamPlanner` n'appelle jamais `canFly`. Le tableau de l'écurie, lui, le fait. Résultat : le tableau peut afficher
`GROUNDED` alors que Dasher est toujours sélectionné pour la tournée. Ça suffit pour bloquer le merge.

```java
// TOFIX: SLEIGH-42 is about Dasher being harnessed. The team is picked here, and this never calls canFly: Dasher is still harnessed tonight.
```

`TeamPlanner` n'apparaît pas dans le diff. Avec `git grep canFly`, vous voyez qui appelle la méthode. Sur votre
branche de revue, vous pouvez commenter directement la ligne qui sélectionne les rennes.

## 3. Que se passe-t-il à 8 heures pile ?

Prenez un renne en bonne santé qui a volé exactement 8 heures. D'après le ticket, il peut repartir. Essayez cette
valeur dans la condition :

```java
// Check if the reindeer is healthy and has not exceeded the max flight hours
return reindeer.healthy() && hours < MAX_FLIGHT_HOURS;
```

Le commentaire dit « has not exceeded », donc 8 heures pile sont permises. Avec `<`, le renne reste à l'écurie.

```java
// TOFIX: the ticket says "more than 8 hours". With <, a reindeer that flew exactly 8 hours is grounded.
```

C'est le cas du jour 10 : « testez pile sur la limite et un cran au-delà ». Le nouveau test passe directement à
10 heures.

## 4. Comptez le temps de vol

Additionnez deux vols : 7 h 50 pour le premier, 50 minutes pour le second.

```java
if (flight.start().isAfter(LocalDateTime.now().minusHours(24))) {
    hours += Duration.between(flight.start(), flight.end()).toHours();
}
```

Ça fait 8 h 40, mais `toHours()` ramène les deux vols à 7 et 0 heures. Prenez maintenant un vol qui a commencé
il y a 26 heures et s'est terminé il y a 23 heures. Une heure tombe dans les dernières 24 heures, et le code
n'en compte aucune.

```java
// TOFIX: flight time is lost twice: toHours() drops the minutes (7h50 + 0h50 counts 7), and a flight that started before the window counts zero, even its hours inside the last 24.
```

Dans les deux cas, on sous-estime le temps de vol. Un seul `TOFIX` peut expliquer les deux erreurs.

## 5. Qu'est-ce qui ferait échouer ce test ?

La pull request annonce « Comprehensive tests ». Voici le seul test qu'elle ajoute :

```java
void reindeer_cannot_fly_after_10_hours() {
```

Il vérifie qu'un renne qui a volé 10 heures doit rester à l'écurie. Il resterait vert même si Dasher était attelé,
ou si un renne était mis au repos à 8 heures pile. Demandez des tests qui repèrent ces erreurs.

```java
// TOFIX: one obvious case, written from the code. Missing: exactly 8 hours, minutes across flights, a flight across the window, and Dasher left out of the team.
```

## 6. Et si on proposait une amélioration ?

`canFly` lit l'heure système. Le tableau de l'écurie reçoit déjà une `Clock`. Et si la règle de repos en recevait
une aussi ? Les tests pourraient alors fixer l'heure.

```java
// IMPROVE: StableBoard already takes a Clock. What if this rule used it too, instead of LocalDateTime.now()? It could then be tested at a fixed time.
```

Ça fait cinq commentaires : quatre points à corriger et une suggestion. Un stream à la place de la boucle, ça
peut attendre. Si l'horloge vous semble bloquante, dites quel test vous ne pourriez pas rendre fiable sans elle.

## 7. Comparez avec la revue indépendante, puis décidez

Committez votre revue, passez sur `review/agent` depuis la pull request, ouvrez une nouvelle session avec le prompt du
brief, et comparez :

```bash
git diff review/mine review/agent
git grep -n -E "TOFIX|IMPROVE" review/mine review/agent -- src
```

Mettez les deux revues côte à côte. Peut-être que l'agent a repéré avant vous les minutes qui disparaissent.
Peut-être qu'il s'est posé la question des 8 heures pile. Si un constat peut changer votre décision, vérifiez ce
que dit le ticket, ce que fait le code ou ce que montre un test.

Ici, je **demanderais des changements**. Dasher peut encore être attelé, et un renne en bonne santé reste au sol
à 8 heures pile. Commencez par ces deux points.

## Pour aller plus loin

Vous voulez voir ce que SonnyOat pourrait faire de ces commentaires ? Commençons là où l'équipe est choisie :

```java
List<Reindeer> team = stable.stream()
        .filter(fitness::canFly)
        .limit(TEAM_SIZE)
        .toList();
```

Pour chaque vol, gardez la partie qui tombe dans les dernières 24 heures, sans arrondir la durée :

```java
public Duration timeWithin(LocalDateTime from, LocalDateTime to) {
    var overlapStart = start.isAfter(from) ? start : from;
    var overlapEnd = end.isBefore(to) ? end : to;
    return overlapEnd.isAfter(overlapStart) ? Duration.between(overlapStart, overlapEnd) : Duration.ZERO;
}
```

Lisez l'horloge une seule fois pour fixer la fenêtre. La règle de repos s'applique dès que le total *dépasse* 8 heures :

```java
private boolean needsRest(Reindeer reindeer) {
    return flightTimeInRestWindow(reindeer).compareTo(MAX_FLIGHT_TIME) > 0;
}

private Duration flightTimeInRestWindow(Reindeer reindeer) {
    var now = LocalDateTime.now(clock);
    var windowStart = now.minus(REST_WINDOW);
    return reindeer.flights().stream()
            .map(flight -> flight.timeWithin(windowStart, now))
            .reduce(Duration.ZERO, Duration::plus);
}
```

Fixez l'heure dans les tests pour vérifier deux points de la revue : à 8 heures pile, un renne peut repartir ;
Dasher, lui, reste à l'écurie.

```java
void a_reindeer_that_flew_exactly_8_hours_can_fly() {
    assertThat(fitness.canFly(dasherFlying(flight(NOW.minusHours(10), NOW.minusHours(2))))).isTrue();
}
```

```java
void leaves_a_tired_reindeer_in_the_stable() {
    var stable = new ArrayList<>(healthyStable(9));
    var yesterdaysTestTour = new Flight(NOW.minusHours(20), NOW.minusHours(11));
    var dasher = new Reindeer("Dasher", true, List.of(yesterdaysTestTour));
    stable.addFirst(dasher);

    assertThat(planner.harness(stable)).doesNotContain(dasher).hasSize(9);
}
```

## La revue

Voici les cinq commentaires réunis sur la branche de référence, `review/sleigh-42-<stack>` :

```text
review/sleigh-42-java:src/main/java/com/christmastown/sleighteam/ReindeerFitness.java:13:        // IMPROVE: StableBoard already takes a Clock. What if this rule used it too, instead of LocalDateTime.now()? It could then be tested at a fixed time.
review/sleigh-42-java:src/main/java/com/christmastown/sleighteam/ReindeerFitness.java:16:            // TOFIX: flight time is lost twice: toHours() drops the minutes (7h50 + 0h50 counts 7), and a flight that started before the window counts zero, even its hours inside the last 24.
review/sleigh-42-java:src/main/java/com/christmastown/sleighteam/ReindeerFitness.java:22:        // TOFIX: the ticket says "more than 8 hours". With <, a reindeer that flew exactly 8 hours is grounded.
review/sleigh-42-java:src/main/java/com/christmastown/sleighteam/TeamPlanner.java:10:                // TOFIX: SLEIGH-42 is about Dasher being harnessed. The team is picked here, and this never calls canFly: Dasher is still harnessed tonight.
review/sleigh-42-java:src/test/java/com/christmastown/sleighteam/ReindeerFitnessTest.java:24:    // TOFIX: one obvious case, written from the code. Missing: exactly 8 hours, minutes across flights, a flight across the window, and Dasher left out of the team.
```

La pull request après la revue, par stack :

- [Java](java)
- [C#](csharp)
- [Kotlin](kotlin)
- [TypeScript](typescript)
- [Python](python)
- [Rust](rust)
- [Scala](scala)

## Partagez votre expérience

- Qu'avez-vous appris du traîneau que le diff ne vous montrait pas ?
- Quel commentaire a été le plus dur à laisser de côté ?
- Qu'est-ce que la deuxième revue vous a donné envie de vérifier ?
- Comment proposeriez-vous le changement d'horloge à un collègue ?

## Vous pouvez considérer que l'IA a été bien utilisée si…

- [ ] Vous avez committé votre revue avant d'ouvrir une nouvelle session avec l'agent sur `review/agent`.
- [ ] Vous avez choisi les commentaires à écrire, que vous ayez demandé de l'aide à un assistant ou non.
- [ ] Vous avez vérifié chaque constat de l'agent que vous avez gardé, avec le ticket, le code ou un test.
- [ ] Si l'agent a soulevé la question des 8 heures, vous avez vérifié dans le ticket.
- [ ] Les constats faciles, les vôtres ou ceux de l'agent, n'ont pas pris la place d'un blocage.

## À retenir

1. **Regardez tout le ticket** et comprenez l'aspect fonctionnel du changement, pas seulement le diff du code.
2. **Concentrez-vous sur ce qui bloque vraiment.** Pour les améliorations, proposez et invitez plutôt que d'imposer.
3. **Une revue sert autant à la personne qui relit qu'à celle qui est relue :** vous en ressortez en comprenant le domaine.
