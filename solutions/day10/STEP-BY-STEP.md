# Jour 10 : Les changements que personne n'a vus

Le répartiteur est juste, la suite est verte et couverte à 100 %. Alors, un test remarquerait-il qu'un traîneau chargé
à 1 200 kg pile reste au sol ? Non. PIT trouve quatre changements qui échappent aux tests : `>` → `>=` sur la charge,
`<` → `<=` sur les rennes, la condition du brouillard inversée, et la réponse du contrôle aérien remplacée par `true`.

Le rapport peut nous donner des pistes pour voir les angles morts de nos tests.

## 1. Lire le rapport de départ

Le premier lancement annonce **12 mutants tués sur 16**. Chaque survivant est une ligne qui pourrait être fausse sans
qu'un seul test passe au rouge.

| Survivant (PIT) | Ligne | Ce que ça veut dire |
|---|---|---|
| changed conditional boundary | `loadKg() > MAX_LOAD_KG` | un traîneau à 1 200 kg pile n'est jamais testé |
| changed conditional boundary | `reindeer() < reindeerNeeded` | 8 rennes pile, ou 9 dans le brouillard, ne sont jamais testés |
| negated conditional | `forecast.foggy()` | le test du brouillard fait voler 10 rennes, assez dans tous les cas |
| replaced boolean return with true | `return cleared` | le contrôle aérien dit toujours oui |

**Pourquoi :** 100 % de couverture prouve que chaque ligne a tourné. Les survivants montrent les lignes que personne
n'a vérifiées.

## 2. Introduire le mutant à la main

Avant d'écrire un test, faites le changement vous-même :

```java
if (sleigh.loadKg() >= MAX_LOAD_KG) {   // was >
```

Lancez les tests : vert. C'est l'angle mort. Remettez le code en état, écrivez le test, puis réintroduisez le
mutant :

```java
@Test
@DisplayName("a sleigh loaded exactly to the limit flies")
void at_the_limit() {
    var sleigh = new Sleigh("RUDOLPH-1", 1_200, 9, Route.NORTH_ATLANTIC);

    assertThat(dispatcher.dispatch(sleigh)).isTrue();
}
```

Rouge : le mutant est mort. Remettez le code en état.

**Pourquoi :** un mutant à la main ne demande qu'un passage des tests, pas un rapport complet. Les tests répondent en
quelques millisecondes : c'est votre boucle de feedback. Gardez vos trois lancements du rapport pour ce que vous ne
pouvez pas deviner.

Jour 1 : « le casser exprès pour voir le test réagir ». Ici, vous le faites sur chaque ligne que le rapport signale,
et sur celles qu'il ne signale pas.

## 3. Tester les limites

Chaque survivant à la limite est un cas limite qui manque : une valeur pile sur la limite, une juste au-delà.

```java
assertThat(dispatcher.dispatch(sleigh(1_200, 8))).isTrue();   // on the load limit
assertThat(dispatcher.dispatch(sleigh(1_201, 8))).isFalse();  // one kilo over
assertThat(dispatcher.dispatch(sleigh(300, 7))).isFalse();    // one reindeer short
```

Dans le brouillard, neuf rennes volent et huit restent au sol. Avec huit rennes qui volent par temps clair, cette paire
tue aussi la condition du brouillard inversée.

**Pourquoi :** les tests de départ utilisent 5 000 kg et 3 rennes. Loin de la limite, `>` et `>=` disent la même
chose.

## 4. Rendre les mocks stricts

La suite de départ répond oui à toutes les questions, pour tous les tests :

```java
@BeforeEach
void calmNight() {
    lenient().when(weather.forecastFor(any())).thenReturn(Forecast.clear());
    lenient().when(control.clear(any(), any())).thenReturn(true);
}
```

Supprimez-la. Chaque test ne prépare que la question exacte qu'il attend, et le contrôle aérien dit non une fois :

```java
private void forecast(Forecast forecast) {
    when(weather.forecastFor(Route.NORTH_ATLANTIC)).thenReturn(forecast);
}

private void flightControlAnswers(boolean cleared) {
    when(control.clear("RUDOLPH-1", Route.NORTH_ATLANTIC)).thenReturn(cleared);
}

@Test
@DisplayName("grounds a sleigh that flight control does not clear, without announcing it")
void grounds_a_sleigh_flight_control_refuses() {
    forecast(Forecast.clear());
    flightControlAnswers(false);

    assertThat(dispatcher.dispatch(sleigh(300, 8))).isFalse();

    verify(board, never()).announce(any(), any());
}
```

