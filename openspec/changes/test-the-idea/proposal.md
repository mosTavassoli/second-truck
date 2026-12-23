# Step 1: test the idea

## Why

We believe that trying choices on a copy gives better decisions than a baseline policy. **We do not know it yet.** If it is
not true, the rest of the project has no reason to exist. So we find out first, with little code.

## What Changes

A small Java program with no database, no website, and no AI:

1. It creates simulated shifts, from 14:00 to 16:00, with two areas, ten workers, and two trucks.
2. It plays each shift three times: **do nothing**, **baseline policy**, and **simulation policy**.
3. It counts late orders and prints a table.

The baseline policy must be a good one. Beating a weak baseline proves nothing.

## How we decide

We write all the numbers down **first**. Then we use 200 **practice shifts** to build and fix the program. Then we save
everything in Git and play 100 **exam shifts** that we have never used, **one time**.

The idea passes only if both are true:

| Test | Pass |
|---|---|
| **Better** | If the baseline policy has 100 late orders in total, the simulation policy has 90 or fewer, and the difference is not just luck |
| **Fast** | 95 of 100 decisions take less than 2 seconds on this laptop |

If the baseline policy has fewer than 100 late orders in the whole exam, the shifts were too easy. Then the test gives **no
answer**, not a pass.

We also write down two things that are not part of the pass or fail: which choices were used, and how often the real
result was inside the predicted range.

**If it fails,** we publish the result. We may change the problem once and use 100 new exam shifts. If it fails again, we
stop.

## Capabilities

### New Capabilities

- `shift-simulation`: creates and plays a shift
- `decision-testing`: compares choices and makes a prediction

### Modified Capabilities

None. This is the first change.

## Impact

New Java code in one Maven project. Nothing else exists yet.

**Not in this step:** Spring Boot, PostgreSQL, a web page, packing stations, more than two areas, and AI.
