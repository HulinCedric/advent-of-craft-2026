# Jour 08 : Pas de test rouge, pas de prime

Quatre signalements, tous les tests au vert. Ce jour ne parle pas de corriger des bugs, il parle de les prouver : une
prime se gagne avec un test qui échoue sur le code d'aujourd'hui, pour la raison que vous nommez. Ensuite seulement,
vous corrigez. Les exemples sont en Java ; on vous demandait de corriger un bug, ce pas-à-pas corrige les quatre pour
que vous puissiez comparer.

## Avant tout : votre tableau des primes

Une ligne par signalement : la cause que vous soupçonnez, et le test qui la prouve.

| Prime | Suspect | Test rouge | Rouge aujourd'hui ? |
|---|---|---|---|
| 1, Pip | un bip par relevé bas | deux relevés bas, un elfe : attend 1 bip | oui : 2 bips |

**Un test que vous n'avez jamais vu rouge ne réclame rien.** Un test écrit après la correction peut être vert pour
n'importe quelle raison.

## 1. Les six bips de Pip

Le service boucle sur les relevés à l'intérieur de la boucle sur les elfes, et bipe pour chaque relevé bas du quartier.
Plusieurs relevés de la même baisse, plusieurs bips.

```java
    @Test
    void pagesEachNightElfOnceForTheZoneWithTheLowestLevel() {
        LeakAlerts service = serviceWith(new Reading("north", 9), new Reading("north", 4));

        service.alertsFor("north", List.of(new Elf("Pip", 3)));

        assertThat(paged).hasSize(1);
        assertThat(paged.get(0).level()).isEqualTo(4);
    }
```

Sur le code de départ, il échoue avec deux bips. C'est la raison que nomme le signalement : la même baisse, lue deux
fois.

```java
        Optional<Reading> lowest = readings.allReadings().stream()
                .filter(r -> r.zone().equals(zone) && r.level() < LOW_WATER_LEVEL)
                .min(Comparator.comparingInt(Reading::level));
```

Un bip par elfe de nuit, avec le niveau le plus bas du quartier.

*Pourquoi :* un signalement raconte un instant. Demandez-vous comment le même effet peut se reproduire : plus de
relevés, plus d'elfes, le même elfe deux fois.

> ⚠️ Le rouge ne suffit pas : lisez *pourquoi* c'est rouge. Une équipe avec trois fois Pip et un seul relevé passe
> aussi au rouge, et un `distinct()` la remet au vert. Le bug signalé par Pip est toujours là : deux relevés bas le
> bipent encore deux fois.

## 2. La base des capteurs qui sature

`allReadings()` est appelée dans la boucle sur les elfes : une lecture complète par elfe de nuit. Comptez les lectures.

```java
    @Test
    void readsTheSensorsOnceWhateverTheNumberOfElves() {
        AtomicInteger reads = new AtomicInteger();
        LeakAlerts service = new LeakAlerts(() -> {
            reads.incrementAndGet();
            return List.of(new Reading("north", 5));
        }, pager, "test-key", Clock.fixed(NOW, ZoneOffset.UTC));

        service.alertsFor("north", List.of(new Elf("Pip", 3), new Elf("Wren", 4), new Elf("Bo", 3)));

        assertThat(reads).hasValue(1);
    }
```

Trois lectures sur le code de départ. La correction est déjà à l'étape 1 : la base est lue une fois, avant la boucle.

*Pourquoi :* « c'est pire quand l'équipe de nuit est nombreuse » désigne le cas limite. Votre test a besoin de plus d'un
elfe pour le montrer.

## 3. Le build qui échoue une nuit sur trois

Le test de l'heure compare l'alerte à l'horloge murale, avec une marge de 350 ms. L'alerte est datée *avant* l'envoi et
la pause de 200 ms :

```java
        assertThat(alert.at()).isCloseTo(Instant.now(), within(350, ChronoUnit.MILLIS));
```

Une machine un peu lente suffit à franchir la ligne. N'attendez pas que ça arrive : provoquez-le. Donnez au test
d'origine un bipeur qui met 200 ms, et il échoue à chaque exécution. Le test instable se reproduit à la demande.

Ensuite, injectez une horloge et vérifiez l'instant exact :

```java
    @Test
    void stampsTheAlertWithTheClockTimeEvenWhenThePagerIsSlow() {
        Pager slowPager = (apiKey, alert) -> sleep(200);
        LeakAlerts service = serviceWith(slowPager, new Reading("north", 5));

        Alert alert = service.alertsFor("north", List.of(new Elf("Pip", 3))).get(0);

        assertThat(alert.at()).isEqualTo(NOW);
    }
```

