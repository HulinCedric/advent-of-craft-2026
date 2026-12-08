# Pull request #118: "Simplify the delivery planner" (closed, not merged)

**Author:** Tinsel. **Reviewer:** Holly.

> **Tinsel:** The planner checks every condition even after it found a courier. I turned it into an `if / else if`
> chain: it's shorter, and a gift only needs one courier anyway.

> **Holly:** Thanks, but no. A gift can need several couriers: an e-mail for the digital part, a sleigh, the magic
> sleigh when the way crosses water. Your chain stops at the first one. And the magic truck must run for every gift
> that leaves, because it carries the tracking tag.
>
> Your branch changes the ledger for about a third of the night. Closing this one.
>
> Also, please write the tests before the refactoring next time, not after. The tests you added were written against
> your new code, so of course they passed.

> **Tinsel:** Fair. I thought it was a bug.

> **Holly:** Everyone does. That's why I keep writing this comment.
