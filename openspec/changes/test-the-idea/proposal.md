# Step 1: test the idea

## Why

We believe that trying choices on a copy gives better decisions than a baseline policy. **We do not know it yet.** The answer
decides which policy the real system uses. So we find out first, with little code.

## What Changes

A small Java program with no database, no website, and no AI:

1. It creates simulated shifts, from 14:00 to 16:00, with two areas, ten workers, and two trucks.
2. It plays each shift three times: **do nothing**, **baseline policy**, and **simulation policy**.
3. It counts late orders and prints a table.

The baseline policy must be a good one. Beating a weak baseline proves nothing.

## How we decide

We write all the numbers down **first**. Then we use 200 **practice shifts** to build and fix the program. Then we save
everything in Git and play 500 **exam shifts** that we have never used, **one time**.

Some late orders cannot be saved by anyone. So we first find the **best possible** result of each day, by trying every pair
of moves. We count only the late orders above it: the ones that **somebody could have saved**.

The simulation policy passes only if both are true. The exact rule is in [the design](design.md#5-a-fair-comparison).

| Test | Pass |
|---|---|
| **Better** | It saves at least 25 of every 100 late orders that the baseline policy could have saved, and the difference is not just luck |
| **Fast** | At least 95% of its decisions take less than 2 seconds on this laptop |

If the baseline policy has fewer than 200 late orders that somebody could have saved in the whole exam, there was too little to
win. Then the test gives **no answer**, not a pass.

We also write down two things that are not part of the pass or fail: which choices were used, and how often the real
result was inside the predicted range.

**If it passes,** the real system uses the simulation policy. **If it fails or gives no answer,** the real system uses the
baseline policy, because it is simpler. We publish the result in every case. We do not change the days and try again.

## Capabilities

### New Capabilities

- `shift-simulation`: creates and plays a shift
- `decision-testing`: compares choices and makes a prediction

### Modified Capabilities

None. This is the first change.

## Impact

New Java code in one Maven project. Nothing else exists yet.

**Not in this step:** Spring Boot, PostgreSQL, a web page, packing stations, more than two areas, and AI.
