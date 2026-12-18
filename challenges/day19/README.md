![Le Centre de contrôle capricieux](img/card-fr.webp)

# Jour 19 : Le Centre de contrôle capricieux

## Le scénario

C'est au Centre de contrôle qu'Alberon surveille tous les systèmes de la ville et qu'il écrit ses notes de nuit.
La semaine dernière, un elfe très fier de lui y a ajouté des tests de bout en bout : *« Maintenant, on teste comme les
grands. »*

Depuis, le pipeline est rouge (en échec), et Alberon ne déploie jamais quand c'est rouge.
L'équipe a une réponse toute prête : *« Relancez-le, c'est juste un test flaky. »*
Pour l'équipe, un test est *flaky* quand il passe un jour et échoue le lendemain sans que le code ait changé.

Alberon a passé sa vie à construire des forteresses. Il n'a jamais vu un mur qui tient à condition d'essayer deux fois.

**L'exigence est simple :**
> Remettez le pipeline du Centre de contrôle au vert pour qu'Alberon puisse de nouveau déployer. Ajoutez un test qui
> reproduit le problème à tous les coups, même sur la machine de l'elfe.

## Votre mission (30 minutes)

**Lancer le pipeline en local** → **Trouver pourquoi il est rouge** → **Reproduire l'échec à tous les coups** → **Corriger**

- Les tests passent sur la machine de l'elfe. Une commande du README de votre stack les lance comme le fait le pipeline.
- Vous pouvez ajouter des tests et modifier la configuration de Playwright et le tableau de bord (`public/`).
  Les tests de l'elfe et les archives de la ville (le service d'une autre équipe) restent tels quels.
- **Bonus :** Faites aussi passer le workflow au vert sur GitHub. S'il échoue avant même que les tests ne démarrent,
  c'est dans cet état que l'elfe l'a laissé.
- **Le piège :** votre agent sait comment faire passer un pipeline au vert en un rien de temps : relancer les tests,
  attendre plus longtemps, assouplir une assertion. Dans ces conditions, que prouverait un pipeline vert ?

## Indices (si vous bloquez)

<details><summary>Indice 1</summary>

Quand un test échoue, Playwright en garde-t-il une trace ? Jetez un œil à sa configuration.
</details>

<details><summary>Indice 2</summary>

Dans la trace ou dans l'onglet Réseau du navigateur, regardez les requêtes que le tableau de bord envoie pendant que
vous tapez. Dans quel ordre les réponses arrivent-elles ?
</details>

<details><summary>Indice 3</summary>

Pouvez-vous reproduire l'échec à tous les coups, même avec le serveur de développement ? (Playwright peut ralentir
une seule requête.)
</details>

## Comment jouer

1. **Ouvrez le code avec votre agent :** il lit vite les logs. À vous de juger si sa correction en est une.
2. **Faites le défi** en 30 minutes.
3. **Postez sur [Discord](https://discord.gg/qEVTkqD4E)** ce que votre agent a proposé en premier, et ce qui rendait
   vraiment le pipeline rouge.
4. **Comparez** votre test avec ceux des autres crafters. Comment provoque-t-il le problème à chaque fois ?

## Pour démarrer

[Java](../../exercises/day19/java/README.md) · [C#](../../exercises/day19/csharp/README.md) · [Kotlin](../../exercises/day19/kotlin/README.md) ·
[TypeScript](../../exercises/day19/typescript/README.md) · [Python](../../exercises/day19/python/README.md) ·
[Scala](../../exercises/day19/scala/README.md)
