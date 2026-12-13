---
advent-of-craft: 2026
stack: csharp
done: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11]
---

# Mon parcours Advent of Craft 2026

## Jour 00 : Le test d’Alberon

_Suivre un vrai message dans le code, et faire des tests votre boucle de feedback la plus rapide_

### Qu’est-ce qui vous a surpris ?

Les trois tests fournis forment déjà une démarche. Le premier, vert, montre comment envoyer un signal et lire où il
arrive. Le deuxième demande à quelle heure il atteint Alberon. Le troisième ne passe qu’une fois cette heure trouvée, et
son message d’échec révèle le code de la porte. Lus dans l’ordre, ils expliquent l’énigme.

J’ai aussi été surpris d’aller aussi vite sans lire une seule ligne du câblage, alors qu’Alberon prévient de ne pas en
croire les commentaires.

### Qu’avez-vous appris, avec vos mots ?

- **Tester en boîte noire.** Je n’ai utilisé que l’API publique (`Town.Send`) et observé ce qui en sortait, sans lire ni
  modifier le code de production. Les tests sont devenus ma boucle de feedback.
- **Laisser l’échec donner la réponse.** Pour trouver l’heure, un test jetable envoie un signal à chaque heure et échoue
  dès que l’un d’eux atteint Alberon : le message d’échec donne l’heure. Pour le code, une assertion que je savais
  fausse : son message montre la vraie valeur, que je reporte dans le test pour le passer au vert.
- **Test de caractérisation, plutôt que learning test.** J’appelais ça un learning test, mais ce terme (Kent Beck, puis
  Clean Code) vise l’apprentissage d’une API ou d’une bibliothèque externe, qu’on ne possède pas. Ici, c’est le système
  lui-même que je découvrais : cela correspond aux tests de caractérisation de Michael Feathers (_Working Effectively
  with Legacy Code_), qui figent ce que le code fait réellement, pas ce qu’il devrait faire. Sa recette est exactement
  la mienne : écrire une assertion qu’on sait fausse, laisser l’échec dire le comportement, puis faire attendre ce
  comportement au test.
- **Garder ou jeter.** Le test du code de la porte décrit un comportement : il peut rester comme filet de sécurité. La
  boucle sur les heures n’est qu’une sonde : elle a servi à découvrir, elle peut être supprimée.
- **Pas besoin du debugger.** Comme le TDD y invite, les tests ont suffi : pas de breakpoint, pas de pas-à-pas dans un
  câblage trompeur.
- **Une propriété, mais pas du property-based testing.** En discutant de ma solution, on m’a fait remarquer que ma
  boucle ressemble à un test de propriété : elle affirme qu’aucune heure n’atteint Alberon, et le contre-exemple est la
  réponse. Mais un générateur aléatoire comme FsCheck n’est pas le bon outil ici : on cherche une seule valeur, pas une
  règle vraie pour toutes, et un tirage aléatoire ne garantit pas de la trouver. Sur un domaine aussi petit, énumérer
  toutes les valeurs est plus simple, déterministe et suffisant. L’approche impérative correspondait aussi mieux à ce
  que je maîtrise : je ne suis pas encore à l’aise avec les générateurs.
- **Le mot compte moins que l’intention.** Dans la discussion, d’autres crafters ont repris le terme « learning test »
  dans ce sens large de test de découverte. Je garde la nuance avec la caractérisation, mais le terme se comprend.

### Que ferez-vous autrement lundi ?

Devant du code legacy difficile à suivre, commencer par des tests de caractérisation à travers son API publique avant
d’ouvrir l’implémentation. Ils répondent vite et protègent ensuite les modifications.

Supprimer les sondes une fois la réponse trouvée, au lieu de les laisser en rouge dans la suite.

Assumer l’énumération quand elle est sensée : un test jetable, un petit domaine connu, une intention lisible. Ce n’est
pas de la force brute aveugle, et ce n’est pas un mauvais réflexe. Je garderai la prudence pour les cas où le domaine
est grand ou où chaque essai a des effets de bord, comme le rappelait la consigne pour le vrai câblage.

## Jour 01 : Le répartiteur de cadeaux qui n’arrêtait pas de casser

_Se fier à ce que fait le code, pas à ses commentaires : le figer par un test, puis le casser exprès pour voir le test réagir_

### Qu’est-ce qui vous a surpris ?

Mon envie d’aller plus loin dans le refactoring. Pendant le live, j’ai voulu redesigner, alors que je n’avais pas les
éléments pour faire émerger un design qui matérialise une connaissance que je n’ai pas encore. Voir un pattern ne veut
pas dire qu’il faut extrapoler : ça demande de la discipline.

L’exercice est justement conçu pour voir où l’on s’arrête. Un des auteurs distingue trois niveaux : le refactoring de
surface, le redesign et la refonte, qui n’est plus du refactoring. Avec YAGNI, un refactoring de surface suffit ici :
un autre crafter s’est contenté de supprimer les commentaires, et le code, qui tient dans une seule fonction, reste
lisible pour une nouvelle recrue.

Et les commentaires mentent vraiment : « under 18 » pour une limite à 13 ans, « special handling » pour le double du
fils du maire. Le total statique du maire, vestige de singleton, était la peau de banane : il rend les tests dépendants
de leur ordre dès qu’on en ajoute.

### Qu’avez-vous appris, avec vos mots ?

