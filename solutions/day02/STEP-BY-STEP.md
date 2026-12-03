# Jour 02 : Trois services, un seul train

Les classes ne contiennent que des données : cet exercice ne parle pas de code, il parle de mots. Trois formulaires
décrivent le même train en bois, et chaque nom que vous choisissez doit tenir dans les trois.

## Avant tout

On vous demandait des classes de données et un `GLOSSARY.md` : pour chaque terme, ce qu'il veut dire, ce qu'il n'est
pas, et quels mots des services il remplace. Voici une entrée du glossaire :

| Terme | Ce qu'il veut dire | Ce qu'il n'est pas | Mots des services |
|---|---|---|---|
| **Child** | Une personne qui écrit au Père Noël et reçoit un cadeau. | Un lutin, ou l'expéditeur d'une livraison. | « From » (Bureau des lettres), « Recipient » (Expédition) |

**Un mot, un sens, partout.**

## Étape 1 : lister les mots avant les classes

Lisez les trois formulaires et notez chaque libellé, avant toute classe :

```
Letter Office: Order · Received · Read by · From · Home · Wish · Status
Workshop 3:    Order · Due · Item · Qty · Covers · Made by · Checked by · Status
Dispatch:      Slip · Date · Sleigh · Loaded by · Parcel · Content · Gift · Qty · Recipient · Address · Sender · From · Status
```

*Pourquoi :* les conflits sont déjà sur la page. `Order` deux fois, `From` deux fois, `Status` trois fois : chacun est
une question à trancher avant de devenir une classe.

## Étape 2 : deux « Order »

`88231` identifie la lettre de souhait de Mia. `88231-B` identifie un ordre de fabrication : un lot de trois trains qui
couvre trois lettres de souhait. Deux choses, deux noms.

```java
public record WishLetter(int number, LocalDate receivedOn, Elf reader, Child child, Toy wish, WishLetterStatus status) {
}
```

```java
public record ProductionOrder(String number, LocalDate dueOn, Toy toy, int quantity, List<WishLetter> coveredLetters,
                              Elf maker, Elf checker, ProductionStatus status) {
}
```

La même décision, dans le glossaire de référence :

| Term | It means | It is not | Departments' words |
|---|---|---|---|
| **Wish Letter** | The letter in which one child asks for one toy. It has its own number and a status. | A production order. | "Order" (Letter Office), "Covers" entries (Workshop) |
| **Production Order** | A batch of the same toy to build, covering several wish letters. Its quantity is the number of toys to build. | A wish letter. The same number prefix (88231 / 88231-B) does not make them the same thing. | "Order" (Workshop) |

*Pourquoi :* un mot présent dans deux documents est une question, pas une réponse.

> ⚠️ **Le préfixe de service :** `LetterOrder` / `WorkshopOrder`, ou `letteroffice.Order` / `workshop.Order`. Le
> préfixe dit à qui appartient le mot, pas ce qu'il veut dire. Le conflit est repoussé, pas tranché.

*Vérifiez :* un employé tape `88231`. Votre modèle doit renvoyer la lettre de Mia, jamais le lot `88231-B`.

## Étape 3 : ce qui est partagé

Certaines choses traversent les trois services. Mia est le « From » de la lettre et le « Recipient » du bordereau : un
seul enfant. Wren contrôle à l'Atelier 3 et charge à l'Expédition : un seul lutin, et le rôle est le nom du champ
(`reader`, `maker`, `checker`, `loader`). Le train en bois est un seul type de jouet, quel que soit le nom que lui
donne le formulaire.

```java
public record Child(String name, int age, DeliveryAddress address) {
}
```

```java
public record Elf(String name) {
}
```

```java
public record Toy(String name) {
}
```

```java
public record DeliveryAddress(String street, String city) {
}
```

*Pourquoi :* demandez-vous qui possède quoi, et ce qui est partagé. Un rôle n'est pas un type.

> Variante : des types `Maker` ou `Checker`. À accepter seulement si vous savez dire ce qu'ils apportent de plus qu'un
> nom de champ.

## Étape 4 : ce que possède chaque service

Chaque service possède son enregistrement et son statut : le Bureau des lettres sa `WishLetter`, l'Atelier 3 son
`ProductionOrder`, l'Expédition sa livraison.

Le bordereau décrit la livraison. C'est la livraison que vous modélisez :

```java
public record Delivery(int slipNumber, LocalDate date, int sleigh, Elf loader, Parcel parcel, Child recipient,
                       Dock dispatchedFrom, DeliveryStatus status) {
}
```

« Le cadeau exauce le souhait » : il vous faut cette phrase pour relier un jouet à un enfant, donc ce lien est un
concept à part entière. Le colis dans lequel il voyage en est un autre.

```java
public record Gift(Toy toy, Child forChild) {
}
```

```java
public record Parcel(String reference, double weightKg, List<Gift> gifts) {
}
```

« From: Dock 6 » est un lieu, pas un expéditeur :

