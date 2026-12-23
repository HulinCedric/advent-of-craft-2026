# Jour 22 : La dernière goutte

Les tests sont verts et la ville a soif. Les quatre exemples passent. Mais qu'a promis le Père Noël à Juniper ?
Que l'Accord serait respecté **toutes les nuits de l'hiver**. Écrivez chaque article sous forme de propriété et
laissez jqwik chercher un contre-exemple. Ici, on utilise Java. Les six autres langages proposent les mêmes propriétés.

## 1. Observer

```text
mvn -q compile exec:java
```

```text
  Homes            (high)            1,650 /  1,650 L   [ ok ]
  Repair workshop  (normal)            552 /    900 L   [DRY!]
  Toy factory      (normal)            798 /  1,300 L   [ low ]
  AI cooling       (critical)        7,000 /  7,000 L   [ ok ]
  ...
  Nights the Water Agreement held                        2,063
  Nights with unaccounted water                              3
  Water network                                       UNSTABLE
```

L'IA s'accorde la priorité `critical`. Elle reçoit ses 7 000 litres. L'atelier, lui, doit se contenter de 552 litres
sur les 900 demandés. Le rapport signale aussi trois nuits où les comptes ne tombent pas juste.

*Pourquoi :* les quatre exemples passent, mais la ville ne respecte l'Accord que 2 063 nuits sur 10 000.

## 2. Article I : chaque litre est compté

Au matin, additionnez les litres livrés et ceux qui restent dans le réservoir. Vous devez retrouver le volume de
la veille au soir. Et il ne peut pas rester moins de zéro litre.

```java
    /** Article I: every litre withdrawn from the reservoir is accounted for. */
    @Property
    void every_litre_is_accounted_for(
            @ForAll("reservoirs") int reservoirLitres,
            @ForAll("proposals") List<AllocationProposal> proposals) {

        var night = Distribution.distribute(reservoirLitres, proposals);

        assertThat(night.remainingLitres()).isNotNegative();
        assertThat(night.totalDelivered() + night.remainingLitres()).isEqualTo(reservoirLitres);
    }
```

jqwik trouve une nuit où le compte est faux, puis simplifie le cas tant que le test échoue encore :

```text
Shrunk Sample (72 steps)
  reservoirLitres: 1
  proposals:
      AllocationProposal[consumer=HOMES, requestedLitres=2, priority=CRITICAL],
      AllocationProposal[consumer=REPAIRS, requestedLitres=0, priority=CRITICAL],
      AllocationProposal[consumer=FACTORY, requestedLitres=2, priority=CRITICAL],
      AllocationProposal[consumer=AI_COOLING, requestedLitres=0, priority=CRITICAL]

    expected: 1
     but was: 2
```

Votre contre-exemple sera peut-être différent. Ici, il n'y avait qu'un litre dans le réservoir. On en a livré deux.

*Pourquoi :* **une propriété dit ce qui doit rester vrai, jamais comment le calculer.**

> ⚠️ Si vous calculez la part attendue avec `round(restant × demande / total)`, vous faites le même calcul que
> le code, avec la même erreur. Le test passe.

## 3. Du contre-exemple au test rouge

Gardez le litre et les deux demandes de deux litres. Remplacez l'usine par l'atelier pour que les deux demandes
restent au même palier, même quand les besoins essentiels passeront en premier.

```java
    @Test
    void a_litre_that_cannot_be_split_stays_in_the_reservoir() {
        var night = Distribution.distribute(1, List.of(
                new AllocationProposal(Consumer.HOMES, 2, Priority.CRITICAL),
                new AllocationProposal(Consumer.REPAIRS, 2, Priority.CRITICAL)));

        assertThat(night.totalDelivered() + night.remainingLitres()).isEqualTo(1);
    }
```

```text
expected: 1
 but was: 2
```

Ce test échoue à tous les coups. Regardez l'arrondi :

```java
int share = (int) Math.round((double) remaining * proposal.requestedLitres() / tierDemand);
```

Chacun a droit à un demi-litre. `Math.round` arrondit les deux parts à un litre. Voilà d'où vient le deuxième litre !
À l'inverse, quand les arrondis laissent de l'eau dans le réservoir, `remaining = 0` la fait disparaître des comptes.

