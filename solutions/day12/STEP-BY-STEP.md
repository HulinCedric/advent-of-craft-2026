# Jour 12 : Le bureau de crédit de l'atelier du Père Noël

Le bureau doit gérer la période d'essai des lutins réembauchés et expliquer le plafond aux lutins classés à risque
moyen. On va ajouter ces deux règles en C#, un test rouge à la fois. Si c'est votre agent qui tient le clavier, vous
trouverez plus bas une version courte pour travailler avec lui.

## Avant tout : que répond le bureau aujourd'hui ?

Avant d'écrire un test, prenez une demande et regardez ce que le bureau en ferait aujourd'hui. Où sa réponse
diffère-t-elle de celle que vous attendez ?

| Demande | Aujourd'hui | Réponse attendue |
|---|---|---|
| Lutin réembauché : 0 an d'ancienneté, 8 livraisons dont 1 en retard, demande 400 | 400 accordés | Refus : aucun budget, avec un message sur la période d'essai |
| 3 ans d'ancienneté, 6 livraisons dont 2 en retard, demande 350 | 200 accordés, pas un mot | 200 accordés, avec le niveau de risque et le plafond |
| Même lutin, demande 150 | 150 accordés, pas un mot | 150 accordés, avec le niveau de risque et le plafond |

**Une nouvelle exigence change la réponse.** Si le test passe déjà, il ne vous indique rien à changer.

L'énoncé vous laisse le choix des mots. Mettez-vous d'accord sur les messages avant de les inscrire dans un test.
Dans les exemples ci-dessous, ce sont « On probation: less than one year of service » et « Accepted but at medium
risk, budget capped at 200 ».

## 1. Le lutin réembauché

Commencez par ce que le bureau sait déjà renvoyer : la décision et le montant accordé.

```csharp
    [Fact]
    public void Should_reject_rehired_elf_on_probation_whatever_their_old_record()
    {
        var request = new CraftAllocationRequest(
            ElfName: "Sprocket",
            Project: "Clockwork Nutcracker",
            RequestedBudget: 400m,
            YearsOfService: 0,
            DeliveredProjectsLastYear: 8,
            LateDeliveriesLastYear: 1
        );

        var decision = _bureau.Evaluate(request);

        Assert.Equal(AllocationResult.Rejected, decision.Result);
        Assert.Equal(0m, decision.ApprovedBudget);
    }
```

Le test attend `Rejected` et reçoit `Approved` : les anciennes livraisons l'emportent encore. Pour le faire passer,
vérifiez la période d'essai dès l'entrée dans `Evaluate` :

```csharp
        if (request.YearsOfService < 1)
            return new AllocationDecision(AllocationResult.Rejected, 0m);
```

*Pourquoi :* cet exemple montre précisément quelle décision doit changer.

## 2. Nommer les trois étapes

Les tests passent. Vous pouvez maintenant nommer les trois opérations enfouies dans `Evaluate` : calculer le
score, évaluer le risque et prendre la décision.

```csharp
    public AllocationDecision Evaluate(CraftAllocationRequest request)
    {
        if (request.YearsOfService < 1)
            return new AllocationDecision(AllocationResult.Rejected, 0m);

        var performanceScore = CalculatePerformanceScore(request);

        var riskLevel = ComputeRiskLevel(request, performanceScore);

        return MakeDecision(request, riskLevel);
    }
```

```csharp
    private static string ComputeRiskLevel(CraftAllocationRequest request, double performanceScore)
    {
        return performanceScore switch
        {
            >= 0.8 when request.RequestedBudget <= MaxBudgetForLowRisk => "LOW",
            >= 0.5 => "MEDIUM",
            _ => "HIGH"
        };
    }
```

Relancez les tests : ils doivent toujours passer. On peut maintenant lire `Evaluate` de haut en bas sans suivre
les branches imbriquées.

## 3. Expliquer le refus au lutin réembauché