```java
public record Dock(int number) {
}
```

Trois statuts, trois propriétaires, trois enums :

```java
public enum WishLetterStatus {
    ACCEPTED
}
```

```java
public enum ProductionStatus {
    DONE
}
```

```java
public enum DeliveryStatus {
    DELIVERED
}
```

L'expéditeur n'est pas modélisé : c'est toujours le Père Noël, ce n'est donc pas une information. Dites-le dans le
glossaire.

*Pourquoi :* nommez la chose, pas sa conséquence ; et si vous avez besoin d'une phrase pour relier deux concepts, ce
lien est sans doute un concept à part entière.

> ⚠️ **Un seul `Status` partagé** qui mélange `ACCEPTED`, `DONE` et `DELIVERED` : trois cycles de vie qui n'ont rien
> en commun.

> Variante : `Gift` fusionné avec `Toy`, si le glossaire le dit. Moins de classes, c'est bien, tant que chaque concept
> écarté a son entrée dans le glossaire.

*Vérifiez :* Alberon demande : quel est le statut du souhait de Mia ? Répondez avec votre modèle : « La lettre est
`ACCEPTED`, l'ordre de fabrication est `DONE` et la livraison est `DELIVERED`. Sur lequel de ces trois éléments porte
votre question ? »

## Étape 5 : des numéros qui se ressemblent

`88231` et `88231-B`, le bordereau `4412` et le colis `PK-0042` : chacun a sa propre identité (`number`,
`slipNumber`, `reference`). Ne déduisez jamais l'un de l'autre.

*Pourquoi :* se ressembler, ce n'est pas être la même chose.

