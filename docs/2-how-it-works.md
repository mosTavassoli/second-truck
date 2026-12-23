# 2. How it works

This page describes the finished system. We build it in [five steps](3-the-plan.md). Nothing here exists yet.

## The parts

These are parts of our program, not people. The only person is the **shift leader**.

```text
State  ->  Tester  ->  Shift leader  ->  Decision  ->  Score
```

| Part | What it does | In the example from page 1 |
|---|---|---|
| **Simulated warehouse** | Pretends to be the real warehouse. It has disruptions that the tester does not know | Workers prepare orders, trucks leave |
| **State** | Remembers what is true now | "Cold has 2 workers. 28 orders are needed." |
| **Tester** | Tries every choice on a copy, many times | "A: 8 late. B: 10 late. C: 2 late." |
| **Shift leader** (a person) | Says yes or no | "Yes, choice C." |
| **Decision** | Checks that nothing changed, then does it one time | "The worker is still free. Move them." |
| **Score** | Compares the promise with the result | "I said 2 late. It was 3." |
| **Message reader** (last step, with AI) | Turns a written message into a rule | "Cold is half speed today" becomes: cold prepares 5 orders an hour for each worker |

An easy way to remember:

- **State** is about **now**: "Dry has 3 workers."
- **Tester** is about **if**: "If we move one, 10 orders will be late."
- **Decision** is about **doing it**: "Move the worker."
- **Score** is about **the past**: "I promised 2. It was 3."

The tester is like a computer game. You save the game, try something, and see what happens. Then you load the save and
try something else. The real warehouse never notices.

Everything is one Java program. From step 2, it saves its data in PostgreSQL.

## One decision, step by step

| Time | What happens | What is saved |
|---|---|---|
| 14:00:00 | Cold is behind. The system sees danger for the 15:00 truck | The state at this moment |
| 14:00:01 | The tester plays 5 choices, 30 times each | The prediction for each choice |
| 14:00:20 | The shift leader says yes to "move 1" | Who said yes, and when |
| 14:00:20 | The system checks again: is that worker still free? | Yes: act once. No: refuse and say why |
| 15:00:00 | The first truck leaves | How many orders were late |
| 15:00:01 | The system tests again, because it knows more now | A new prediction, and if the plan changed |
| 16:00:00 | The second truck leaves | How many orders were late in total |
| 16:00:01 | The score is updated for both predictions | "Promised 5 to 12. Result 9." |

## The names in the code

These pages use simple words. The code uses the words that engineers use.

| Here | In the code |
|---|---|
| One day with its problems | A **scenario**, made by `ScenarioGenerator` |
| The problems of a day | `Disruptions` |
| A way to decide | A **policy** |
| The simple rule | `BaselinePolicy` |
| The tester | `SimulationPolicy` |
| Playing a shift | `ShiftSimulator` |

## Three rules we never break

1. **The tester never touches the real state.** It works only on a copy.
2. **One yes means one action.** Two clicks, or a crash in the middle, must not move a worker twice.
3. **Old answers are refused.** If the warehouse changed after the question, the person is asked again.

## The hard problem: do not fool ourselves

Our "real world" is also a simulation. If the tester knew the future, the test would be too easy, and the score would
mean nothing.

So the simulated warehouse has things the tester **does not know**: some workers are slower today, a slowdown lasts
longer than reported, or somebody goes home early. The tester must be able to be wrong.

And we only know the result of the choice we made. For the others we have only a prediction, and we label it that way.

## Technology

| Need | Choice | Why |
|---|---|---|
| Language | Java 21 | You know it, and it is what you want to work with |
| Step 1 | Plain Java and JUnit | Nothing to install or run |
| From step 2 | Spring Boot and PostgreSQL | One program and one database are enough |
| AI, last step | To be tested | A free local model first |

**Not now:** Kafka, Kubernetes, many services, 3D pictures, robots. We add one only when a real problem needs it, and we
write the reason in [decisions](decisions.md).

Next: [The plan](3-the-plan.md)
