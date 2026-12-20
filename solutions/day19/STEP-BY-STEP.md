# Jour 19 : Le Centre de contrôle capricieux

L'équipe dit que le test est flaky. Avant de la croire, demandez-vous ce que ce test essaie de vous dire.
Les exemples sont en TypeScript. Le tableau de bord est le même code JavaScript sur toutes les stacks.

## 1. Lancer le pipeline en local

```text
npm test          2 passed
npm run ci        1 failed, 1 passed
```

```text
Expected: "Pumps restarted at the valve"
Received: "P"
```

Relancez : encore `"P"`. Alberon a tapé 28 caractères, et le Centre de contrôle n'a gardé que le premier. Ça n'a rien
d'un hasard.

> ⚠️ Essayez `npm run ci -- --retries=2`. Le pipeline passe au vert :
>
> ```text
> 1 flaky
> 1 passed
> ```
>
> Le premier essai a réveillé le serveur, alors le deuxième est passé. Rien n'est corrigé, et Alberon perd toujours ses
> notes à chaque redémarrage du Centre de contrôle.

*Pourquoi :* **le vert doit vouloir dire quelque chose.** Ici, il veut dire « ça marche au deuxième essai ».

## 2. Regarder ce que le tableau de bord envoie

Demandez à Playwright de garder une trace quand un test échoue, dans `playwright.config.ts` :

```ts
    trace: "retain-on-failure",
```

Relancez `npm run ci`, ouvrez la trace et regardez les appels réseau. Le tableau de bord enregistre à chaque frappe.
Voici les cinq premiers appels :

| Enregistrement | Envoyé à | Terminé à |
|---|---:|---:|
| `P` | 52 ms | **924 ms** |
| `Pu` | 53 ms | 114 ms |
| `Pum` | 54 ms | 114 ms |
| `Pump` | 55 ms | 115 ms |
| `Pumps` | 56 ms | 115 ms |

Sur un serveur qui vient de démarrer, le premier enregistrement est lent. Il part en premier, arrive en dernier et écrase
tout le reste. L'elfe, lui, utilise le serveur de développement, où aucun enregistrement n'est lent.

*Pourquoi :* **le test avait raison.** Il a fait ce que fait Alberon, et il a trouvé un bug qui lui aurait coûté ses notes.

> ⚠️ Taper plus lentement, ou remplacer les frappes par `fill()`, fait aussi passer le pipeline au vert. Le test devient
> plus indulgent, le bug reste.

## 3. Reproduire l'échec à tous les coups

Il suffit que le premier enregistrement soit lent. N'attendez pas que le serveur le soit : ralentissez cet
enregistrement vous-même.

```ts
test("a slow save never overwrites a later one", async ({ page }) => {
  let firstSave = true;
  await page.route("**/api/systems/*/notes", async (route) => {
    if (firstSave) {
      firstSave = false;
      await new Promise((resolve) => setTimeout(resolve, 1000));
    }
    await route.continue();
  });
  await page.goto("/");
  const notes = page.getByRole("textbox", { name: "Night notes: Sleigh dispatch" });
  await notes.clear();

  await notes.pressSequentially("Runners waxed");
  await expect(page.getByRole("status")).toHaveText("All changes saved");
  await page.reload();

  await expect(notes).toHaveValue("Runners waxed");
});
```

Lancez-le **avant** de corriger quoi que ce soit, avec `npm test`, sur le serveur de développement :

```text
Expected: "Runners waxed"
Received: "R"
```

Le même bug, sur n'importe quelle machine, à tous les coups.

*Pourquoi :* **si vous pouvez le faire échouer quand vous voulez, vous tenez la cause.** Vous saurez aussi quand le bug
aura disparu.

> ⚠️ En Java, Kotlin, Scala et Python, une pause dans le gestionnaire de route ralentit tous les enregistrements. Ils
> restent dans l'ordre, et le test passe sur le tableau de bord cassé. Retenez le premier, et relâchez-le une fois les
> autres passés :
>
> ```java
>         List<Route> held = new ArrayList<>();
>         page.route("**/api/systems/*/notes", route -> {
>             if (held.isEmpty()) {
>                 held.add(route);
>             } else {
>                 route.resume();
>             }
>         });
>
>         notes.pressSequentially("Runners waxed");
>         page.waitForTimeout(1000);
>         held.getFirst().resume();
> ```

## 4. Enregistrer dans l'ordre

Avant, chaque frappe envoyait son enregistrement sans attendre les autres :

```js
async function saveNotes(systemId, text) {
  pendingSaves++;
  showSaveState();
  try {
    await fetch(`/api/systems/${systemId}/notes`, {
      method: "PUT",
      headers: { "content-type": "application/json" },
      body: JSON.stringify({ text }),
    });
  } finally {
    pendingSaves--;
    showSaveState();
  }
}
```

Après, chaque enregistrement attend le précédent :

```js
let savesInOrder = Promise.resolve();
```

