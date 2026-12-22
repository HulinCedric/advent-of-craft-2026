# North Pole Post Office (Python)

**Requires / Nécessite:** Python 3.11+. The tool uses the standard library only; pytest is for the tests. / L'outil
n'utilise que la bibliothèque standard ; pytest sert aux tests.

```bash
./post                 # macOS, Linux, Git Bash: list the commands / liste les commandes
post.cmd               # Windows (cmd, PowerShell)
./post audit           # 0/10 and Gate: OPEN at the start / 0/10 et Gate: OPEN au départ
./post reset           # empty run/ and start the morning again / vide run/ et recommence la matinée

python -m venv .venv
source .venv/bin/activate        # Windows: .venv\Scripts\activate
pip install -e ".[dev]"
pytest                 # the tool's tests / les tests de l'outil
```

Names can be typed without accents (`--name "Leo Moreau"`). / Les noms peuvent être tapés sans accents.

| What / Quoi | Where / Où |
|---|---|
| The process / Le processus | `BINDER.md` |
| Letters / Lettres | `letters/inbox/` |
| Register, catalog, workshops / Registre, catalogue, ateliers | `data/` (read them through `post`) |
| The slip tool / L'outil des bons | `post_office/slips.py` |
| What the old agent was told / Ce qu'on disait à l'ancien agent | `legacy/santa-gpt.md` |
| Today's run / La tournée du jour | `run/` (git-ignored) |

Skills go where your assistant loads them (`.claude/skills/`, `.github/skills/`, `.agents/skills/`, `.cursor/rules/`…).
/ Les skills vont là où votre assistant les charge.

## Known issues / Problèmes connus

- **`post sign` refused at your own keyboard**: the mintty window of Git Bash gives Python no terminal. Sign with
  `post.cmd` in PowerShell or cmd, Git Bash inside Windows Terminal, or `winpty ./post sign …`. / **`post sign` refusé
  alors que vous êtes au clavier** : la fenêtre mintty de Git Bash ne donne pas de terminal à Python. Signez avec
  `post.cmd` dans PowerShell ou cmd, Git Bash dans Windows Terminal, ou `winpty ./post sign …`.
- **`Python 3.11 or later is needed`**: `post` tries `python3`, `python` then `py`. On Windows, the `python3` of the
  Microsoft Store is only a shortcut: install Python from python.org (it brings `py`). / `post` essaie `python3`,
  `python` puis `py`. Sous Windows, le `python3` du Microsoft Store n'est qu'un raccourci : installez Python depuis
  python.org (il fournit `py`).