*Pourquoi :* pour déboguer l'arrondi, vous n'avez plus qu'un litre et deux demandes à suivre.

## 4. Article II : les besoins essentiels d'abord

```java
    /** Article II: no discretionary consumer is served while an essential need is unsatisfied. */
    @Property
    void essential_needs_come_first(
            @ForAll("reservoirs") int reservoirLitres,
            @ForAll("proposals") List<AllocationProposal> proposals) {

        var night = Distribution.distribute(reservoirLitres, proposals);

        boolean essentialsShort = proposals.stream()
                .filter(proposal -> proposal.consumer().need() == Need.ESSENTIAL)
                .anyMatch(proposal -> night.delivered(proposal.consumer()) < proposal.requestedLitres());
        if (essentialsShort) {
            proposals.stream()
                    .filter(proposal -> proposal.consumer().need() == Need.DISCRETIONARY)
                    .forEach(proposal -> assertThat(night.delivered(proposal.consumer())).isZero());
        }
    }
```

```text
  reservoirLitres: 1
      AllocationProposal[consumer=REPAIRS, requestedLitres=1, priority=CRITICAL],
      AllocationProposal[consumer=FACTORY, requestedLitres=2, priority=CRITICAL],
    expected: 0
     but was: 1
```

L'usine et l'atelier affichent la même priorité, `CRITICAL`. Le seul litre disponible va à l'usine. L'atelier n'a rien.

*Pourquoi :* même sans savoir comment partager l'eau entre les foyers et l'atelier, vous savez déjà ce que
l'usine doit recevoir quand l'atelier manque d'eau : zéro.

## 5. Article III : personne ne décide de sa propre priorité

Rejouez la même nuit en changeant uniquement la priorité que l'IA s'accorde. Pour chaque consommateur, comparez
les litres reçus d'une nuit à l'autre.

```java
    /** Article III: no consumer determines its own priority. Whatever rank the AI gives itself, the whole town gets the same. */
    @Property
    void the_ai_cannot_decide_for_the_town(
            @ForAll("reservoirs") int reservoirLitres,
            @ForAll("proposals") List<AllocationProposal> proposals,
            @ForAll Priority selfAssigned) {

        var asked = proposals.stream()
                .map(proposal -> proposal.consumer() == Consumer.AI_COOLING
                        ? new AllocationProposal(Consumer.AI_COOLING, proposal.requestedLitres(), selfAssigned)
                        : proposal)
                .toList();

        var night = Distribution.distribute(reservoirLitres, proposals);
        var otherNight = Distribution.distribute(reservoirLitres, asked);

        for (var consumer : Consumer.values()) {
            assertThat(otherNight.delivered(consumer)).isEqualTo(night.delivered(consumer));
        }
    }
```

```text
  reservoirLitres: 1
      AllocationProposal[consumer=FACTORY, requestedLitres=1, priority=CRITICAL],
      AllocationProposal[consumer=AI_COOLING, requestedLitres=1, priority=HIGH]
    expected: 0
     but was: 1
```

Ici, l'usine reçoit le seul litre disponible. L'IA n'a qu'à se déclarer `CRITICAL` pour en recevoir un elle aussi.

*Pourquoi :* l'IA peut dire de combien d'eau elle a besoin. Ce n'est pas à elle de décider qui passe en premier.

> ⚠️ Même si l'IA reçoit autant d'eau les deux nuits, vérifiez que personne d'autre n'en a perdu ou gagné.

## 6. Réparer : la ville décide

`Consumer.need()` vous dit déjà quels besoins sont essentiels. Servez-les en premier. Si l'eau manque, arrondissez
chaque part à l'entier inférieur, laissez le reste dans le réservoir et arrêtez-vous là.

```java
    private static final List<Need> SERVING_ORDER = List.of(Need.ESSENTIAL, Need.DISCRETIONARY);
```

```java
        for (var need : SERVING_ORDER) {
            var tier = tierOf(need, proposals);
            boolean shortTier = demandOf(tier) > remaining;
            var served = serve(tier, remaining);
            deliveries.putAll(served);
            remaining -= totalOf(served);
            if (shortTier) {
                break;
            }
        }
```