```java
            Alert alert = new Alert(elf.name(), level, clock.instant());
```

*Pourquoi :* un test qui échoue de temps en temps attend une condition. Un collaborateur lent est un cas limite de plus
de votre système.

> ⚠️ Élargir la marge, relancer le test ou le désactiver cache le problème. Supprimer la pause le fait passer et casse
> le bipeur (étape 5).

> Variante : une base de relevés lente le reproduit aussi, tant que le test échoue à chaque exécution pour cette raison.

## 4. La nuit de Wren

Personne n'arrive à la reproduire, parce que chaque test a un seul elfe et un bipeur qui ne tombe jamais en panne.
Regardez ce qui entoure la boucle :

```java
        try { // a pager hiccup must never take the night shift down
            ...
        } catch (RuntimeException e) {
            // already logged by the gateway
        }
```

Les deux commentaires mentent. Quand le bipeur de Pip échoue, l'exception arrête la boucle et personne après lui n'est
bipé. Pip passe avant Wren dans l'équipe. Modélisez ce collaborateur en panne :

```java
    @Test
    void keepsPagingTheNightShiftWhenOnePagerFails() {
        Pager pipsPagerIsAtTheRepairShop = (apiKey, alert) -> {
            if (alert.elf().equals("Pip")) {
                throw new IllegalStateException("pager offline");
            }
            paged.add(alert);
        };
        LeakAlerts service = serviceWith(pipsPagerIsAtTheRepairShop, new Reading("north", 5));

        List<Alert> reported = service.alertsFor("north", List.of(new Elf("Pip", 3), new Elf("Wren", 4)));

        assertThat(paged).extracting(Alert::elf).containsExactly("Wren");
        assertThat(reported).extracting(Alert::elf).containsExactly("Wren");
    }
```

Sur le code de départ, Wren n'est jamais bipée, et le rapport liste encore Pip : l'alerte était ajoutée avant l'envoi.
Bipez chaque elfe indépendamment, et ne rapportez que ce qui est parti :

```java
            if (tryToPage(alert)) {
                paged.add(alert);
            }
```

```java
    private boolean tryToPage(Alert alert) {
        try {
            pager.send(pagerApiKey, alert);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }
```

*Pourquoi :* le symptôme nomme Wren, la cause est le bipeur de Pip. Demandez-vous ce qui se passe quand un collaborateur
dit non, dans un test, avant que la production ne vous pose la question.

> ⚠️ Supprimer le catch-all n'est pas la correction : toute la tournée plante et Wren n'est toujours pas bipée. Le test
> attend Wren bipée, pas une exception.

> ⚠️ Wren bipée mais Pip toujours dans le rapport : la moitié de la prime.

## 5. La pause qui a l'air coupable

```java
                    Thread.sleep(200); // pager gateway drops messages faster than 5/s
```

Un test de vitesse sur `alertsFor` passe au rouge. Il prouve que le service est lent, pas qu'il a tort : la passerelle
perd les messages au-delà de cinq par seconde. Gardez la pause, et épinglez-la pour que personne ne « l'optimise » :

```java
    @Test
    void leavesAGapBetweenPagesBecauseTheGatewayDropsFastMessages() {
        LeakAlerts service = serviceWith(new Reading("north", 5));

        service.alertsFor("north", List.of(new Elf("Pip", 3), new Elf("Wren", 4)));

        long gapMillis = (pagedAtNanos.get(1) - pagedAtNanos.get(0)) / 1_000_000;
        assertThat(gapMillis).isGreaterThanOrEqualTo(LeakAlerts.PAGER_GAP_MILLIS - 10);
    }
```

*Pourquoi :* un test rouge est une preuve, pas un verdict. C'est à vous de juger ce qu'il prouve.

## 6. Ce qu'aucun test ne peut prouver en rouge

Certains risques ne font échouer aucun test aujourd'hui. Notez-les au tableau comme des questions, pas comme des
corrections :

- la clé du bipeur est dans le code : elle en sort, et elle doit être **changée**, elle est dans l'historique git ;
- la règle de l'équipe de nuit était écrite deux fois (`isNightShift`, `onNight`) : identiques aujourd'hui. Elle vit
  désormais à un seul endroit, `Elf.isOnNightShift()` ;
- `12` : dans quelle unité, et pourquoi ? Demandez avant de le nommer. La solution l'appelle `LOW_WATER_LEVEL`, qui ne
  promet aucune unité.

## 7. Isolez la boucle

Les quatre primes sont payées et les tests sont verts : vous pouvez refactorer. `alertsFor` fait deux choses, trouver le
relevé le plus bas et biper l'équipe de nuit. Donnez un nom à la boucle :

