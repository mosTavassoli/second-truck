# Second Truck

[![tests](https://github.com/mosTavassoli/second-truck/actions/workflows/tests.yml/badge.svg?branch=main)](https://github.com/mosTavassoli/second-truck/actions/workflows/tests.yml)
[![license](https://img.shields.io/github/license/mosTavassoli/second-truck)](LICENSE)
![Java 21](https://img.shields.io/badge/Java-21-blue)

The choice that saves the first truck can hurt the second one.

**A warehouse assistant that tests each way to move workers, asks a person, and keeps score of how often it was right.**

**Status: step 1, testing the idea.** See the [tasks](openspec/changes/test-the-idea/tasks.md).

## Run it

You need Java 21 and Maven. It works on Windows, Linux and macOS.

```
mvn test
java -cp target/classes secondtruck.WorkedExample
```

It plays [the example from page 1](docs/1-the-idea.md#one-example-with-numbers) and prints how many orders are late:

```
A. Do nothing:                    8 late
B. Send 1 to cold:                10 late
C. Send 1 to cold, then 1 to dry: 2 late
D. Send 1 to cold, then 2 to dry: 0 late
```

Then a simple rule, the baseline policy, chooses by itself and shows why. It also finds D.

To see a random day with its disruptions, give any number from 1 to 200:

```
java -cp target/classes secondtruck.ScenarioGenerator 2
```

## Read in this order

| | Page | You will know |
|---|---|---|
| 1 | [The idea](docs/1-the-idea.md) | The problem, one example with numbers, and what is different here |
| 2 | [How it works](docs/2-how-it-works.md) | The parts, and what happens in one decision |
| 3 | [The plan](docs/3-the-plan.md) | The five steps, and when we stop |
| 4 | [Step 1: test the idea](openspec/changes/test-the-idea/proposal.md) | What we build first, and how it can fail |

[Decisions](docs/decisions.md) lists what we chose and why.

## How we work

1. **Read.** Every step starts as a short plan in `openspec/changes/`.
2. **Explain.** Mostafa explains the plan without looking at it. If that is hard, the plan is wrong, and we fix the plan.
3. **Build.** One small task at a time. Each task says which files it touches.
4. **Check.** Each feature gets one pull request. The tests run, another AI reviews it, and Mostafa reads the code. Only then we merge.
5. **Close.** When all tasks of a step are done, the plan moves to the archive, and `openspec/specs/` says what the system does now.

No code is written before point 2.

AI assistants help to write and review the plan and the code. Mostafa reads and approves each task before it goes into `main`.
Everything here is simulated. No real warehouse uses it.

## License

[Apache 2.0](LICENSE)