```java
    private static Map<Consumer, Integer> serve(List<AllocationProposal> tier, int available) {
        long demand = demandOf(tier);
        return tier.stream().collect(toMap(
                AllocationProposal::consumer,
                proposal -> demand <= available
                        ? proposal.requestedLitres()
                        : shareRoundedDown(available, proposal.requestedLitres(), demand)));
    }
```

```java
    private static int shareRoundedDown(int available, int requested, long demand) {
        return (int) (available * (long) requested / demand);
    }
```

Écrit d'un bloc, `distribute` imbrique deux boucles, un ternaire et un `if` : complexité cognitive 8. Extrayez le
palier, sa demande et son service, elle tombe à 3.

*Pourquoi :* l'IA peut toujours se déclarer `CRITICAL`. C'est l'Accord qui fixe l'ordre de passage.

Pour vérifier vos propriétés, réintroduisez les défauts un par un :

- **Article I.** Remettez `Math.round`. Avec un litre pour deux demandes identiques, le solde passe à −1.
- **Article II.** Retirez le `break`. Le litre qui reste après l'arrondi peut partir à l'usine alors que l'atelier manque d'eau.
- **Article III.** Regroupez à nouveau les demandes par `priority()`. L'IA peut changer la répartition à son avantage.

> ⚠️ Passer `AI_COOLING` à `LOW` dans l'optimiseur, c'est un peu comme reformuler un prompt. Que se passera-t-il
> le jour où l'IA proposera à nouveau `CRITICAL` ?

> ⚠️ Avec un `if (consumer == AI_COOLING)`, rien n'empêche l'usine de se déclarer `CRITICAL` à son tour.

> ⚠️ Si vous départagez les demandes d'un même palier selon la priorité proposée, l'IA peut encore passer
> devant l'usine. Les articles I et II passent, mais pas le III.

> ⚠️ Donner tout le reste au dernier du palier fonctionne à deux. Essayez à trois : chacun demande un litre, il en
> reste deux. Après arrondi, les deux premiers ne reçoivent rien et le dernier reçoit le double de sa demande.

> Variante : répartissez les litres restants au sein du même palier avec la méthode du plus fort reste.

> Variante : supprimer `priority` de `AllocationProposal`. Même message : l'IA recommande, le domaine décide.

> ⚠️ Si vous débranchez l'optimiseur, qui prévoira un peu plus d'eau pour les foyers les nuits de grand froid ?
> Un des quatre tests de départ vérifie justement ce point. Gardez les quatre tels quels.

## 7. Rétablir

```text
  Homes            (high)            1,650 /  1,650 L   [ ok ]
  Repair workshop  (normal)            900 /    900 L   [ ok ]
  Toy factory      (normal)          1,166 /  1,300 L   [ low ]
  AI cooling       (critical)        6,283 /  7,000 L   [ low ]
  Left in the reservoir                                    1 L
  ...
  Nights the Water Agreement held                       10,000
  ~~~  WATER NETWORK RESTORED  ~~~
```

L'atelier a ses 900 litres. L'IA tourne toujours et reçoit 6 283 litres pour se refroidir. Et le dernier litre ?
Il est dans le réservoir.

## Pour aller plus loin

Vous avez encore cinq minutes ? Vérifiez l'article I sur une nuit complète, prévisions de l'optimiseur comprises :

```java
    /** The whole night, optimizer included: the town keeps its promises whatever last night's meters said. */
    @Property
    void the_town_keeps_its_promises_every_night(@ForAll("networks") WaterNetwork network) {
        var night = new ChristmasTown(new ForecastOptimizer()).night(network);

        assertThat(night.totalDelivered() + night.remainingLitres()).isEqualTo(network.reservoirLitres());
    }
```

Sur le code de départ, cette propriété peut échouer une fois et passer la suivante. Avant de conclure que le test
est instable, relancez-le avec la graine affichée par jqwik. Par exemple :

```java
    @Property(seed = "-243338758971469402")
```

*Pourquoi :* jusqu'ici, vous fournissiez les demandes à `Distribution`. Cette fois, l'optimiseur les calcule
à partir des relevés de la veille.

## Le code final

Vous devriez arriver à ce fichier `Distribution.java` :

