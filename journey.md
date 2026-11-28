---
advent-of-craft: 2026
stack: csharp
done: [0]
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