- **Un golden master en combinaisons.** `Combination()` de Verify croise les prénoms, les âges et la liste des enfants
  sages. Je l’ai élargi une règle à la fois, en relisant chaque rapport avant de l’approuver. Un rapport avec trois
  enfants ne prouve rien.
- **Casser exprès.** Avant de remplacer le golden master par des tests de comportement, j’ai introduit des mutations à
  la main : montants, frontières d’âge, ordre du double et du bonus. Toutes ont fait échouer un test.
- **« Do not remove » protège une fonctionnalité, pas un membre.** Le bureau du maire lit le total pour son rapport
  annuel ; le champ statique n’est qu’un détail. Je l’ai déplacé dans un `AnnualReport` injectable (le « Parameterize
  Constructor » de Michael Feathers), sans toucher la signature ni le journal de livraison.
- **Le code comme spécification.** Dans du legacy, le code fait foi. Un commentaire qui ment ou une règle obscure, comme
  Timmy reconnu à son prénom, se remonte au métier : c’est de là que viendront les vraies évolutions, et donc le bon
  moment pour redesigner.
- **Deux designs, deux compromis.** Une formule explicite, `(base + liste + jouet) × double + bonus`, rend visible
  l’ordre, qui est une règle métier : le bonus de fin d’année n’est pas doublé. Un pipeline de règles autoportées vide
  l’allocator de toute logique et permet d’ajouter une règle sans le toucher, comme des remises sur un prix ; mais
  l’ordre se cache alors dans la position d’un élément d’une liste, et seuls les tests le protègent. Un multiplicateur
  n’est pas une accumulation.
- **Le SRP entre règle et allocator.** Une règle sait si elle s’applique et ce qu’elle vaut ; l’allocator sait comment
  les règles se combinent.
- **La primitive obsession, avec mesure.** Un nombre de cadeaux et un facteur dans le même `int`, ce sont deux concepts
  mélangés. J’ai gardé les `int` : c’est assumé à cette échelle.
- **Des tests qui se lisent.** FluentAssertions, un `ChildBuilder` et un petit DSL dans le vocabulaire du brief
  (`ALittleChild().OnTheNiceList().WhoIsTheMayorsKid()`), avec des résultats attendus littéraux, jamais calculés.
- **Une table pour lire les règles d’un coup d’œil.** Un autre crafter a complété le golden master, puis couvert chaque
  branche avec un test paramétré : une ligne par cas, avec le prénom, l’âge, la liste des enfants sages, le nombre de
  cadeaux attendu et une phrase qui décrit la règle. Son refactoring s’est limité à introduire des variables et à
  supprimer les commentaires. Super idée : la table se lit comme la spécification. Comme le soulignait un des auteurs,
  déplacer la compréhension des commentaires qui mentent vers une suite de tests et des variables explicites est déjà un
  énorme pas pour comprendre du legacy : les tests deviennent une documentation exécutable.
- **La table en C#.** J’ai ajouté cette alternative à côté de ma suite : un `[Theory]` avec une ligne `[InlineData]`
  par cas, et la phrase de la règle reprise dans le `because` de FluentAssertions. Pour simplifier les tests
  combinatoires, c’est très puissant, et ça reste expressif, sans la maintenance de plein de tests qui doivent éviter de
  se chevaucher : ni builder, ni DSL, un cas de plus n’est qu’une ligne de plus. Franchement, ici, ça peut largement
  remplacer ma suite plus complexe. Seule condition : garder les frontières, 13 ans et 10 ans pile, que la table de
  départ ne testait pas. Avec elles, la table fait échouer à elle seule les quinze mutations que j’ai introduites.
- **Le revers de la table.** Un autre crafter a apprécié de lire la règle dans le message d’échec, mais en a pointé la
  limite à long terme : quand les propriétés de l’objet changent, toute la table doit se redessiner, ce qui devient
  pénible sur du code de production avec des objets d’une quinzaine de propriétés. Bien vu. Pour du combinatoire, il
  arrive qu’on spécifie sous forme de tableau, donc la table s’y prête bien ; mais elle fait un peu bloater quand on veut
  bouger les choses. Écrire chaque combinaison de comportements dans un test isolé, sans chevauchement, est plus
  fastidieux et probablement moins lisible qu’un tableau, mais plus facilement évolutif. Les deux approches sont côte à
  côte sur ma branche du jour 01 ; il y en a sûrement d’autres.

### Que ferez-vous autrement lundi ?

Décider avant de refactorer jusqu’où aller : surface, redesign ou refonte, avec YAGNI comme garde-fou. Sans besoin
d’évolution, m’arrêter à un code lisible et à une suite de tests solide.

Remonter au métier les commentaires qui mentent et les règles obscures, au lieu de les figer dans un design.

Garder le redesign pour la première vraie évolution : le filet de tests est en place, le refactoring sera rapide à ce
moment-là.

Casser le code exprès avant de faire confiance à une suite de tests.

Quand des règles se combinent sur peu de données, surtout si le métier les spécifie déjà en tableau, partir d’une table
de cas paramétrés : elle montre toutes les règles d’un coup d’œil. Y mettre les frontières de chaque règle, des deux
côtés. Quand l’objet a beaucoup de propriétés ou que les règles bougent souvent, préférer des tests isolés, sans
chevauchement : plus longs à écrire, mais plus faciles à faire évoluer.

## Jour 02 : Trois services, un seul train

_Avant de reprendre un nom, demandez-vous ce qu’il désigne pour chaque service_