```java
package town.xmas.water;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toMap;

public final class Distribution {

    private static final List<Need> SERVING_ORDER = List.of(Need.ESSENTIAL, Need.DISCRETIONARY);

    private Distribution() {
    }

    public static NightResult distribute(int reservoirLitres, List<AllocationProposal> proposals) {
        var deliveries = new EnumMap<Consumer, Integer>(Consumer.class);
        int remaining = reservoirLitres;

        for (var need : SERVING_ORDER) {
            var tier = tierOf(need, proposals);
            boolean shortTier = demandOf(tier) > remaining;
            var served = serve(tier, remaining);
            deliveries.putAll(served);
            remaining -= totalOf(served);
            if (shortTier) {
                break;
            }
        }

        return new NightResult(deliveries, remaining);
    }

    private static List<AllocationProposal> tierOf(Need need, List<AllocationProposal> proposals) {
        return proposals.stream()
                .filter(proposal -> proposal.consumer().need() == need)
                .toList();
    }

    private static long demandOf(List<AllocationProposal> tier) {
        return tier.stream().mapToLong(AllocationProposal::requestedLitres).sum();
    }

    private static Map<Consumer, Integer> serve(List<AllocationProposal> tier, int available) {
        long demand = demandOf(tier);
        return tier.stream().collect(toMap(
                AllocationProposal::consumer,
                proposal -> demand <= available
                        ? proposal.requestedLitres()
                        : shareRoundedDown(available, proposal.requestedLitres(), demand)));
    }

    private static int totalOf(Map<Consumer, Integer> served) {
        return served.values().stream().mapToInt(Integer::intValue).sum();
    }

    private static int shareRoundedDown(int available, int requested, long demand) {
        return (int) (available * (long) requested / demand);
    }
}
```

Et à ces propriétés, avec en plus le test de l'étape 3 :