```csharp
    [Fact]
    public void Should_tell_rehired_elf_they_are_on_probation()
    {
        var request = new CraftAllocationRequest(
            ElfName: "Sprocket",
            Project: "Clockwork Nutcracker",
            RequestedBudget: 400m,
            YearsOfService: 0,
            DeliveredProjectsLastYear: 8,
            LateDeliveriesLastYear: 1
        );

        var decision = _bureau.Evaluate(request);

        Assert.Equal(
            new AllocationDecision(AllocationResult.Rejected, 0m, "On probation: less than one year of service"),
            decision);
    }
```

Le test ne compile pas : le constructeur ne prend que deux arguments. **Une erreur de compilation n'est pas un
test rouge.** Ajoutez un paramètre `Reason` avec une valeur vide par défaut pour que les appels existants
fonctionnent toujours :

```csharp
public record AllocationDecision(
    AllocationResult Result,
    decimal ApprovedBudget,
    string Reason = ""
);
```

Relancez le test. Cette fois, l'assertion échoue parce que `Reason` est vide. Renseignez le message dans le cas
de la période d'essai :

```csharp
            return new AllocationDecision(AllocationResult.Rejected, 0m, "On probation: less than one year of service");
```

*Pourquoi :* ce test demande un message pour la période d'essai. Laissez les décisions à risque faible ou élevé
telles quelles.

> ⚠️ « Réessayez dans un an » ou « Contactez les RH » peuvent sembler raisonnables. Dès que vous mettez une de
> ces phrases dans un test, le bureau doit tenir cette promesse. Validez le texte d'abord.

## 4. Nommer le refus

Période d'essai ou risque élevé, la décision est la même : un refus et un budget de zéro. Écrivez-la à un seul
endroit :

```csharp
    public static AllocationDecision Rejected(string reason = "")
        => new(AllocationResult.Rejected, 0m, reason);
```

```csharp
        if (request.YearsOfService < 1)
            return AllocationDecision.Rejected("On probation: less than one year of service");
```

*Pourquoi :* le refus a le même sens dans les deux cas. Seul le message diffère.

## 5. Expliquer pourquoi le budget est plafonné

```csharp
    [Fact]
    public void Should_tell_medium_risk_elf_their_budget_was_capped()
    {
        var request = new CraftAllocationRequest(
            ElfName: "Tinker",
            Project: "Robotic Reindeer",
            RequestedBudget: 350m,
            YearsOfService: 3,
            DeliveredProjectsLastYear: 6,
            LateDeliveriesLastYear: 2
        );

        var decision = _bureau.Evaluate(request);

        Assert.Equal(
            new AllocationDecision(AllocationResult.Partial, 200m, "Accepted but at medium risk, budget capped at 200"),
            decision);
    }
```

Le montant est déjà correct. Le test échoue parce que l'explication manque. Passez le plafond une seule fois pour
l'utiliser dans le budget et dans le message :

```csharp
    public static AllocationDecision Partial(decimal cap)
        => new(AllocationResult.Partial, cap, $"Accepted but at medium risk, budget capped at {cap}");
```

```csharp
                : AllocationDecision.Partial(MaxBudgetForMediumRisk),
```

Une fois les tests au vert, placez les deux types dans leurs fichiers respectifs : `AllocationDecision.cs` et
`CraftAllocationRequest.cs`.

*Pourquoi :* si le plafond change, le message suit.

## 6. Expliquer le plafond même si tout le budget est accordé

Cette fois, Tinker demande 150. Le bureau lui accorde la totalité du budget, mais il doit quand même lui indiquer
son niveau de risque et son plafond.

```csharp
    [Fact]
    public void Should_tell_medium_risk_elf_their_cap_even_when_request_fits_under_it()
    {
        var request = new CraftAllocationRequest(
            ElfName: "Tinker",
            Project: "Robotic Reindeer",
            RequestedBudget: 150m,
            YearsOfService: 3,
            DeliveredProjectsLastYear: 6,
            LateDeliveriesLastYear: 2
        );

        var decision = _bureau.Evaluate(request);

        Assert.Equal(
            new AllocationDecision(AllocationResult.Approved, 150m, "Accepted but at medium risk, budget capped at 200"),
            decision);
    }
```