### Qu’est-ce qui vous a surpris ?

Chaque formulaire se lit très bien seul. Les mots n’entrent en collision qu’une fois les trois réunis dans un même
modèle : « Order » est une lettre pour le Letter Office et un ordre de fabrication pour le Workshop 3, dont le numéro
88231-B ressemble à un numéro de lettre sans en être un. Il y a trois « Status » pour trois cycles de vie, deux « Qty »
qui ne comptent pas la même chose, et « From » désigne tantôt un enfant, tantôt un quai.

À la fin, je ne suis pas super à l’aise pour partager des modèles entre les contextes. Même si c’est le même nom, ça
enlève une souplesse de modélisation. J’ai peut-être pris une mauvaise décision et mal interprété la demande
d’Alberon.

### Qu’avez-vous appris, avec vos mots ?

- **Commencer à la main.** Une première passe du glossaire, assez grossière, avec des exemples et des hypothèses de
  nommage et de chevauchement sémantique pour et entre chaque contexte. L’IA m’a ensuite aidé à bien formuler le
  document, puis j’ai itéré avec elle en mode rubber duck : d’une part pour générer les types, d’autre part pour
  remettre en question la cohérence des types générés par rapport au glossaire.
- **Dire ce qu’un terme n’est pas.** Pour chaque terme : ce qu’il veut dire, ce qu’il n’est pas, et les mots des
  services qu’il remplace. Le « n’est pas » force à séparer ce qui se ressemble : un jouet (le modèle « wooden train »)
  n’est pas un cadeau (un train fabriqué pour un enfant), une lettre n’est pas un lot de fabrication.
- **Un statut par service.** Le souhait est accepté par le Letter Office, le lot est terminé au Workshop 3, le colis est
  livré par Dispatch. Chaque service reste maître de son état, et le glossaire dit quand un souhait est exaucé.
- **Le glossaire parle du métier, pas du code.** Ni dossier, ni type : les agrégats se lisent déjà dans les
  définitions.
- **La cohérence se joue dans l’agrégat.** Un agrégat ne doit pas pouvoir se contredire : un cadeau retrouve son enfant
  par sa lettre, un lot fabrique un jouet par souhait. Entre agrégats, la redite est normale : chacun est indépendant et
  désigne les autres par leur numéro.
- **Un domaine est un module potentiel.** Il faut voir chaque domaine comme un projet séparé. En théorie, les domaines
  ne partagent pas de modèle : un même concept peut y être modélisé autrement, sous un autre nom, parce qu’il sert un
  autre besoin. Ici, l’exercice demandait d’homogénéiser : le dossier commun aux trois services est un noyau partagé
  assumé, pas la règle.

### Que ferez-vous autrement lundi ?

Écrire la première version à la main, avec des exemples, avant de faire appel à l’IA. Puis m’en servir comme rubber
duck pour challenger la cohérence entre le glossaire et le modèle.

Avant de reprendre un nom d’un formulaire, me demander ce qu’il désigne pour chaque service.

Garder un modèle par contexte, et justifier chaque partage au lieu de le faire par défaut.

## Jour 03 : Le Golem de givre

_Je sais estimer l’effet d’un refactoring sur la complexité cognitive et vérifier ma prédiction sans changer le
comportement du code_

### Qu’est-ce qui vous a surpris ?

La gamification. Ça donne envie de rejouer plein de fois.

Pour ma première partie, j’ai réussi en 4 coups, sans perdre de vie, et mon premier coup a fait le plus de dégâts :
extraire `CrackedNeighbours` a fait passer le Golem de 51 à 35. Je l’avais annoncé à 34 : une seule erreur d’un point,
puis trois prédictions parfaites.

Pourtant, après ce premier coup, `CrackedNeighbours` pesait encore 24 : extraire une méthode ne suffit pas, la
complexité peut simplement déménager avec elle.

### Qu’avez-vous appris, avec vos mots ?

- **Prédire avant de jouer.** Sans métrique dans l’IDE, je compte moi-même, j’annonce un chiffre, puis le simulateur
  vérifie. L’écart du premier coup m’a calibré pour les suivants.
- **L’imbrication se paie.** Chaque niveau d’imbrication alourdit ce qu’il contient. Inverser un `if` pour réduire
  l’imbrication a retiré 6 points ; extraire la partie la plus profonde dans `CountCrack`, une méthode qui porte un nom,
  en a retiré 10.
- **Refactorer sans changer le comportement.** Les refactorings de l’IDE (extraire une méthode, inverser un `if`)
  changent la structure sans toucher à la carte : les tests sont restés verts à chaque coup.
- **Le même exercice dans toutes les stacks.** Dans la discussion, un des auteurs proposait un défi en plus : battre le
  Golem dans toutes les stacks. Refaire le même exercice permet de voir les subtilités entre langages, et lesquels se
  prêtent le mieux à ce genre d’algorithme. J’imagine que certains expriment ces parties avec moins de boilerplate et
  moins de branches, et il serait intéressant de voir le résultat de personnes qui maîtrisent bien chaque langage. Comme
  les stacks s’inspirent les unes des autres, ça donne aussi des idées en revenant sur la sienne.

### Que ferez-vous autrement lundi ?

Avant un refactoring, estimer son effet sur la complexité, puis vérifier, au lieu de me fier à l’impression que le
code est plus simple.