En mode strict (le défaut de Mockito), un appel avec d'autres arguments fait échouer le test.

**Pourquoi :** un mock qui répond à n'importe quelle question est d'accord avec n'importe quel code.
`return cleared` → `return true` survivait parce que le contrôle aérien ne disait jamais non.

- ⚠️ Attention : `verifyNoMoreInteractions` partout tue aussi des mutants, mais il lie les tests à chaque appel du
  code. Gardez-le pour les cas où l'absence d'appel est le comportement.
- Variante : des fakes écrits à la main (une station météo qui lit ses prévisions dans une table) tuent les mêmes
  mutants et se lisent bien.

## 5. Regarder au-delà du rapport

Le lancement final annonce 16 sur 16. Essayez maintenant ce que le rapport ne fait jamais.

**Passer le mauvais argument.** Demandez la météo d'une route fixe, ou annoncez le mauvais indicatif. Avec `any()`,
personne ne le remarque. Des réponses préparées sur les arguments exacts attrapent l'indicatif ; une seule route ne
suffit pas pour attraper une route fixe :

```java
@ParameterizedTest
@EnumSource(Route.class)
@DisplayName("dispatches a ready sleigh and announces it on its own route")
void dispatches_a_ready_sleigh(Route route) {
    when(weather.forecastFor(route)).thenReturn(Forecast.clear());
    when(control.clear("COMET-3", route)).thenReturn(true);

    assertThat(dispatcher.dispatch(new Sleigh("COMET-3", 300, 8, route))).isTrue();

    verify(board).announce("COMET-3", route);
}
```

**Supprimer une règle entière.** Retirez la vérification de la tempête. Le test de la tempête passe-t-il au rouge ?
Sans la nuit calme, le contrôle aérien n'a plus de réponse préparée dans ce test : il répond `false` par défaut et
cloue le traîneau au sol quand même :

```java
void storm() {
    forecast(Forecast.storm());

    assertThat(dispatcher.dispatch(sleigh(300, 9))).isFalse();   // still passes without the storm check
}
```

Le test passe pour la mauvaise raison, et le score affiche toujours 100 %. Vérifiez que personne d'autre n'a été
sollicité :

```java
void storm() {
    forecast(Forecast.storm());

    assertThat(dispatcher.dispatch(sleigh(300, 9))).isFalse();

    verifyNoInteractions(control, board);                         // red as soon as the storm check is gone
}
```

Jour 8 : un test doit échouer « pour la bonne raison ». Un test qui cloue le traîneau au sol parce que le contrôle
aérien a dit non par défaut ne vérifie pas sa règle.

- Variante : faites répondre `true` au contrôle aérien dans chaque test qui cloue au sol, pour que seule la règle
  testée puisse arrêter le traîneau.

**Changer la limite.** `MAX_LOAD_KG = 1_100` : avec ses mutations par défaut, PIT ne touche jamais une constante, mais
les tests de limite de l'étape 3 l'attrapent déjà.

**Pourquoi :** un score de mutation peut monter pendant qu'un test se met à passer pour la mauvaise raison.

## Le code final

Vous devriez obtenir :