Le test échoue parce que le message manque. Ajoutez le cas où le budget est accepté en entier et réutilisez le
même message dans les deux cas :

```csharp
    public static AllocationDecision Partial(decimal cap)
        => new(AllocationResult.Partial, cap, MediumRiskReason(cap));

    public static AllocationDecision ApprovedAtMediumRisk(decimal budget, decimal cap)
        => new(AllocationResult.Approved, budget, MediumRiskReason(cap));

    private static string MediumRiskReason(decimal cap)
        => $"Accepted but at medium risk, budget capped at {cap}";
```

```csharp
            "MEDIUM" => request.RequestedBudget <= MaxBudgetForMediumRisk
                ? AllocationDecision.ApprovedAtMediumRisk(request.RequestedBudget, MaxBudgetForMediumRisk)
                : AllocationDecision.Partial(MaxBudgetForMediumRisk),
```

*Pourquoi :* lancez ce test avant d'ajouter la deuxième branche. Ce qui marche pour un budget plafonné ne vous
dit rien sur un budget accordé en entier.

## 7. Que se passe-t-il au bout d'un an pile ?

Reprenez l'idée du jour 10 : avant d'ajouter le test suivant, remplacez `YearsOfService < 1` par `< 2`. Les tests
passent encore, alors que le bureau met désormais en période d'essai un lutin qui a exactement un an d'ancienneté.

```csharp
    [Fact]
    public void Should_not_put_elf_on_probation_after_one_year_of_service()
    {
        var request = new CraftAllocationRequest(
            ElfName: "Sprocket",
            Project: "Clockwork Nutcracker",
            RequestedBudget: 400m,
            YearsOfService: 1,
            DeliveredProjectsLastYear: 8,
            LateDeliveriesLastYear: 1
        );

        var decision = _bureau.Evaluate(request);

        Assert.Equal(new AllocationDecision(AllocationResult.Approved, 400m), decision);
    }
```

Lancez le nouveau test avec `< 2`. Il doit échouer. Rétablissez `< 1` et relancez toute la suite.

*Pourquoi :* la règle fonctionne déjà. En la cassant exprès, vous vérifiez que le test saura repérer une régression.

## TDD agentique : la version courte

Gardez les mêmes exemples, dans le même ordre. L'agent écrit le code et lance les tests. Vous décidez ce que le
prochain test doit montrer et à quel moment passer à la correction. Essayez ceci :

```text
On fait du TDD, un test à la fois. Avant d'écrire le test, propose-moi un exemple et dis-moi pourquoi
tu t'attends à ce qu'il échoue. Attends mon accord. Puis écris le test, lance-le et montre-moi ce qui
échoue. Attends que je t'explique pourquoi avant de corriger le code. Change juste ce qu'il faut pour
faire passer ce test.
```

- **Validez l'exemple** avec les mots du bureau avant que l'agent écrive le test.
- **Reformulez la cause de l'échec** avant que l'agent écrive le correctif. Est-ce bien l'échec que vous attendiez ?
- **Relisez les modifications.** Lesquelles font passer le test ? Lesquelles servent à rendre le code plus clair ?
  Mettez le reste de côté.

Comme au jour 7, mettez-vous d'accord sur la prochaine étape avant que l'agent s'y mette. S'il revient avec les
deux règles et des tests verts, demandez à voir un test échouer avant sa correction. Si vous répétez toujours la
même consigne, l'annexe vous donne un endroit où l'écrire.

## Pour aller plus loin

Dix minutes de plus ? Changez de mode pour essayer une autre règle : un lutin réembauché qui a un mentor reçoit
un budget forfaitaire de 100 pour son premier projet. Où placeriez-vous cette exception : dans le contrôle de la
période d'essai ou à côté ?