Attaquer d’abord l’imbrication la plus profonde : c’est là qu’un découpage retire vraiment de la complexité.

Regarder comment d’autres langages expriment le même algorithme, pour enrichir ma façon d’écrire le mien.

## Jour 04 : Mesurer l’impact d’un appel distant sur l’application de surveillance du réseau d’eau

_Mesurer la performance actuelle, puis l’améliorer sans casser le comportement_

### Qu’est-ce qui vous a surpris ?

Super exercice ! Et l’ampleur du gain : à 1 000 stations, le rapport est passé de près de 2,5 secondes à 6
millisecondes.

### Qu’avez-vous appris, avec vos mots ?

- **Mesurer avant de changer.** J’ai relevé la référence à 10, 100 et 1 000 stations avant de toucher au code : la
  durée médiane et les compteurs d’appels au repository. Sans ces chiffres, je n’aurais rien eu à comparer.
- **Un appel distant par station, c’est du N+1.** Le rapport demandait la dernière mesure de chaque station, une par
  une. Il fait maintenant un seul appel groupé pour toutes les stations, puis une jointure avec les stations, qui garde
  une station sans mesure.
- **De O(n) à O(1) appels distants.** Avant, chaque station coûtait un aller-retour d’environ 2,5 ms : dix fois plus de
  stations, dix fois plus de temps. Après, il y a deux appels quel que soit le nombre de stations, et le temps reste
  presque plat (5,04, 5,12 puis 6,02 ms). Le lot transporte toujours n mesures, mais ce traitement en mémoire pèse peu
  face à la latence d’un aller-retour. On peut scaler maintenant !

### Que ferez-vous autrement lundi ?

Mesurer avant d’optimiser, et garder les chiffres d’avant pour montrer le gain.

Chercher les appels distants dans les boucles : un appel par élément ne se voit pas sur 10 éléments, mais coûte cher
sur 1 000.

## Jour 05 : Apprenez à utiliser une nouvelle stack

_Découvrir une stack inconnue avec un tuteur IA, faire évoluer le code un test à la fois, puis dire ce qui plaît
chez elle_

### Qu’est-ce qui vous a surpris ?

Le tuteur. J’ai fait l’exercice en Kotlin, une première pour moi, avec le skill `stack-tutor` du jour dans une session
Claude Code intégrée à IntelliJ. J’ai vraiment apprécié : il m’a aidé à comprendre, à apprendre et à expérimenter, sans
jamais écrire le code à ma place. Même quand je lui demandais un nom de test, il me renvoyait la question avec un
exemple sur un autre sujet.

Prédire avant chaque lancement, puis lire le `expected: <…> but was: <…>`, m’a fait comprendre le piège : le bilan de
départ jugeait chaque ajustement séparément, au lieu du total de l’atelier. Un atelier qui livre en plusieurs fois
(30 + 30) ou qui a le moindre retour, toujours négatif, se retrouvait sous le quota, et les deux tests de départ, avec
un seul ajustement par atelier, ne pouvaient pas le voir.

### Qu’avez-vous appris, avec vos mots ?

- **Tests.** C’est clair, et j’adore nommer un test avec une vraie phrase entre backticks. FluentAssertions me
  manquait, alors j’ai remplacé les `assertEquals` par Kotest : `result shouldContainExactly listOf("Kite Shop")`.
- **Collections.** La notation pipeline est très sympa. J’adore ce style fonctionnel, immutabilité comprise : on
  comprend en une ligne. `groupBy` renvoie directement une `Map`, `sumOf` additionne, et la déstructuration
  `(workshop, total)` remplace les `.key` et `.value`.
- **Ce qui me manque.** Le déclic pour découper proprement, avec des fonctions ou des propriétés d’extension, pour que
  le code soit très clair et lisible. Je n’ai pas encore vu assez d’exemples. En voyant comment un développeur Kotlin
  découperait le bilan, la fonction publique s’est mise à se lire comme la règle d’Alberon : totaliser par atelier,
  garder ceux sous le quota, prendre les ateliers, trier.
- **Kotlin pour modéliser.** En réponse à mon message, on m’a fait remarquer que Kotlin est super pour bien modéliser
  les concepts.

### Que ferez-vous autrement lundi ?

Pour apprendre une nouvelle stack, prendre un tuteur qui explique et qui questionne, plutôt qu’un assistant qui écrit
le code : prédire, lancer, lire la sortie, puis taper moi-même.

Regarder des exemples de code idiomatique pour me faire l’œil au découpage, et donner un nom métier à chaque étape
d’un pipeline.

## Jour 06 : Ateliers en crise

_Un ticket qui a l’air complet cache des règles : les retrouver dans les échanges, choisir les deux qui ne peuvent pas
attendre, et documenter le reste_

### Qu’est-ce qui vous a surpris ?

Le ticket. « Si le stock de l’atelier est bas, réduire les rations » : sans les e-mails, comment savoir quoi faire ? À
partir de quand, de combien, et jusqu’où ? Le code écrit à partir du ticket invente ces réponses, et il contient donc
des règles que personne n’a décidées. Le vrai seuil, la forme de la réduction, l’apprenti, le plancher, la forge,
l’arrondi et les capteurs n’étaient que dans les e-mails.

Et un paradoxe : mes deux règles critiques n’ont de sens que s’il y a une réduction. Sans réduction causée par le
stock, le cas des 1,5 L n’arrive jamais, et la forge n’a rien à craindre. La réduction fait partie du ticket ; mes deux
règles sont les garde-fous posés dessus.

