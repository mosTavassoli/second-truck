# Step 1: how we build it

## Context

Read [the example](../../../docs/1-the-idea.md#one-example-with-numbers) first. This page turns it into a program.

## Goals / Non-Goals

**Goals:** a fair test that anyone can run again and get the same numbers.

**Non-Goals:** a realistic model of a real warehouse. The numbers are invented, and the result is only about this
simulated warehouse.

## Decisions

### 1. The shift

- Two areas, **cold** and **dry**. Ten workers. Trucks at 15:00 and 16:00. (The small example on page 1 has five workers.)
- Each order belongs to one area and one truck.
- A worker prepares orders one by one, first for the next truck, then for the later truck. Work for the second truck can
  start before 15:00.
- Changing area takes 12 minutes. A worker finishes the current order first.
- The program moves in steps of 6 seconds.

**What happens at exactly 15:00, in this order:**

1. Count the finished orders. An order finished at exactly 15:00 is in time.
2. The truck leaves. Unfinished orders for it are late, and nobody works on them any more.
3. The last new orders arrive.
4. The policy chooses a move.

### 2. The five choices

At 14:00 and again at 15:00, pick one:

1. Do nothing
2. Move 1 worker to cold
3. Move 2 workers to cold
4. Move 1 worker to dry
5. Move 2 workers to dry

- Every worker has a number. The workers with the lowest numbers in that area move.
- Each area keeps at least one worker. A choice that breaks this is not allowed.
- If two choices are equally good, take the one that moves fewer workers. If still equal, take the one to cold.

On page 1, choice D is "move 1 to cold" at 14:00 and "move 2 to dry" at 15:00.

### 3. The three policies

| Policy | How it decides |
|---|---|
| **Do nothing** | Never moves anyone |
| **Baseline policy** | Checks all allowed choices with normal speed and walking time. Counts the late orders for the **next truck**, both areas together. Takes the choice with the fewest |
| **Simulation policy** | Plays each allowed choice 30 times on copies. Counts the late orders for **both trucks**. Takes the choice with the fewest on average |

All three get the same information. The baseline policy is strong: it finds choice D on page 1 alone.

**What a policy sees** is in `Situation`: the workers and the unfinished orders in each area, and which area is slow. At
14:00 a policy is not told about later disruptions. At 15:00 it sees their effect: fewer workers, or more orders left.
No policy is told that an area is stopped.

**How the baseline calculates.** A worker has 60 minutes, and one order takes 6. A worker who moves has 48. In a slow area,
30 minutes count as 15. We count only whole orders for each worker. A worker with an order in their hands needs about 3
minutes to finish it before they can move.

At 14:00, the simulation policy expects the baseline policy to be used at 15:00. At 15:00 it tests again and may choose something else.
We save both predictions and mark when the plan changed.

### 4. The numbers

**We write these before practice.** If practice shows a mistake, we may change a number, and we write what and why under
"Changes" below. After the exam starts, nothing changes.

| | In the real shift (hidden) | What the policies know | What the simulation policy imagines |
|---|---|---|---|
| Workers in cold at 14:00 | 3 to 7 of the 10 | Yes | |
| Speed of a worker | 8 to 12 orders an hour, picked for each worker | "10 an hour" | 9 to 11 |
| Orders for 15:00 | 80% to 95% of what all ten workers can do in an hour. Up to 20 of them are in the wrong area | Yes | |
| Orders for 16:00 | The same rule again. 70% of them are there at 14:00 | The orders that are there, and the plan for the rest | |
| Late new orders | 50% to 150% of the plan, between 14:00 and 15:00 | No | 75% to 125% of the plan |
| Slow area | In half of the shifts, one area is slow from 14:00: 40% to 70% speed for 15 to 60 minutes | "Half speed, about 30 minutes" | Half speed, 20 to 40 minutes |
| A worker goes home | In 10% of the shifts, between 14:10 and 15:50 | Only after it happens | Never |
| An area stops | In 15% of the shifts, for 10 to 20 minutes | No. They only see fewer finished orders | Never |

"What all ten workers can do in an hour" means 10 orders for each worker. First cold gets its fair part,
rounded down, and dry gets the rest. Then a number from -20 to 20 is added to cold and taken from dry. 20 orders are the
work of two workers. We do not use the hidden speeds here, because then
the number of orders would tell the policies something about them. Speeds and orders are whole numbers.
Two workers can have the same speed. The 70% is rounded down.

How the disruptions work:

- Each area gets its own percentage of late new orders, rounded to the nearest order. Each order has its own time. All of
  them are for the second truck.
- If a worker goes home, the order in their hands goes back, and another worker starts it again.
- An area can stop at any minute from 14:10 to 15:40. Workers there wait and keep their order, but nobody starts a new one.
- If an area is slow and also stops, it stops.
- A disruption at exactly 15:00 happens before the move at 15:00.
- A worker can go home and leave an area empty. Only a **move** may not do that, and we check it when the move is chosen.
  "Do nothing" is always allowed.

Every value in a range has the same chance. These numbers are invented. They are not from a real warehouse.

### 5. A fair comparison

- A **seed** is a number that creates a shift. The same seed always gives the same shift.
- Each disruption belongs to a worker or a time. So a policy's choice cannot change which disruptions come.
- The three policies get the same seeds. The five choices are tested on the same 30 imagined futures.
- The simulation policy gets a copy **without** the hidden numbers.
- Practice uses seeds 1 to 200. The exam uses seeds 10001 to 10500. More days mean less luck.
- **The best possible result** of a day: we try every pair of moves and look at the result. It knows the future, so no policy
  can do better. Late orders above it are the ones that **somebody could have saved**.
- **The prediction** is the middle 80%: we play 30 times, remove the 3 lowest and the 3 highest results, and keep the rest
  as the range. We also write how wide the range is, because "0 to 100" is always right and useless.

**The exam rule.** We play the 500 exam days once, and add up the late orders:

- **Could save** = late with the baseline - best possible
- **Did save** = late with the baseline - late with the simulation policy

1. If *could save* is less than 200, there is **no answer**.
2. **Enough:** *did save* is at least 25% of *could save*.
3. **Not luck:** we pick 500 of the exam days at random. The same day can come more than once, and a day always keeps both
   results together. We add up *did save* for them. We do this 10,000 times, with seed 12345, sort the sums, and remove the
   250 lowest and the 250 highest. The lowest one that is left must be more than 0. This shows that the simulation policy is
   better than the baseline. It does not show that the real number is 25%.
4. **Fast:** at least 95% of all its decisions in the exam take less than 2 seconds.

The simulation policy passes only if 2, 3 and 4 are true.

### 6. The files

One Maven project. About ten small classes:

| File | Its one job |
|---|---|
| `Shift` | Holds the orders, the workers, and the time. It can be copied |
| `ShiftSimulator` | Simulates a shift from one moment to another |
| `Disruptions` | The list of what will go differently in one shift |
| `ScenarioGenerator` | Creates real shifts and their disruptions |
| `Situation` | What a policy can see when it decides |
| `Move` | One of the five choices |
| `BaselinePolicy` | A good simple rule. We compare everything with it |
| `SimulationPolicy` | Tries the five choices on copies |
| `Policy` | What every way to decide must offer: `choose` |
| `Experiment` | Plays all seeds, finds the best possible result, and prints the table |

## Risks / Trade-offs

- **We make the problem too kind to our idea.** → The baseline policy is strong, it can decide twice, the numbers are written
  first, and the exam runs once.
- **The simulation policy and the real shift share one mistake.** → They share `ShiftSimulator`. So we check it against the example we
  calculated by hand.
- **We learn only about our own simulation.** → We say this next to every result.

## Changes

- **2026-12-23, before practice:** we removed the row "Still slow at 15:00". A slow time starts at 14:00 and takes at most 60
  minutes, so it is always over at 15:00. No number changed.
- **2026-12-23, before practice:** no policy is told that an area is stopped. Before, the table said "only after it happens".
  It is the same for all policies, and it keeps the rules simple.
- **2026-12-23, before the exam: new days and a new measure.** On the 200 practice days, even the best possible result missed
  the old target. The baseline had 3,397 late orders, and the best possible result had 3,131. That is only 8% fewer, but the
  exam asked for 10%. Most days had too much work, so nobody could save the orders.
  - The days now have a little less work, but it is split unevenly between the areas.
  - We measure the part of the orders that somebody could have saved.
  - The exam has 500 days, not 100.
  - New target: 25% of the orders that somebody could have saved. Before: 10% of all late orders.
  - "No answer" now means less than 200 orders that somebody could have saved. Before: less than 100 late orders.
  - If the simulation policy does not pass, the real system uses the baseline. Before: we wanted to stop.
  - We chose the new days by looking only at the baseline and the best possible result. **We did not run the simulation policy
    on them.** On the old days, a quick version of it had 3,332 late orders, 2% fewer than the baseline.
  - This was our one change of the problem. After the exam starts, we do not change it again.