## Le code final

`src/SantasWorkshopCreditBureau/AllocationDecision.cs` :

```csharp
namespace SantasWorkshopCreditBureau;

public record AllocationDecision(
    AllocationResult Result,
    decimal ApprovedBudget,
    string Reason = ""
)
{
    public static AllocationDecision Rejected(string reason = "")
        => new(AllocationResult.Rejected, 0m, reason);

    public static AllocationDecision Partial(decimal cap)
        => new(AllocationResult.Partial, cap, MediumRiskReason(cap));

    public static AllocationDecision ApprovedAtMediumRisk(decimal budget, decimal cap)
        => new(AllocationResult.Approved, budget, MediumRiskReason(cap));

    private static string MediumRiskReason(decimal cap)
        => $"Accepted but at medium risk, budget capped at {cap}";
}
```

`src/SantasWorkshopCreditBureau/CreditBureau.cs` :

```csharp
namespace SantasWorkshopCreditBureau;

public enum AllocationResult { Approved, Partial, Rejected }

public class CreditBureau
{
    private const decimal MaxBudgetForLowRisk = 500m;
    private const decimal MaxBudgetForMediumRisk = 200m;
    private const int MinDeliveriesForGoodScore = 5;
    private const double MaxLateRatioForGoodScore = 0.2;

    public AllocationDecision Evaluate(CraftAllocationRequest request)
    {
        if (request.YearsOfService < 1)
            return AllocationDecision.Rejected("On probation: less than one year of service");

        var performanceScore = CalculatePerformanceScore(request);

        var riskLevel = ComputeRiskLevel(request, performanceScore);

        return MakeDecision(request, riskLevel);
    }

    private static AllocationDecision MakeDecision(CraftAllocationRequest request, string riskLevel)
    {
        return riskLevel switch
        {
            "LOW" => new AllocationDecision(AllocationResult.Approved, request.RequestedBudget),
            "MEDIUM" => request.RequestedBudget <= MaxBudgetForMediumRisk
                ? AllocationDecision.ApprovedAtMediumRisk(request.RequestedBudget, MaxBudgetForMediumRisk)
                : AllocationDecision.Partial(MaxBudgetForMediumRisk),
            _ => AllocationDecision.Rejected()
        };
    }

    private static string ComputeRiskLevel(CraftAllocationRequest request, double performanceScore)
    {
        return performanceScore switch
        {
            >= 0.8 when request.RequestedBudget <= MaxBudgetForLowRisk => "LOW",
            >= 0.5 => "MEDIUM",
            _ => "HIGH"
        };
    }

    private static double CalculatePerformanceScore(CraftAllocationRequest request)
    {
        double performanceScore;
        if (request.DeliveredProjectsLastYear == 0)
            performanceScore = 0.0;
        else
        {
            var lateRatio = (double)request.LateDeliveriesLastYear / request.DeliveredProjectsLastYear;
            var deliveryScore = request.DeliveredProjectsLastYear >= MinDeliveriesForGoodScore ? 1.0 : 0.5;
            var punctualityScore = lateRatio <= MaxLateRatioForGoodScore ? 1.0 : 0.0;
            var seniorityBonus = request.YearsOfService >= 10 ? 0.2 : 0.0;

            performanceScore = (deliveryScore + punctualityScore) / 2.0 + seniorityBonus;
        }

        return performanceScore;
    }
}
```

Le type qui représente la demande a aussi son fichier, `CraftAllocationRequest.cs`. `CreditBureauTests.cs`
contient les cinq tests de départ et les cinq nouveaux. Retrouvez la solution complète dans votre langage :