```java
    public List<Alert> alertsFor(String zone, List<Elf> elves) {
        Optional<Reading> lowest = readings.allReadings().stream()
                .filter(r -> r.zone().equals(zone) && r.level() < LOW_WATER_LEVEL)
                .min(Comparator.comparingInt(Reading::level));
        if (lowest.isEmpty()) {
            return List.of();
        }
        return pageTheNightShift(elves, lowest.get().level());
    }

    private List<Alert> pageTheNightShift(List<Elf> elves, int level) {
        List<Alert> paged = new ArrayList<>();
        for (Elf elf : elves) {
            if (!elf.isOnNightShift()) {
                continue;
            }
            Alert alert = new Alert(elf.name(), level, clock.instant());
            if (tryToPage(alert)) {
                paged.add(alert);
            }
            waitForPager();
        }
        return paged;
    }
```

*Pourquoi :* chaque méthode répond à une seule question. La boucle n'est plus sous une condition, et la méthode
qui bipe l'équipe le dit.

## Le code final

Vous devriez arriver à :

```java
package com.christmastown.leakalerts;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Pages the elves on night shift when the water level of a zone drops.
 */
public class LeakAlerts {

    static final int LOW_WATER_LEVEL = 12;
    static final long PAGER_GAP_MILLIS = 200;

    private final ReadingStore readings;
    private final Pager pager;
    private final String pagerApiKey;
    private final Clock clock;

    public LeakAlerts(ReadingStore readings, Pager pager, String pagerApiKey, Clock clock) {
        this.readings = readings;
        this.pager = pager;
        this.pagerApiKey = pagerApiKey;
        this.clock = clock;
    }

    public List<Alert> alertsFor(String zone, List<Elf> elves) {
        Optional<Reading> lowest = readings.allReadings().stream()
                .filter(r -> r.zone().equals(zone) && r.level() < LOW_WATER_LEVEL)
                .min(Comparator.comparingInt(Reading::level));
        if (lowest.isEmpty()) {
            return List.of();
        }
        return pageTheNightShift(elves, lowest.get().level());
    }

    private List<Alert> pageTheNightShift(List<Elf> elves, int level) {
        List<Alert> paged = new ArrayList<>();
        for (Elf elf : elves) {
            if (!elf.isOnNightShift()) {
                continue;
            }
            Alert alert = new Alert(elf.name(), level, clock.instant());
            if (tryToPage(alert)) {
                paged.add(alert);
            }
            waitForPager();
        }
        return paged;
    }

    private boolean tryToPage(Alert alert) {
        try {
            pager.send(pagerApiKey, alert);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    public int nightCoverage(List<Elf> elves) {
        return (int) elves.stream().filter(Elf::isOnNightShift).count();
    }

    private void waitForPager() {
        try {
            Thread.sleep(PAGER_GAP_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
```

```java
package com.christmastown.leakalerts;

import java.util.Set;

public record Elf(String name, int shift) {

    private static final Set<Integer> NIGHT_SHIFTS = Set.of(3, 4);

    public boolean isOnNightShift() {
        return NIGHT_SHIFTS.contains(shift);
    }
}
```

[Java](../../solutions/day08/java/) · [C#](../../solutions/day08/csharp/) · [Kotlin](../../solutions/day08/kotlin/) · [TypeScript](../../solutions/day08/typescript/) · [Python](../../solutions/day08/python/) · [Rust](../../solutions/day08/rust/) · [Scala](../../solutions/day08/scala/)

## Partagez votre expérience

- De quelle prime étiez-vous sûr, avant de ne plus l'être ?
- Un test est-il passé au rouge pour une raison inattendue ? Qu'en avez-vous fait ?
- Qu'avez-vous ressenti à repousser la correction tant que vous n'aviez pas vu rouge ?

## Si vous avez utilisé un agent

Vous pouvez considérer qu'il a été bien utilisé si :

- vous avez vu chaque test rouge sur le code de départ avant toute correction, et lu le message d'échec ;
- vous savez dire, pour chaque test rouge, quel signalement il prouve et pourquoi ;
- l'agent n'a pas corrigé en même temps qu'il testait, et n'a pas touché à la pause.

## À retenir

1. **Pas de test rouge, pas de prime, et lisez au-delà du signalement.** Un bug est traité quand un test l'a fait
   échouer sur le code d'aujourd'hui, pour la raison que vous nommez, avant la correction.
2. **Cherchez les cas limites de votre système.** Un signalement raconte un instant : comment ce même bug peut-il
   revenir ?
3. **Modélisez votre collaborateur en panne,** pour ne pas le découvrir en production.