```java
package com.christmastown.sleighdispatch;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Sleigh dispatcher")
class SleighDispatcherTest {

    @Mock
    WeatherStation weather;
    @Mock
    FlightControl control;
    @Mock
    DepartureBoard board;
    @InjectMocks
    SleighDispatcher dispatcher;

    private static Sleigh sleigh(int loadKg, int reindeer) {
        return new Sleigh("RUDOLPH-1", loadKg, reindeer, Route.NORTH_ATLANTIC);
    }

    private void forecast(Forecast forecast) {
        when(weather.forecastFor(Route.NORTH_ATLANTIC)).thenReturn(forecast);
    }

    private void flightControlAnswers(boolean cleared) {
        when(control.clear("RUDOLPH-1", Route.NORTH_ATLANTIC)).thenReturn(cleared);
    }

    @ParameterizedTest
    @EnumSource(Route.class)
    @DisplayName("dispatches a ready sleigh and announces it on its own route")
    void dispatches_a_ready_sleigh(Route route) {
        when(weather.forecastFor(route)).thenReturn(Forecast.clear());
        when(control.clear("COMET-3", route)).thenReturn(true);

        assertThat(dispatcher.dispatch(new Sleigh("COMET-3", 300, 8, route))).isTrue();

        verify(board).announce("COMET-3", route);
    }

    @Test
    @DisplayName("grounds a sleigh that flight control does not clear, without announcing it")
    void grounds_a_sleigh_flight_control_refuses() {
        forecast(Forecast.clear());
        flightControlAnswers(false);

        assertThat(dispatcher.dispatch(sleigh(300, 8))).isFalse();

        verify(board, never()).announce(any(), any());
    }

    @Nested
    @DisplayName("load")
    class Load {

        @Test
        @DisplayName("a sleigh loaded exactly to the limit flies")
        void at_the_limit() {
            forecast(Forecast.clear());
            flightControlAnswers(true);

            assertThat(dispatcher.dispatch(sleigh(1_200, 8))).isTrue();
        }

        @Test
        @DisplayName("one kilo over the limit grounds the sleigh before asking anyone")
        void one_kilo_over() {
            assertThat(dispatcher.dispatch(sleigh(1_201, 8))).isFalse();

            verifyNoInteractions(weather, control, board);
        }
    }

    @Nested
    @DisplayName("weather")
    class Weather {

        @Test
        @DisplayName("a storm on the route grounds the sleigh")
        void storm() {
            forecast(Forecast.storm());

            assertThat(dispatcher.dispatch(sleigh(300, 9))).isFalse();

            verifyNoInteractions(control, board);
        }

        @Test
        @DisplayName("in fog, nine reindeer fly")
        void fog_with_nine() {
            forecast(Forecast.fog());
            flightControlAnswers(true);

            assertThat(dispatcher.dispatch(sleigh(300, 9))).isTrue();
        }

        @Test
        @DisplayName("in fog, eight reindeer stay on the ground")
        void fog_with_eight() {
            forecast(Forecast.fog());

            assertThat(dispatcher.dispatch(sleigh(300, 8))).isFalse();

            verifyNoInteractions(control, board);
        }
    }

    @Nested
    @DisplayName("reindeer")
    class Reindeer {

        @Test
        @DisplayName("seven reindeer stay on the ground")
        void seven() {
            forecast(Forecast.clear());

            assertThat(dispatcher.dispatch(sleigh(300, 7))).isFalse();

            verifyNoInteractions(control, board);
        }
    }
}
```

Le répartiteur lui-même ne change pas.

[Java](../../solutions/day10/java/) · [C#](../../solutions/day10/csharp/) · [Kotlin](../../solutions/day10/kotlin/) · [TypeScript](../../solutions/day10/typescript/) ·
[Python](../../solutions/day10/python/) · [Rust](../../solutions/day10/rust/) · [Scala](../../solutions/day10/scala/)

## Partagez votre expérience

- Quel survivant vous a le plus surpris ?
- Quand avez-vous joué votre joker, et le joueriez-vous au même moment ?
- Qu'avez-vous ressenti en trouvant un changement que le rapport n'a jamais tenté ?

## Ce que le faire à la main a révélé

- Un mutant introduit vous-même montre l'angle mort avec un seul passage des tests, sans dépenser un lancement du
  rapport.
- Le rapport signale des lignes ; vous trouvez les questions qu'il ne pose jamais : un mauvais argument, une règle
  supprimée, une limite changée.

## Ce qu'il faut retenir

1. **La couverture de tests ne fait pas tout :** elle prouve qu'une ligne a tourné, pas qu'elle a été vérifiée.
2. **Un survivant à la limite est un cas limite qui manque :** testez pile sur la limite et un cran au-delà.
3. **Muter le code à la main ne coûte presque rien,** et relancer les tests dessus montre leurs angles morts.
4. **Des mocks stricts : un mock qui répond à n'importe quelle question est d'accord avec n'importe quel code.** Ne
   répondez qu'aux arguments exacts, et faites dire non au collaborateur au moins une fois.