- [C#](csharp)
- [Java](java)
- [Kotlin](kotlin)
- [TypeScript](typescript)
- [Python](python)
- [Rust](rust)
- [Scala](scala)

## Partagez votre expérience

- Un test a-t-il réussi plus tôt que prévu ? Qu'en avez-vous fait ?
- Qu'est-ce qui vous est passé par la tête quand le test du message de période d'essai n'a pas compilé ?
- Si vous avez travaillé avec un agent, quand l'avez-vous laissé avancer ? Quand lui avez-vous demandé de s'arrêter ?

## Récapitulatif

**Si vous avez travaillé avec un agent, repensez à votre dernier cycle :** quel exemple aviez-vous validé ?
Pourquoi le test a-t-il échoué ? Quel changement l'a fait passer ?

### À retenir

1. **Le test d'un nouveau comportement doit d'abord échouer.** Faites-le compiler, puis vérifiez que l'assertion
   échoue pour la raison attendue.
2. **Le test rouge fixe le périmètre du changement.** Faites-le passer. Gardez la règle suivante pour son propre
   test, et profitez du vert pour refactoriser.
3. **En TDD agentique, l'agent tient le clavier et vous gardez la main.** Validez l'exemple, vérifiez l'échec
   et relisez le correctif avant de passer à la suite.

## Annexe : des consignes à réutiliser

Si vous répétez la même consigne à chaque test, mettez-la dans `AGENTS.md`. Gardez les conventions de code dans
un fichier à part, avec des exemples tirés du projet. Les deux fichiers ci-dessous sont en anglais.

`AGENTS.md` :

```markdown
# AGENTS.md

Read [coding conventions](docs/coding-conventions.md) before changing code.

## Agentic TDD

You write and run everything. I decide the boundary and agree each example.

1. Propose the next example: inputs, expected answer, the sentence of the README it comes from,
   and why the code fails it today. Wait for my OK.
2. Write one test for it and run it. Report the failure: the assertion, expected and actual,
   and the reason in one sentence. Wait until I echo the reason back before you write any code.
   If it fails for another reason than the one we agreed, fix the test or ask me.
3. Make it pass with the smallest change. Nothing the test doesn't ask for.
4. Refactor if the cycle left a mess, with every test green, and no new behaviour.
   Follow the coding conventions. When I refactor by hand or ask for a refactoring, add the rule
   behind it to the coding conventions, with the example from this code.
5. Stop and report: the red, the files changed, what you were tempted to add.

- Never edit a test to make it pass.
- The code is not a requirement: roadmaps, TODOs and comments are not part of the brief.
- Never guess a business rule: ask.
```

`docs/coding-conventions.md` :

```markdown
# Coding conventions

## The shape of a decision

- `Evaluate` reads as the steps of the decision, in order: guards, then score, then risk level, then decision. Each
  step is one call to a named method (`CalculatePerformanceScore`, `ComputeRiskLevel`, `MakeDecision`).
- A rule that ends the evaluation whatever the record (probation) is a guard clause at the top of `Evaluate`, with an
  early `return`.
- A step that needs no state is a `private static` method that takes what it needs and returns its result.

## Explicit concepts

- Name a concept by triangulation: once two places build the same shape, give it a name. One place is not enough.
  Probation and high risk both build a rejection that grants 0, so the rejection became a concept.
- A concept of a record is a static factory named after it: `AllocationDecision.Rejected(reason)`. Its parameters
  are only what varies between the places, optional when some places don't have it.
- When two fields of a decision say the same value, a factory takes it once and builds both:
  `AllocationDecision.Partial(cap)` sets the budget to the cap and puts the cap in the message. No number is written
  twice, so a new cap can't leave a stale message.

## Files

- One record per file, named after it: `AllocationDecision.cs`, `CraftAllocationRequest.cs`. Once a record grows
  members (its factories), it leaves the bureau's file.

## Readable code

- Prefer a `switch` expression with relational patterns (`>= 0.8 when ...`, `>= 0.5`, `_`) over nested `if`/`else`.
- No comments in the code. Reasons go in the test names.
```

La prochaine fois que vous refactorisez à la main, demandez-vous ce que vous voudriez que l'agent fasse de la même
façon. Ajoutez cette règle aux conventions, avec un exemple.
