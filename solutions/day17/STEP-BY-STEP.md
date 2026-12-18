# Jour 17 : La relève

Ce soir, vous n'avez pas changé une seule ligne de code. Mais sauriez-vous expliquer pourquoi l'alarme de
la pompe, acquittée à 03:14, est de nouveau sur le tableau à 03:30 ?

Votre agent peut lire tout le code du Watchmaker en quelques secondes. Comprendre ce qu'il fait, c'est une autre histoire.

## Avant tout : à quoi ressemble une section

Pour savoir à quelle heure l'alarme va réapparaître, Opustelius n'a que votre documentation.
**Consacrez une section à chaque règle. Précisez les valeurs, les cas limites et donnez un exemple.** Comme ceci :

```markdown
## Acquitter une alarme (ACK)

ACK masque une alarme en cours pendant 15 minutes (5 minutes pour le traîneau).
À l'instant précis où le délai expire, la tuile est encore masquée. Elle réapparaît au prochain rafraîchissement du tableau.

- Pompes : alarme acquittée à 22:14:00, encore masquée à 22:29:00, de retour sur le tableau à 22:29:30.
```

Savoir que `Alarm.sign` enregistre une signature ne dit pas à Opustelius quand l'alarme va réapparaître.

## 1. Décalez l'heure d'observation d'une seconde

Partez des trois questions d'Alberon. Pour les pompes, rejouez exactement les mêmes événements,
mais regardez le tableau une seconde plus tard. À votre avis, qu'allez-vous voir ?

```sh
java -cp target/classes town.Replay "2026-12-01 | PUMPS | 03:10:00 SHIFT Ivy, 03:12:30 TRIP PUMPS, 03:14:00 ACK PUMPS | 03:29:29"
# 2026-12-01  PUMPS  DARK
java -cp target/classes town.Replay "2026-12-01 | PUMPS | 03:10:00 SHIFT Ivy, 03:12:30 TRIP PUMPS, 03:14:00 ACK PUMPS | 03:29:30"
# 2026-12-01  PUMPS  RED@Ivy
```

Cette seconde d'écart révèle deux règles. À 03:29:00, exactement 15 minutes après l'acquittement,
l'alarme est encore masquée. Le tableau ne se rafraîchit qu'à la minute pile et 30 secondes plus tard.
L'alarme réapparaît donc à 03:29:30. Ajoutez `--ledger` pour voir ce que le registre des incidents indique sur la pompe.

*Pourquoi ?* Tant que vous n'avez pas rejoué le scénario pour vérifier la règle, ce n'est qu'une hypothèse.

## 2. Lisez les données avant les classes

La plupart des chiffres sont dans `stations.tsv` et `watchmaker.properties`, pas dans le code :

```text
# station    intake  hold  feeds  code  peal   revised
SLEIGH       90      300   -      SL    .-.-   2009
RESERVOIR    180     -     PUMPS  RE    --     1998
```

Si vous vous étiez arrêté à `Signature.STANDARD_HOLD`, vous auriez documenté un délai de 15 minutes pour
toutes les stations. Et vous vous seriez trompé pour le traîneau : son délai est de 300 secondes, soit 5 minutes.
Le réservoir aussi fait exception : deux avertissements peuvent y déclencher une alarme jaune même s'ils
sont espacés de 180 secondes, contre 90 ailleurs.

## 3. Mettez votre compréhension des règles à l'épreuve avec l'agent

La tentation est grande de demander à votre agent de documenter tout le Watchmaker. Et il s'en sortira probablement très bien.

Maintenant, fermez la documentation. Pouvez-vous expliquer quand l'alarme de la pompe va réapparaître ?

Si vous hésitez, demandez à votre agent de chercher un contre-exemple :

> Explique-moi en deux lignes chaque règle qui influence l'affichage du tableau. Précise les valeurs et les cas limites.
> Ensuite, mets mon explication à l'épreuve : trouve un scénario dans lequel elle aboutit au mauvais résultat.
> Pose-moi deux questions maximum à la fois.

Écrivez chaque règle avec vos mots, puis rejouez le scénario pour la vérifier (étape 1).

**Notez aussi ce qui vous surprend.** Voici un extrait du document de passation :

```markdown
## Étrange mais vrai

- Un ACK envoyé avant le déclenchement de l'alarme n'a aucun effet, même si l'alarme se déclenche juste après.
- Acquitter une alarme rouge annule l'escalade au bout de dix minutes. Une fois le délai écoulé, la cloche sonne quand même si personne n'est au pupitre.
- Même acquittée, l'alarme rouge d'une station masque l'alarme jaune de la station qu'elle alimente.
- Si personne n'est au pupitre, les alarmes jaunes ne s'affichent pas.
```

