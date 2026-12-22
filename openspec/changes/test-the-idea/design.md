# Step 1: how we build it

## Context

Read [the example](../../../docs/1-the-idea.md#one-example-with-numbers) first. This page turns it into a program.

## Goals / Non-Goals

**Goals:** a fair test that anyone can run again and get the same numbers.

**Non-Goals:** a realistic model of a real warehouse. The numbers are invented, and the result is only about this
simulated warehouse.

## Decisions

### 1. The shift

- Two areas, **cold** and **dry**. Ten workers. Trucks at 15:00 and 16:00.
- Each order belongs to one area and one truck.
- A worker prepares orders one by one, first for the next truck. Then the worker prepares orders for the later truck.
- Changing area takes 10 minutes. A worker finishes the current order first.
- An order that misses its truck is late. Nobody works on it after that.
- New orders for the 16:00 truck can arrive until 15:00.

Time is only a number in the program, so two hours take a very short time to play.

### 2. The five choices

At 14:00 and again at 15:00, pick one:

1. Do nothing
2. Move 1 worker to cold
3. Move 2 workers to cold
4. Move 1 worker to dry
5. Move 2 workers to dry

"Move one now and back at 15:00" is choice 2 at 14:00 and choice 4 at 15:00.

### 3. The three players

| Player | How it decides |
|---|---|
| **Do nothing** | Never moves anyone |
| **Simple rule** | Looks at the next truck. If one area will be late and the other has free time, it moves the fewest workers that solve it, at most 2. It decides again at 15:00, so it can send workers back |
| **Tested choice** | Copies the shift, plays each choice 30 times, and takes the one with the fewest late orders on average. In these plays, it expects the simple rule to be used at 15:00 |

All three get the same information. When two choices are equal, the player takes the one that moves fewer workers.

### 4. What is hidden

The program that plays the "real" shift knows things the players do not:

| Players know | Hidden |
|---|---|
| Orders waiting now | How many new orders will really come |
| The usual speed of a worker | Each worker's real speed today |
| "Cold is slow, about 30 minutes" | How slow it is, and how long it really lasts |
| | In some shifts, a worker goes home early or an area stops for a while |

The tester makes its own guesses about these. **Its guesses come from different numbers than the real shift**, so it can
be wrong. We write all numbers in one file before the exam.

### 5. A fair comparison

- A **seed** is a number that creates a shift. The same seed always gives the same shift.
- The three players play the same seeds. So one of them cannot get easier days.
- Practice uses seeds 1 to 200. The exam uses seeds 10001 to 10100.
- To check for luck, we take the 100 results, mix them again 10,000 times, and look at the range that covers 95% of the
  answers. If this range does not include "no difference", we say it is not just luck.

### 6. The files

One Maven project. About six small classes:

| File | Its one job |
|---|---|
| `Shift` | Holds the orders, the workers, and the time. It can be copied |
| `ShiftPlayer` | Plays a shift from one moment to another |
| `HiddenWorld` | Creates real shifts and their surprises |
| `SimpleRule` | The good simple rule |
| `TestedChoice` | Tries the five choices on copies |
| `Experiment` | Plays all seeds and prints the table |

## Risks / Trade-offs

- **We make the problem too kind to our idea.** → The simple rule is strong, it can decide twice, and the exam runs once.
- **The tester and the real shift share one mistake.** → They share `ShiftPlayer`. So we check it against the example we
  calculated by hand.
- **We learn only about our own simulation.** → We say this next to every result.