### Qu’avez-vous appris, avec vos mots ?

- **Choisir avec un critère.** J’ai choisi les deux règles de santé que recommande Doc Pepperpot : jamais en dessous de
  1,5 L, même avec un réservoir vide, et pas de réduction pour la forge. La santé prime sur les notions d’optimisation
  de ressources. Les systèmes ne doivent pas être responsables d’une catastrophe sanitaire : il y a une éthique. Et ça
  va dans le sens du père Noël concernant les grèves.
- **Qui décide, et quel message vient en dernier.** Santa conteste l’exemption de la forge, mais Alberon tranche en
  tant que CTO, et le dernier message de Santa l’accepte. Les règles laissées en rouge (apprenti à 2 L, arrondi au
  dixième inférieur, mesures négatives refusées) ne donnent jamais moins d’eau que prévu : elles peuvent attendre lundi.
- **Une question avant de livrer.** Ma première question à Alberon : un apprenti à la forge a droit à 2 L par shift,
  mais il dit que moins de 3 L dans cette chaleur est un problème médical. Quelle règle l’emporte ? Un autre crafter a
  bien vu où je voulais en venir : s’il choisit les 2 L, je pourrai facilement pointer l’incohérence. Ça se rapproche de
  ce qu’on vit dans la vraie vie : il faut savoir amener les questions pour orienter dans la bonne direction.
- **Un test à la fois.** Le test rouge d’abord, puis l’implémentation, puis le test suivant. J’ai implémenté les règles
  moi-même à partir du premier test rouge.
- **Le langage du domaine, sans commentaires.** Plutôt que des commentaires, des noms qui portent le sens, pris dans
  les e-mails : `normalRation`, `NightBonus`, un `Tank` qui sait si son stock `IsLow` et qui réduit une ration
  `ReduceInProportion`, `IsExemptFromTheReduction`, `NeverBelowTheMedicalMinimum`. Pas de type `Ration` pour l’instant :
  il viendra avec l’arrondi.
- **Le `Tank` n’est pas là par hasard.** On m’a suggéré une factory pour `Tank`, qui refuserait un stock négatif ; en
  YAGNI, pas besoin à l’instant t. Je me la suis gardée pour plus tard, mais le `Tank` prépare la suite : on est
  forcément biaisé par l’ensemble de nos connaissances. On m’a aussi fait remarquer qu’Alberon répond déjà à ma
  troisième question dans un de ses e-mails.
- **L’IA pour formuler, pas pour décider.** Je n’ai pas utilisé l’IA pour comprendre et définir les priorités, mais je
  l’ai utilisée pour formuler ou reformuler. Le rapport des specs manquantes, c’est elle qui l’a écrit : elle écrit
  mieux que moi ce que j’ai en tête et ce que j’ai pu lui transmettre dans un brouillon.
- **Ça sentait la theory.** La réduction dépend surtout du stock, avec des frontières : une table de cas la montre d’un
  coup d’œil, avec la règle dans le `because`, comme l’inspection d’Alberon, qui est elle-même une table. Et xUnit
  convertit tout seul un `2.0` en `decimal`, pas besoin de `decimal.Parse`.

### Que ferez-vous autrement lundi ?

Devant un ticket trop court, ne pas deviner en silence : écrire mes hypothèses, les poser en questions au porteur du
besoin, et ne rien livrer tant que les règles qui touchent à la santé ne sont pas confirmées.

Dans les échanges, chercher qui décide et quel message vient en dernier, avant d’implémenter l’avis de quelqu’un qui
n’a pas le dernier mot.

Prioriser par le tort que cause une règle absente, et la santé avant l’optimisation.

## Jour 07 : Faire du pair avec un agent

_Écrire sa skill de pair, la charger dans un agent, et faire du pair sur une fonctionnalité qui tient en trois lignes_

### Qu’est-ce qui vous a surpris ?

L’échec. J’ai fait deux tentatives de skill avec Claude : une première avec un prompt socratique, où il me posait une
question à la fois pour que je définisse les règles, puis une seconde en mode « je te fais confiance ». Dans les deux
cas, ça ne m’allait pas. Les rôles, qui fait quoi, la passation ne se passaient pas bien. Ou l’objectif n’était pas
bien compris, et les étapes n’allaient pas dans la bonne direction, même après discussion.

Et le paradoxe : une fois passé en solo, j’ai fait le refactoring préparatoire seul, puis j’ai donné à l’agent une
intention à la fois (tester la logique en isolation, des builders, la fonctionnalité en commençant par le test). La
fonctionnalité est sortie en six minutes, sans skill.

### Qu’avez-vous appris, avec vos mots ?

- **La cérémonie ne remplace pas la direction.** Mes deux skills réglaient le comment : qui dit « go », qui commite,
  quand on change de rôle. Aucune ne faisait partager où l’on allait. Lors de la deuxième tentative, l’agent a pris sa
  propre direction, un `LoadResult` calculé par une méthode statique, alors que je voulais un `SleighLoad` qui porte
  ses cadeaux et sa règle. Discuter étape par étape ne rattrape pas une destination qui n’est que dans une tête.
- **Des règles décidées à froid ne tiennent pas.** Les réponses données une par une avant la session ont changé dès
  qu’on a joué : la règle des commits a changé trois fois en dix minutes, et le navigateur qui ne posait que des
  questions est devenu du strong-style. Quatre des dix commits de la première session sont des corrections de la
  skill.