*Attention :* l'agent documentera volontiers chaque classe. Le télégraphe, le planning, les carillons et le
convertisseur de carnets ne changent jamais le tableau. Laissez-les de côté.

## 4. Suivez une tuile dans le code

Pour comprendre comment le Watchmaker détermine ce qui s'affiche, suivez `ControlRoom` → `Painter` → `Board`.
Dans `Board.paint`, regardez quelles alarmes sont écartées et comment `recipient` choisit un destinataire.
C'est là qu'interviennent `Suppression` et `BellTower` :

```java
List<Tile> paint(Instant at) {
    return book.open().stream()
            .filter(alarm -> !alarm.isSigned(at))
            .filter(alarm -> !suppression.hides(alarm, at))
            .sorted(Comparator.comparing(Alarm::openedAt))
            .flatMap(alarm -> recipient(alarm, at)
                    .map(name -> new Tile(alarm.station(), alarm.level(), name)).stream())
            .toList();
}
```

À trois heures du matin, vous préférez lire cinq paragraphes ou suivre un schéma ?

```mermaid
flowchart TD
    O{"Alarme ouverte ?"} -- non --> DARK1["DARK"]
    O -- oui --> S{"Encore masquée par un ACK ?"}
    S -- oui --> DARK2["DARK"]
    S -- non --> L{"Niveau ?"}
    L -- jaune --> H{"Ordre de travaux ou fournisseur en rouge ?"}
    H -- oui --> DARK3["DARK"]
    H -- non --> C{"Commis au pupitre ?"}
    C -- oui --> YC["YELLOW@commis"]
    C -- non --> DARK4["DARK"]
    L -- rouge --> B{"Pupitre vide ou alarme rouge depuis plus de 10 min sans ACK ?"}
    B -- oui --> BELL["RED@BELL"]
    B -- non --> RC["RED@commis"]
```

Une fois le délai écoulé, suivez deux fois la branche rouge : d'abord avec Ivy au pupitre, puis sans personne.
Opustelius peut-il trouver les deux réponses dans votre documentation ?

## 5. Pendant l'astreinte avec Opustelius : montrez, vérifiez, écrivez

Pour chaque rapport, indiquez à Opustelius une section, ou deux si une seule règle ne suffit pas.
Vous vous surprendrez peut-être à lui expliquer quelque chose que vous pensiez avoir déjà documenté.

Que manquait-il ? Un exemple ? Un cas limite ? Un titre qui lui aurait permis de trouver la bonne section ?

Rejouez le scénario pour vérifier votre réponse, puis complétez la documentation. Le prochain elfe de garde
n'aura pas accès à votre conversation.

*Variante :* en guise d'index, ajoutez au début un tableau qui renvoie à la bonne section pour chaque cas de figure.

## Vous devriez obtenir

Un document de passation d'une dizaine de sections, une par règle, avec les cas surprenants et un schéma de décision.
Comparez le vôtre à la version de référence (en anglais) :
[Java](../../solutions/day17/java/documentation/README.md) · [C#](../../solutions/day17/csharp/documentation/README.md) ·
[Kotlin](../../solutions/day17/kotlin/documentation/README.md) · [TypeScript](../../solutions/day17/typescript/documentation/README.md) ·
[Python](../../solutions/day17/python/documentation/README.md)

## Partagez votre expérience

- Quel rapport vous a fait changer une règle que vous pensiez connaître ?
- Quelle règle vous a semblé être un bug ? L'avez-vous écrite ?
- Au petit matin, quelle partie de votre documentation avait le plus aidé Opustelius ?

## Récapitulatif

Vous pouvez considérer que l'IA a été bien utilisée si :

- vous savez expliquer chaque règle avec vos mots et votre agent a cherché des contre-exemples ;
- chaque section décrit une règle, ses valeurs et ses cas limites plutôt qu'une classe ;
- les règles étranges sont écrites, pas corrigées ;
- les chiffres de `stations.tsv` et `watchmaker.properties` sont dans la documentation ;
- un schéma ou un tableau montre comment le Watchmaker détermine ce qui s'affiche ;
- vous avez ajouté à la documentation les explications données pendant la nuit.

### À retenir

- Une bonne documentation permet de répondre à une question sans avoir à lire le code.
- Précisez les valeurs, les cas limites et donnez un exemple. C'est souvent là que se cachent les malentendus.
- Servez-vous de votre agent pour mettre votre compréhension à l'épreuve. Si vous ne savez pas expliquer une règle, continuez à creuser.
- Documentez aussi les comportements surprenants. Quelqu'un finira bien par tomber dessus.
