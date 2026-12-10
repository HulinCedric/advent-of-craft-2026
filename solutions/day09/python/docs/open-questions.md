# Open questions

Rules the code and the other docs don't settle. Don't pick an answer in code: ask, and record the answer here with
where it comes from.

| # | Question | Why it's open | Answer | Source |
|---|---|---|---|---|
| 1 | Does a parcel of exactly 1 kg fly? | DEL-42 says "under 1 kg". | No: 999 g at most. Exactly 1 kg keeps the classic sleigh. | `08-meeting-notes-drones.md` |
| 2 | Is a destination at exactly 500 km near? | Deliveries use `<= 500` but `Destination.is_near()` uses `< 500`. | For deliveries, yes: `<= 500`, `Destination.is_near_for_deliveries`. `Destination.is_near()` stays `< 500` for the Workshop Map team. | `03-incident-kiruna.md` |
| 3 | Can a digital gift fly by drone? | DEL-42 says "parcels". | No: digital gifts are not parcels. | `08-meeting-notes-drones.md` |
| 4 | Can a physical gift of 0 g fly? | Weight 0 is unusual for a parcel. | Yes: it is a parcel under 1 kg. | `08-meeting-notes-drones.md` |
| 5 | Can a `refactor` commit change behaviour, even code nobody calls? | A refactoring can change code that no test covers, such as `Destination.is_near()`. | No. Pin the night with the golden master first; the night must print the same. | `03-incident-kiruna.md`, `04-review-pr-118.md`, `07-sticky-note.md` |
| 6 | May an agent edit a test the team wrote when a ticket changes the behaviour it pins? | DEL-42 breaks `test_sends_a_light_gift_to_a_near_city_by_classic_sleigh` (600 g, classic sleigh). | For DEL-42: keep the test's name and its intent (classic sleigh), and raise the gift to 1200 g so it still pins the classic sleigh. The new behaviour gets its own new tests. | Team decision on DEL-42 |
| 7 | Can a drone cross a sea or an ocean? | DEL-42 doesn't say. | The water rule doesn't change: a parcel under 1 kg to a near destination across water gets `DRN` + `SLG_MAGIC` + `TRK_MAGIC`. | `08-meeting-notes-drones.md` ("everything else doesn't change") |