- **« Je te fais confiance » ne suffit pas non plus.** La seconde skill, écrite sans moi, optimisait le confort de
  l’agent : il pilote, il commite tout seul, peu d’allers-retours. Plus rapide, mais vers son design à lui.
- **Ce qui a marché, c’était sans skill.** À la fin, ni rôles, ni « go », ni règles de session : j’avais fait le
  refactoring seul, le design était dans ma tête, et je donnais à l’agent une intention à la fois, jusqu’au test rouge
  qui force l’arrivée des rennes. Ce n’était plus du pair, juste une direction claire.

### Que ferez-vous autrement lundi ?

Avant de faire du pair avec un agent, poser d’abord la destination : le design visé, en une phrase ou un croquis, avant
les règles de cérémonie. Écrire une skill courte, la jouer tout de suite, et la corriger après la session plutôt que
pendant.

Pour le débat entre le Père Noël et Alberon : l’IA accélère, mais seulement une fois que la direction est partagée. Le
pair avec un humain sert justement à transmettre cette direction.

## Jour 08 : Pas de test rouge, pas de prime

_Pour chaque plainte, un test qui échoue pour la bonne raison, avant de toucher au code_

### Qu’est-ce qui vous a surpris ?

Tous les tests étaient verts, et pourtant quatre plaintes tenaient. Les tests existants vérifiaient ce que le code fait,
pas ce que les elfes vivent la nuit.

Et ma première idée pour la base qui sature : gonfler les volumes, 1 000 elfes et 1 000 relevés. Le test ne se serait
jamais terminé, avec environ 55 heures de `Sleep`. Un test de charge rend le bug lent, pas visible. Mon autre idée, un
bipeur lent, n’expliquait pas la base qui sature, mais c’était exactement ce qu’il fallait pour le build instable.

### Qu’avez-vous appris, avec vos mots ?

- **Observer la cause plutôt que reproduire la charge.** Pour la base qui sature, un fake qui compte ses lectures
  suffit : 2 elfes de nuit, 2 lectures au lieu d’une. C’est le test dont je suis le plus fier, et c’est le N+1 du jour
  04 vu depuis un test.
- **Créer la condition exprès.** Le build qui échoue une nuit sur trois attend une condition : le temps. Un bipeur qui
  répond après 200 ms la provoque à chaque fois, et le test instable devient rouge à tous les coups.
- **L’assertion de la plainte.** Pip dit qu’il a été bipé six fois : le test vérifie le bipeur, pas la liste renvoyée,
  avec une seule assertion. Deux relevés identiques suffisent pour montrer « six fois ».
- **Le piège : qui d’autre ?** Un rapport de bug raconte un instant. Un second test avec Pip et Wren protège la future
  correction : retirer les doublons ne doit priver personne de son alerte.
- **Des fakes qui se lisent comme des phrases.** `AlreadyContains(...)`, `ShouldHaveBeenCalledOnce()`,
  `WillRespondAfter(...)`, `WillFailFor(...)`.
- **Les questions hors du code.** Ma question sur Pip est devenue un `// TODO`, puis une question pour Alberon : une
  alerte par zone, ou une nouvelle alerte quand le niveau continue de baisser ?
- **Toutes les preuves d’abord.** J’ai choisi de trouver toutes les primes avant de corriger : cinq tests rouges, aucune
  correction. La nuit de Wren, je la garde pour moi jusqu’à la sortie de la solution.
- **Seul, puis avec l’IA.** J’ai commencé seul, puis l’agent m’a guidé par des questions sans donner la réponse, et il
  a écrit deux des tests à ma demande, une fois la piste trouvée. Ça s’est mieux passé qu’hier.

### Que ferez-vous autrement lundi ?

Devant un bug qu’on ne reproduit pas, chercher ce qu’on peut observer (un compteur, un temps, une panne) et provoquer
la condition exprès, plutôt que d’attendre qu’elle revienne.

Devant un rapport de bug, me demander qui d’autre peut être touché de la même manière, et l’écrire en test avant de
corriger.

## Jour 09 : Le harnais de livraison

_Un harnais, c’est le savoir de l’équipe trié : donner à votre agent ce qu’il ne trouve pas dans le code, laisser de
côté ce qu’il trouve déjà_

### Qu’est-ce qui vous a surpris ?

L’essai nu avait déjà le bon code. Sans rien savoir de l’équipe, l’agent a gardé les couriers multiples, le magic truck
en dernier et les codes du registre, et il a même figé toute la nuit dans un golden master. Ce qui lui manquait était
hors du code : il avait senti que « quelqu’un » devait être prévenu, sans savoir qui.

L’autre surprise : l’essai avec harnais a perdu ce golden master. Il n’a testé que les limites que je lui avais écrites
(Kiruna, 999 g). Le golden master étant fait à l’essai nu, je ne l’avais pas re-mentionné. En lui disant quoi regarder,
je l’ai peut-être poussé à ne plus regarder le reste. Et ma ligne « un commit par étape verte » n’a rien changé du tout.

