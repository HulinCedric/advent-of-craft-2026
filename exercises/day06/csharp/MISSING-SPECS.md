# WATER-214: missing specs

To: Alberon

WATER-214 only says: *"Compute the daily water ration per elf: 3 L per shift. Night shift gets 50% more. If the
workshop stock is low, reduce the rations."* Most rules live in the two email threads, not in the ticket. Each rule
below gives its source, so it can be checked against what was actually said.

- Thread 1, "Water ration, workshops: what we actually need": Hazel (Thu 8 Oct, 07:12 and 09:05), Alberon (08:40).
- Thread 2, "Re: water ration: Santa has opinions": Santa (Fri 9 Oct, 18:30), Alberon (Sat 10 Oct, 09:15), Santa
  (Sat 10 Oct, 11:02).

WHIP today: 10 scenarios pass, 7 fail. The 7 failures are the three rules left red below.

## 1. Rules implemented

| Rule | Source | Unit tests | WHIP |
|---|---|---|---|
| A craftsperson gets 3 L per shift. | Ticket; Hazel, 07:12: "A craftsperson gets 3 litres of water per shift." | `A_day_shift_elf_gets_3_litres` | S01 |
| The night shift gets 50% more. | Ticket; Hazel, 07:12: "The night shift gets 50% more, because they work next to the ovens." | `A_night_shift_elf_gets_4_5_litres` | S02 |
| Under 30% of the tank capacity, rations are reduced in proportion: at 15% everybody gets half of their normal ration; at or above 30% nobody is reduced. | Hazel, 07:12: "When the stock in a tank falls under 30% of its capacity, we reduce the rations. The reduction is proportional and gradual [...] at 15% (half of the threshold) everybody gets half of their normal ration. At or above 30%, nobody is reduced." | `A_day_shift_ration_is_reduced_in_proportion_under_30_percent_of_the_tank`, `Nobody_is_reduced_while_the_stock_is_at_30_percent_of_the_tank` | S05, S06 |
| The night bonus comes first, then the reduction. | Hazel, 09:05: "Bonus first, then the reduction. A night elf's 4.5 litres is the amount that gets reduced." | `A_night_shift_ration_is_reduced_with_its_night_bonus_under_30_percent_of_the_tank` | (S07, S13: red because of rounding) |
| **Critical: never below 1.5 L, even with an empty tank.** | Hazel, 09:05: "Never below 1.5 litres. Doc Pepperpot's rule, medical, not negotiable. Even with an empty tank." | `An_elf_never_gets_less_than_1_5_litres`, `An_elf_still_gets_1_5_litres_from_an_empty_tank` | S08, S09, S10 |
| **Critical: the whole forge is exempt from the reduction; the night bonus stays.** | Hazel, 09:05: "The whole forge is exempt from the reduction. The night bonus stays, of course." Santa disagreed (Fri, 18:30). Alberon decided (Sat, 09:15): "The forge stays exempt from the reduction. Doc Pepperpot says less than 3 litres in that heat is a medical problem, and I am not signing an incident report for that." Santa's last message (Sat, 11:02): "Fine. You are the CTO. Do it your way, and keep it simple." | `A_forge_elf_is_never_reduced`, `A_forge_elf_keeps_the_night_bonus` | S11, S12 |

S17 (an unknown elf is an error) already passed before any change.

### Why these two are the critical ones

Both are medical rules from Doc Pepperpot, and both protect elves from the reduction itself: without them, the
reduction written from the ticket gives 0 L from an empty tank, and reduces the forge like any other workshop. Health
comes before saving water; a rationing system must never cause a health incident.

## 2. Rules left red

None of them gives an elf less water than they are due: today each one gives more, or a ration instead of an error.

| Rule | Source | What happens today | WHIP |
|---|---|---|---|
| An apprentice gets 2 L per shift instead of 3; the night bonus applies too. | Hazel, 07:12: "An apprentice gets 2 litres, not 3. They are smaller. Doc Pepperpot signed off. The night bonus applies to them too." | Apprentices get a craftsperson's ration (3.0 instead of 2.0, 4.5 instead of 3.0). | S03, S04, S15 |
| Round down to one tenth of a litre, always. | Alberon, Sat 09:15: "we round DOWN to one tenth of a litre, always. The tank is the limit and we never promise water we do not have." Santa had asked for the nearest tenth (Fri, 18:30), then accepted Alberon's decision (Sat, 11:02). | The output rounds to the nearest tenth (2.3 instead of 2.2, 3.8 instead of 3.7, 3.0 instead of 2.9). | S07, S13, S14 |
| Refuse negative sensor readings: an error, not a guess. | Alberon, Sat 09:15: "the sensors send negative readings when they break. Refuse them. An error, not a guess. A wrong ration is worse than no ration." | A negative stock gives 1.5 L (the medical minimum) instead of an error. | S16 |

The negative readings rule comes next: the medical minimum keeps the elf safe, but the ration is wrong, and you said a
wrong ration is worse than no ration.

## 3. Open questions

1. **An apprentice in the forge.** An apprentice gets 2 L per shift (Hazel, 07:12, signed off by Doc Pepperpot), but
   you wrote that less than 3 litres in the forge heat is a medical problem (Sat, 09:15). Which rule wins for an
   apprentice working a day shift in the forge? Today the roster has no apprentice in the forge.
2. **The shape of the reduction.** Hazel gives two points: half the ration at 15%, nobody reduced at 30%. The code
   reduces in a straight line between an empty tank and 30%: ration × stock ÷ (30% of the capacity). WHIP agrees with
   it (S13, S14). Is a straight line what "proportional and gradual" means?
3. **The medical minimum and the rounding.** Is the 1.5 L minimum applied before or after rounding down? The result is
   the same while the minimum is a whole tenth, but the order is written nowhere.
4. **Other wrong readings.** Should a stock above the tank capacity, or a tank with no capacity, be refused like a
   negative reading?
