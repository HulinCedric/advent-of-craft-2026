---
name: reflect
description: Close an Advent of Craft day with three short reflection questions, one at a time, and save the student's own answers in exercises/dayNN/journey.md, committed in their fork with their work, done or not. The student answers first; the assistant never writes the answers. Use at the end of a challenge or when the student stops for now, also on a without-AI day once they have stopped working on it, or when the student asks to reflect, wrap up or note what they learned.
---

# Reflect

Help the student put into words what they did and understood, and keep it in **`exercises/dayNN/journey.md`**, next
to the day's code in their fork. **The answers are theirs**: ask, listen, don't suggest answers, and don't write them.
Use the language the student writes in.

1. **Ask which day** if it isn't clear.
2. **Check the student has stopped working.** Reflecting comes after working, not during it, but the day doesn't
   have to be finished: "I'm still investigating" is worth keeping. If the student is still in the middle of it,
   suggest coming back when they stop. On a without-AI day this is the only thing you do: don't look at their code
   or comment on it.
3. **Ask the three questions one at a time**, and wait for an answer to each:

   | | English | Français |
   |---|---|---|
   | Surprise | What surprised you? | Qu’est-ce qui vous a surpris ? |
   | Learned | What did you learn, in your own words? | Qu’avez-vous appris, avec vos mots ? |
   | Next | What will you do differently on Monday? | Que ferez-vous autrement lundi ? |

4. **At most one follow-up** per question, and only if the answer is vague. For example: "Can you give an example
   from today?" Short answers are fine, and the student may skip a question.
5. **Don't judge, grade or praise** the answers. Don't add what you think they should have learned.
6. **Show the answers back** as the student gave them, then ask once: "Save these in
   `exercises/dayNN/journey.md`?" Write nothing before a yes. You may tighten the wording only if the student asks,
   keep their voice and say what you changed. Saving says nothing about whether the day is done.
7. **Ask, separately, whether the student counts the day as done.** It is their call, not your assessment of the
   code, and not something `/am-i-done` decides. If the file already has a status, keep it unless the student
   changes it. No answer means `in-progress`.
8. **Write `exercises/dayNN/journey.md`** (`NN` on two digits, the day's folder), in the student's language. If the
   file already exists, show it and ask whether to replace it or keep it. The file looks like this (the day title is
   optional, the stack is the one the student worked in, `status` is `done` or `in-progress`):

   ```markdown
   ---
   advent-of-craft: 2026
   day: 3
   stack: java
   status: done
   ---

   # Day 03: The Frost Golem

   ## What surprised you?

   The student's answer, as they gave it.

   ## What did you learn, in your own words?

   The student's answer.

   ## What will you do differently on Monday?

   The student's answer.
   ```

   - The title starts with `# Day NN` (`# Jour NN` in French).
   - Each question is a `##` heading, written as in the table above. A skipped question keeps its heading, with
     nothing under it.
   - If an answer has a line that starts with `#`, write it as `\#` so it is not read as a heading.
   - Write nothing else: no summary, no advice, no extra headings.
9. **Offer to commit it.** The journey belongs with the day's work, in the student's fork: this file is how they (and
   whoever they share their fork with) find what they learned that day. Ask before committing, commit only this file
   (for example `journey: day 03`), and don't push unless the student asks. A day is closed when its `journey.md`
   says `status: done`; a student can come back later, add to their answers and change the status.