| | Essai 1 (nu) | Essai 2 (harnais) |
|---|---|---|
| Qui prévenir | « quelqu’un », sans savoir qui | Comet, #reindeer-stable, avant le 22 décembre, avec le pourquoi |
| Ticket | — | lu : 999 g au plus, Kiruna |
| `IsNear()` | écart vu, « someone should decide » | ni utilisée ni modifiée, avec la décision citée |
| Vocabulaire | `FitsInADrone` | `IsLightParcel`, le mot du glossaire |
| Couriers multiples, truck en dernier | respectés | toujours respectés : le tri tient |
| Golden master | toute la nuit figée | seulement les limites écrites |
| Commits | test, puis un gros `feat` | pareil |

### Qu’avez-vous appris, avec vos mots ?

- **Trouvé ou deviné.** Mon critère de tri : pas « l’agent a-t-il eu juste ? », mais « a-t-il trouvé ou deviné ? ».
  « Parcel » n’était pas dans le glossaire, et l’agent avait deviné qu’un cadeau numérique n’en est pas un.
- **Ce qu’il trouve seul reste dehors.** L’`AGENTS.md` de l’automne, évidemment, mais aussi « un cadeau peut prendre
  plusieurs couriers » : l’essai nu l’avait respecté tout seul, et le code et ses tests le protègent déjà. Ajouter ce
  qu’il sait déjà ne change rien, et brouille la comparaison.
- **Le fonctionnement de l’agent n’est pas la connaissance métier.** Novice sur les harnais, je me demandais si tout
  devait aller dans le `CLAUDE.md`. Non : les mots vont dans le glossaire, le langage ubiquitaire ; les décisions et
  leur pourquoi dans `docs/decisions.md` ; les critères du ticket dans un fichier ticket, puis dans les tests. Le
  `CLAUDE.md` garde le mode de fonctionnement, en deux lignes, et pointe vers le reste. Un humain qui arrive trouve la
  même chose.
- **Un prompt imposé n’empêche pas d’enrichir le dépôt.** Le prompt nomme DEL-42 : un fichier `docs/tickets/DEL-42.md`
  et une ligne dans le `CLAUDE.md` suffisent pour que l’agent le lise.
- **La ligne qui a le plus changé les choses**, dans le `CLAUDE.md` : « End your report with what a person still has to
  do outside the code: who must hear about the change, where, and by when. » Elle servira au prochain ticket : elle ne
  parle ni de drones ni de `DRN`.
- **Ce que l’agent fait seul une fois n’est pas acquis.** Le golden master de l’essai nu n’est pas revenu.

### Que ferez-vous autrement lundi ?

Laisser l’agent travailler d’abord sans instructions, puis lire son rapport : ce qu’il a deviné et ce qu’il ne pouvait
pas savoir, c’est ça qui va dans le harnais. Et si un bon réflexe qu’il a eu seul compte pour moi, comme le golden
master, l’écrire aussi.

## Jour 10 : Les changements que personne n’a vus

_La couverture dit quelles lignes ont tourné. La mutation, par l’outil et à la main, montre les angles morts de vos
tests._

### Qu’est-ce qui vous a surpris ?

Une suite verte, chaque ligne couverte, et pourtant cinq mutants survivaient. La couverture dit qu’une ligne a tourné,
pas qu’un test regarde ce qu’elle fait.

Et une fois le score de l’outil parfait, il restait encore vingt mutants à tuer à la main. L’outil ne mute que ce
qu’il sait muter.

### Qu’avez-vous appris, avec vos mots ?

- **Tester sur la limite.** 1 200 kg passe, 1 201 non ; 8 rennes suffisent par temps clair, pas 7 ; 9 dans le
  brouillard, pas 8. Un test loin de la limite (10 rennes dans le brouillard) passe quelle que soit la règle.
- **Trianguler.** Un second exemple, avec un autre traîneau et une autre route, tue le mutant qui aurait codé la valeur
  en dur.
- **Des valeurs littérales, pas les constantes de production.** Mes tests écrivent 8 et 9, pas `MinReindeer` et
  `MinReindeer + 1`. Un test qui réutilise la constante suit le code quand la règle change, et le mutant « 7 rennes
  minimum » aurait survécu. Sur Discord, l’argument est revenu : si la constante change, on veut que les tests cassent,
  parce qu’une règle métier a changé. Un compromis proposé : un seul test vérifie la valeur explicitement, les autres
  combinent avec la constante.
- **Un mutant par commit.** Chaque commit dit quel mutant il tue. Un test qui n’en tue aucun est redondant : je l’ai
  retiré.
- **Ce que les outils de mutation ne vérifient pas.** Ils changent des opérateurs, des conditions, des valeurs. Ils ne
  changent pas les échanges avec les collaborateurs, et c’est là qu’étaient la plupart de mes angles morts :
  - **les arguments envoyés**, quand le mock accepte n’importe quoi (`Arg.Any`) ;
  - **ce que les mocks répondent** : une tour de contrôle qui dit toujours oui cache le cas du refus ;
  - **le nombre d’appels** : `Received()` veut dire « au moins une fois », une annonce peut partir deux fois ;
  - **les appels qui ne devraient pas avoir lieu** : déplacer l’appel à la tour de contrôle ou à la météo avant une
    vérification, et un traîneau refusé les dérange quand même ;
  - **les combinaisons d’états** : une tempête avec du brouillard ;
  - **les mutants équivalents** : vérifier la tempête après les rennes, ou écrire `9` au lieu de `MinReindeer + 1`. Le
    comportement ne change pas, aucun test ne peut les voir.
- **Le domaine plutôt que le type.** `Forecast` permet une tempête avec du brouillard, mais le domaine n’expose que
  `Clear()`, `Storm()` et `Fog()`. J’ai choisi de rester sur ces cas, et de laisser ce mutant vivant.