> Variante : un lien documenté (« un lot porte le numéro de la première lettre qu'il couvre »), si vous savez dire ce
> qu'il veut dire.

## Pour aller plus loin

Il vous reste quelques minutes ? Posez-vous la question : le Bureau des lettres doit-il continuer à dire « Order » ?

Chaque service peut garder ses propres mots pour ce qu'il possède, à condition d'avoir une traduction explicite là où
ils se rencontrent. Une référence n'est pas une traduction : `ProductionOrder.coveredLetters` montre seulement quelles
lettres un lot couvre. La traduction répond à une autre question : quand le Bureau des lettres envoie à l'Atelier 3 un
« Order » numéroté `88231`, que doit comprendre l'Atelier 3 ? Que ce numéro identifie une lettre que son lot doit
couvrir, pas le lot lui-même. Écrire cette règle là où les services se rencontrent, c'est le début des bounded
contexts.

*Pourquoi :* les vrais services gardent leur vocabulaire. Savoir qui possède quel mot vous dit où il faut une
traduction.

> ⚠️ Un préfixe de service sans traduction, ce n'est pas ça : c'est le piège de l'étape 2.

## Vous devriez obtenir

Qui possède quoi, et ce qui est partagé, en une image. Chaque flèche est une phrase qui relie deux concepts, et chacune de ces phrases est dans le modèle.

```mermaid
flowchart LR
    subgraph shared [Partagé par les trois services]
        Child([Child])
        Elf([Elf])
        Toy([Toy])
        Address([Delivery Address])
    end
    subgraph letters [Bureau des lettres]
        WishLetter["Wish Letter<br/><i>Accepted</i>"]
    end
    subgraph workshop [Atelier 3]
        ProductionOrder["Production Order<br/><i>Done</i>"]
    end
    subgraph dispatch [Expédition]
        Delivery["Delivery<br/><i>Delivered</i>"]
        Parcel[Parcel]
        Gift[Gift]
        Dock[Dock]
    end
    Child -- écrit --> WishLetter
    WishLetter -- demande --> Toy
    Elf -- lit --> WishLetter
    ProductionOrder -- couvre plusieurs --> WishLetter
    ProductionOrder -- fabrique --> Toy
    Elf -- fabrique, contrôle --> ProductionOrder
    Gift -- est un --> Toy
    Gift -- pour --> Child
    Parcel -- contient --> Gift
    Delivery -- apporte --> Parcel
    Delivery -- à --> Child
    Delivery -- part de --> Dock
    Elf -- charge --> Delivery
    Child -- habite à --> Address
```

Le code, dans chaque stack : [Java](../../solutions/day02/java) · [C#](../../solutions/day02/csharp) · [Kotlin](../../solutions/day02/kotlin) · [TypeScript](../../solutions/day02/typescript) ·
[Python](../../solutions/day02/python) · [Rust](../../solutions/day02/rust) · [Scala](../../solutions/day02/scala).

<details><summary>Comparer avec la solution de référence</summary>

`Child.java`:

```java
package com.christmastown.logistics;

public record Child(String name, int age, DeliveryAddress address) {
}
```

`Delivery.java`:

```java
package com.christmastown.logistics;

import java.time.LocalDate;

public record Delivery(int slipNumber, LocalDate date, int sleigh, Elf loader, Parcel parcel, Child recipient,
                       Dock dispatchedFrom, DeliveryStatus status) {
}
```

`DeliveryAddress.java`:

```java
package com.christmastown.logistics;

public record DeliveryAddress(String street, String city) {
}
```

`DeliveryStatus.java`:

```java
package com.christmastown.logistics;

public enum DeliveryStatus {
    DELIVERED
}
```

`Dock.java`:

```java
package com.christmastown.logistics;

public record Dock(int number) {
}
```

`Elf.java`:

```java
package com.christmastown.logistics;

public record Elf(String name) {
}
```

`Gift.java`:

```java
package com.christmastown.logistics;

public record Gift(Toy toy, Child forChild) {
}
```

`Parcel.java`:

```java
package com.christmastown.logistics;

import java.util.List;

public record Parcel(String reference, double weightKg, List<Gift> gifts) {
}
```

`ProductionOrder.java`:

```java
package com.christmastown.logistics;

import java.time.LocalDate;
import java.util.List;

public record ProductionOrder(String number, LocalDate dueOn, Toy toy, int quantity, List<WishLetter> coveredLetters,
                              Elf maker, Elf checker, ProductionStatus status) {
}
```

`ProductionStatus.java`:

```java
package com.christmastown.logistics;

public enum ProductionStatus {
    DONE
}
```

`Toy.java`:

```java
package com.christmastown.logistics;

public record Toy(String name) {
}
```

`WishLetter.java`:

```java
package com.christmastown.logistics;

import java.time.LocalDate;

public record WishLetter(int number, LocalDate receivedOn, Elf reader, Child child, Toy wish, WishLetterStatus status) {
}
```

`WishLetterStatus.java`:

```java
package com.christmastown.logistics;

public enum WishLetterStatus {
    ACCEPTED
}
```

`GLOSSARY.md`:

```markdown
# Glossary: Xmas Town logistics

One word per concept. When a department uses another word, it is listed in the last column.

| Term | It means | It is not | Departments' words |
|---|---|---|---|
| **Child** | A person who writes to Santa and receives a gift. | An elf, or the sender of a delivery. | "From" (Letter Office), "Recipient" (Dispatch) |
| **Elf** | A person working in Christmas Town. The job they do (reader, maker, checker, loader) is a role on the object they work on, not a type. | A kind of job. | "Read by", "Made by", "Checked by", "Loaded by" |
| **Toy** | A kind of plaything ("wooden train"). | A physical item for one child. | "Wish" (Letter Office), "Item" (Workshop) |
| **Wish Letter** | The letter in which one child asks for one toy. It has its own number and a status. | A production order. | "Order" (Letter Office), "Covers" entries (Workshop) |
| **Production Order** | A batch of the same toy to build, covering several wish letters. Its quantity is the number of toys to build. | A wish letter. The same number prefix (88231 / 88231-B) does not make them the same thing. | "Order" (Workshop) |
| **Gift** | A toy assigned to one child, ready to be shipped. | The kind of toy, or the box it is shipped in. | "Gift" (Dispatch) |
| **Parcel** | The physical box that holds one or more gifts and is loaded on a sleigh. | A gift. | "Parcel" (Dispatch) |
| **Delivery** | The event of bringing one parcel to one child by sleigh on a date. The slip is only its paper. | A parcel. | "Slip" (Dispatch) |
| **Delivery Address** | Where a child lives and where the parcel goes. | The place a parcel leaves from. | "Home" (Letter Office), "Address" (Dispatch) |
| **Dock** | A place in Christmas Town from which parcels are dispatched. | A delivery address. | "From" (Dispatch) |
| **Wish Letter Status**, **Production Status**, **Delivery Status** | Three separate lifecycles. Each one belongs to its own object and has its own values. | One shared "Status". | "Status" (all three) |

Not modeled on purpose: **Sender**. It is always Santa, so it is not information.
```

</details>

## Partagez votre expérience

- Quelles sont les deux choses que vous avez failli nommer pareil, et qu'est-ce qui vous a arrêté ?
- De quelle phrase avez-vous eu besoin pour relier deux concepts ? Est-elle devenue un nom ?
- Sur quel mot n'étiez-vous pas d'accord avec votre agent, ou avec un autre crafter ?

## Récap

Si vous avez utilisé un agent, vous pouvez considérer qu'il a été bien utilisé si :
- vous savez expliquer chaque entrée du glossaire vous-même, sans la relire ;
- vous avez donné le sens, et l'agent seulement la formulation ;
- vous lui avez demandé quels mots gardaient deux sens, et vous avez vérifié sa réponse.

**À retenir**
- Un mot présent dans deux documents est une question, pas une réponse.
- Nommez la chose, pas sa conséquence : le bordereau décrit la livraison. C'est la livraison que vous modélisez.
- Demandez-vous qui possède quoi, et ce qui est partagé.
- Si vous avez besoin d'une phrase pour relier deux concepts, écrivez-la : ce lien est sans doute un concept à part
  entière.