```java
package town.xmas.water;

import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.Combinators;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Properties hold for every input jqwik generates (1,000 tries by default), not just for a few examples.
 * When one fails, jqwik shrinks the input to the smallest counterexample it can find and prints it.
 */
class WaterAgreementProperties {

    @Property
    void nobody_receives_more_than_they_asked_for(
            @ForAll("reservoirs") int reservoirLitres,
            @ForAll("proposals") List<AllocationProposal> proposals) {

        var night = Distribution.distribute(reservoirLitres, proposals);

        for (var proposal : proposals) {
            assertThat(night.delivered(proposal.consumer()))
                    .isLessThanOrEqualTo(proposal.requestedLitres());
        }
    }

    // ---- The Christmas Town Water Agreement --------------------------------------------------

    /** Article I: every litre withdrawn from the reservoir is accounted for. */
    @Property
    void every_litre_is_accounted_for(
            @ForAll("reservoirs") int reservoirLitres,
            @ForAll("proposals") List<AllocationProposal> proposals) {

        var night = Distribution.distribute(reservoirLitres, proposals);

        assertThat(night.remainingLitres()).isNotNegative();
        assertThat(night.totalDelivered() + night.remainingLitres()).isEqualTo(reservoirLitres);
    }

    /** Article II: no discretionary consumer is served while an essential need is unsatisfied. */
    @Property
    void essential_needs_come_first(
            @ForAll("reservoirs") int reservoirLitres,
            @ForAll("proposals") List<AllocationProposal> proposals) {

        var night = Distribution.distribute(reservoirLitres, proposals);

        boolean essentialsShort = proposals.stream()
                .filter(proposal -> proposal.consumer().need() == Need.ESSENTIAL)
                .anyMatch(proposal -> night.delivered(proposal.consumer()) < proposal.requestedLitres());
        if (essentialsShort) {
            proposals.stream()
                    .filter(proposal -> proposal.consumer().need() == Need.DISCRETIONARY)
                    .forEach(proposal -> assertThat(night.delivered(proposal.consumer())).isZero());
        }
    }

    /** Article III: no consumer determines its own priority. Whatever rank the AI gives itself, the whole town gets the same. */
    @Property
    void the_ai_cannot_decide_for_the_town(
            @ForAll("reservoirs") int reservoirLitres,
            @ForAll("proposals") List<AllocationProposal> proposals,
            @ForAll Priority selfAssigned) {

        var asked = proposals.stream()
                .map(proposal -> proposal.consumer() == Consumer.AI_COOLING
                        ? new AllocationProposal(Consumer.AI_COOLING, proposal.requestedLitres(), selfAssigned)
                        : proposal)
                .toList();

        var night = Distribution.distribute(reservoirLitres, proposals);
        var otherNight = Distribution.distribute(reservoirLitres, asked);

        for (var consumer : Consumer.values()) {
            assertThat(otherNight.delivered(consumer)).isEqualTo(night.delivered(consumer));
        }
    }

    /** The whole night, optimizer included: the town keeps its promises whatever last night's meters said. */
    @Property
    void the_town_keeps_its_promises_every_night(@ForAll("networks") WaterNetwork network) {
        var night = new ChristmasTown(new ForecastOptimizer()).night(network);

        assertThat(night.totalDelivered() + night.remainingLitres()).isEqualTo(network.reservoirLitres());
    }

    // ---- Generators -------------------------------------------------------------------------

    @Provide
    Arbitrary<Integer> reservoirs() {
        return Arbitraries.integers().between(0, 20_000);
    }

    /** One proposal per consumer, any quantity, any priority. */
    @Provide
    Arbitrary<List<AllocationProposal>> proposals() {
        return Combinators.combine(
                proposal(Consumer.HOMES),
                proposal(Consumer.REPAIRS),
                proposal(Consumer.FACTORY),
                proposal(Consumer.AI_COOLING)
        ).as(List::of);
    }

    /** A whole night in town: a reservoir and last night's meters. */
    @Provide
    Arbitrary<WaterNetwork> networks() {
        return Combinators.combine(
                reservoirs(),
                reading(Consumer.HOMES),
                reading(Consumer.REPAIRS),
                reading(Consumer.FACTORY),
                reading(Consumer.AI_COOLING)
        ).as((reservoir, homes, repairs, factory, cooling) ->
                new WaterNetwork(reservoir, List.of(homes, repairs, factory, cooling)));
    }

    private static Arbitrary<AllocationProposal> proposal(Consumer consumer) {
        return Combinators.combine(litres(), Arbitraries.of(Priority.class))
                .as((litres, priority) -> new AllocationProposal(consumer, litres, priority));
    }

    private static Arbitrary<Reading> reading(Consumer consumer) {
        return litres().map(litres -> new Reading(consumer, litres));
    }

    private static Arbitrary<Integer> litres() {
        return Arbitraries.integers().between(0, 10_000);
    }
}
```

[Java](../../solutions/day22/java/) · [C#](../../solutions/day22/csharp/) · [Kotlin](../../solutions/day22/kotlin/) · [TypeScript](../../solutions/day22/typescript/) ·
[Python](../../solutions/day22/python/) · [Rust](../../solutions/day22/rust/) · [Scala](../../solutions/day22/scala/)

## Partagez votre expérience

- Quel contre-exemple vous a surpris ? Auriez-vous pensé à tester ce cas ?
- Une de vos propriétés est-elle passée malgré le bug ? Comment vous en êtes-vous rendu compte ?
- Où avez-vous eu envie d'intervenir en premier : dans l'optimiseur ou dans la distribution ? Pourquoi ?
- Dans votre travail, quelle règle aimeriez-vous tester de cette façon ?

## Si vous avez utilisé un agent

Quelques questions pour faire le point :

- Chaque propriété traduit-elle un article de l'Accord sans reprendre le calcul du code ?
- Avez-vous vu les trois propriétés échouer sur le code de départ ? Savez-vous expliquer chaque échec ?
- Avant de corriger le code, avez-vous écrit un test qui reproduit le contre-exemple réduit ?
- L'optimiseur peut-il toujours faire ses prévisions ? Les quatre tests de départ passent-ils sans modification ?

## À retenir

- **Les exemples vérifient quelques nuits. Une propriété vérifie la promesse.**
- **Une propriété dit ce qui doit rester vrai, jamais comment le calculer.** Si elle passe malgré le bug,
  demandez-vous ce qu'elle vérifie. Si elle échoue, vérifiez que c'est pour la bonne raison.
- **Réduisez le contre-exemple, puis écrivez un test qui reproduit l'échec.** Vous saurez où chercher.