```js
function putNotes(systemId, text) {
  return fetch(`/api/systems/${systemId}/notes`, {
    method: "PUT",
    headers: { "content-type": "application/json" },
    body: JSON.stringify({ text }),
  });
}

function saveNotes(systemId, text) {
  pendingSaves++;
  showSaveState();
  savesInOrder = savesInOrder
    .then(() => putNotes(systemId, text))
    .catch((error) => console.error("Night notes not saved", error))
    .finally(() => {
      pendingSaves--;
      showSaveState();
    });
}
```

La dernière chose qu'Alberon tape est maintenant la dernière enregistrée. `npm test` et `npm run ci` sont verts tous
les deux, sans relance, et les tests de l'elfe n'ont pas changé.

*Pourquoi :* n'importe quel réseau lent peut faire la même chose que ce serveur à froid. Corrigez le tableau de bord, et la
vitesse du serveur n'a plus d'importance.

> Variante : ne gardez qu'un enregistrement en cours, puis envoyez seulement le dernier texte. Même garantie, moins de
> requêtes.

> ⚠️ Attendre qu'Alberon fasse une pause avant d'enregistrer (un *debounce*) rend le bug plus rare. Un enregistrement lent
> peut toujours arriver après un plus récent.

## Pour aller plus loin

Encore cinq minutes ? Poussez le projet sur GitHub. Cette fois, le job s'arrête avant même de lancer un test :

```text
Executable doesn't exist
```

L'elfe avait un navigateur sur sa machine. Celle de GitHub démarre sans. Installez-le, et gardez le rapport en cas
d'échec :

```yaml
      - run: npm ci
      - run: npx playwright install --with-deps chromium
      - run: npx playwright test
      - uses: actions/upload-artifact@v4
        if: failure()
        with:
          name: playwright-report
          path: |
            playwright-report/
            test-results/
          retention-days: 7
```

*Pourquoi :* la prochaine fois que le pipeline sera rouge, les preuves seront déjà là. Personne n'aura besoin de le
relancer pour comprendre.

## Le code final

Vous devriez arriver à ce fichier `app.js`, avec en plus le test de l'étape 3 :

```js
const saveState = document.getElementById("save-state");
let pendingSaves = 0;
let savesInOrder = Promise.resolve();

const statusLabels = { down: "Down", "in-progress": "In progress", restored: "Restored" };

function showSaveState() {
  saveState.textContent = pendingSaves > 0 ? "Saving…" : "All changes saved";
}

function putNotes(systemId, text) {
  return fetch(`/api/systems/${systemId}/notes`, {
    method: "PUT",
    headers: { "content-type": "application/json" },
    body: JSON.stringify({ text }),
  });
}

function saveNotes(systemId, text) {
  pendingSaves++;
  showSaveState();
  savesInOrder = savesInOrder
    .then(() => putNotes(systemId, text))
    .catch((error) => console.error("Night notes not saved", error))
    .finally(() => {
      pendingSaves--;
      showSaveState();
    });
}

function renderSystem(system) {
  const item = document.createElement("li");
  item.className = "system";

  const title = document.createElement("h2");
  title.textContent = system.name;

  const status = document.createElement("span");
  status.className = `status ${system.status}`;
  status.textContent = statusLabels[system.status];

  const notes = document.createElement("textarea");
  notes.setAttribute("aria-label", `Night notes: ${system.name}`);
  notes.placeholder = "Night notes";
  notes.value = system.notes;
  notes.addEventListener("input", () => saveNotes(system.id, notes.value));

  item.append(title, status, notes);
  return item;
}

async function load() {
  const response = await fetch("/api/systems");
  const systems = await response.json();
  document.getElementById("systems").replaceChildren(...systems.map(renderSystem));
}

load();
```

[Java](../../solutions/day19/java/) · [C#](../../solutions/day19/csharp/) · [Kotlin](../../solutions/day19/kotlin/) · [TypeScript](../../solutions/day19/typescript/) ·
[Python](../../solutions/day19/python/) · [Scala](../../solutions/day19/scala/)

## Partagez votre expérience

- À quel moment avez-vous cessé de croire que le test était flaky ?
- Qu'est-ce que votre agent a voulu faire en premier ? L'avez-vous laissé faire ?
- Y a-t-il, au travail, un test que tout le monde se contente de relancer ?

## Si vous avez utilisé un agent

Vous pouvez considérer qu'il a été bien utilisé si :

- vous avez vu votre nouveau test échouer avant la correction, et vous savez dire pourquoi ;
- vous avez refusé au moins un moyen rapide de passer au vert, et vous savez ce qu'il aurait caché ;
- les tests de l'elfe et les archives de la ville n'ont pas changé.

## À retenir

- **Le test avait raison.** Quand on vous dit qu'un test est flaky, traitez-le comme un rapport de bug.
- **Faites-le échouer à tous les coups.** Vous tenez alors la cause, et vous pouvez prouver la correction.
- **Le vert doit vouloir dire quelque chose.** Une relance peut faire passer le pipeline au vert et livrer le bug.