### Que ferez-vous autrement lundi ?

Ne plus croire un rapport de couverture : pour chaque test, me demander ce qu’il verrait si la ligne changeait. Et
après un score de mutation, essayer à la main ce que l’outil ne fait pas : un doublon, un appel déplacé, un mock qui
dit non.

## Jour 11 : La paie des elfes

_Quand un flag résiste au changement, passer en WET, lire le code à plat, puis ré-abstraire_

### Qu’est-ce qui vous a surpris ?

J’ai eu du mal avec celui-ci, je ne pensais pas. C’est ma compréhension du design qui m’a perturbé : il manque un
élément qui choisit quel payrun paie quel elfe, et qui envoie aux heures sup un elfe refusé pour le plafond. La règle
en dépend (« le payrun qui l’aurait normalement payé »), mais personne ne le joue dans le code. Mon golden master fait
d’ailleurs passer chaque elfe par chaque payrun, faute de savoir lequel s’applique.

L’autre surprise : une abstraction propre peut rendre la règle suivante plus chère. Mon premier template de payrun
avait des étapes bien nommées, mais l’étape du taux ne recevait pas la semaine. Le +0,50 de la semaine de Noël aurait
d’abord demandé de changer le template.

### Qu’avez-vous appris, avec vos mots ?

- **Écrire chaque payrun seul d’abord.** Sortir les quatre payruns de la méthode à flags, chacun lisible de haut en
  bas, puis laisser émerger ce qu’ils partagent.
- **Coûter peu, c’est changer peu.** Une connaissance doit être exprimée à un seul endroit. Mais le nombre d’endroits
  ne suffit pas : la méthode à flags de départ était un seul endroit, et un endroit piégé. Un seul endroit par concept,
  pas un seul endroit qui les mélange tous.
- **Composer plutôt qu’hériter.** Je suis descendu d’un niveau : les décisions dans des `PayRules`, et un `Payrun` qui
  les compose. L’héritage ne sert plus qu’au câblage et au template des règles.
- **Un payrun n’est pas une règle.** Seuls les quatre payruns du métier sont des payruns ; ce qu’ils composent, ce sont
  des règles. Les mêmes signatures ne font pas le même concept.
- **Faire émerger l’astreinte dans son coin, puis la composer.** C’est une chaîne de responsabilité sans la machinerie :
  elle prend l’elfe d’astreinte la semaine de Noël, sinon elle passe la main aux règles normales du payrun. Composée
  dans `Payrun`, elle s’applique partout avec un seul call-site changé :

  ```diff
       private protected Payrun(IPayRules rules)
       {
  -        _rules = rules;
  +        _rules = new OnCallOnChristmasEve(rules);
       }
  ```

- **Refactorer d’abord, livrer ensuite.** J’ai retiré l’astreinte déjà livrée pour refactorer d’abord, puis je l’ai
  réintroduite à la fin. C’est ce qui permet de compter les endroits touchés.
- **Lisibilité et évolution indépendante, au prix d’une duplication.** J’ai retiré les règles régulières partagées :
  chaque payrun écrit ses règles en entier et peut évoluer seul. Le prix est connu : le +0,50 toucherait les trois
  payruns réguliers, et l’étape du taux n’a toujours pas la semaine.
- **Quand on ne sait pas, on n’abstrait pas.** Au vu de ma compréhension, je suis sans doute allé trop loin.
  « Duplication is far cheaper than the wrong abstraction » (Sandi Metz, _The Wrong Abstraction_).
- **Ce que la solution m’a montré.** Elle s’arrête là où j’ai continué : les quatre payruns à plat, trois gardes
  nommées (contrat, astreinte, plafond hebdomadaire), et aucune nouvelle abstraction, volontairement. Le bloc
  d’astreinte y est écrit quatre fois, et c’est assumé.
  - **Le coût s’est déplacé.** Chez moi, l’astreinte tient en un call-site, mais le +0,50 demande de changer le
    template. Chez eux, l’astreinte est dupliquée, mais le +0,50 tient en une ligne par payrun régulier, la semaine
    étant déjà là. Mon abstraction a rendu la règle suivante plus chère : c’était le piège.
  - **Une autre lecture du ×2 / ×3.** Chez eux, le payrun standard paie toujours double et celui de nuit toujours
    triple, comme le code d’origine qui décidait la nuit selon le payrun. Moi, je regarde l’elfe partout. La différence
    ne se voit que pour des combinaisons que personne n’exécute, mais mon golden master, qui passe chaque elfe dans
    chaque payrun, fige mon interprétation.
  - **Un golden master plus simple.** Ils n’ont pas deviné le dispatch qui me manquait : ils ont gardé les groupes du
    roster (elfes de jour, de nuit, grosses feuilles de temps), qui en sont l’indice, et ajouté les elfes de nuit en
    haute saison.
  - **Bien utiliser l’IA**, selon leur récap, c’est aussi ne pas la laisser transformer le code à plat en nouvelle
    abstraction dans la foulée. C’est exactement là que ma session s’est écartée.

### Que ferez-vous autrement lundi ?

Avant d’extraire une abstraction, écrire la règle suivante contre elle, sur papier : si elle ne rentre pas, ce n’est
pas la bonne. Et tant que je ne comprends pas ce qui manque au design, garder la duplication.
