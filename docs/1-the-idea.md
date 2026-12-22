# 1. The idea

## The problem

It is 14:00 in a warehouse. Workers collect food for online orders. There are two areas: **cold** and **dry**.

Two trucks leave today, at **15:00** and at **16:00**. An order that is not ready misses its truck, and a customer gets
no food.

The cold area is behind. The shift leader asks: **should I move workers from dry to cold?**

It sounds easy. It is not.

## One example with numbers

Each worker prepares 20 orders an hour. Changing area takes 10 minutes. An order that misses its truck waits until
tomorrow.

| | Workers | Orders for 15:00 | Orders for 16:00 |
|---|---:|---:|---:|
| Cold | 4 | 100 | 60 |
| Dry | 6 | 90 | 130 |

Cold can prepare 80 orders by 15:00, but it needs 100. So 20 orders will be late. What should we do?

| Choice | Late at 15:00 | Late at 16:00 | **All late orders** |
|---|---:|---:|---:|
| Do nothing | 20 | 0 | **20** |
| Move 1 worker to cold | 4 | 20 | **24** |
| Move 2 workers to cold | 10 | 50 | **60** |
| Move 1 now, and back at 15:00 | 4 | 4 | **8** |

**Why are 4 orders still late when one worker helps?** The worker walks for 10 minutes, so only 50 minutes are left. One
order takes 3 minutes, so the worker prepares 16 orders, not 20. Cold gets 80 + 16 = 96 orders. It needs 100.

**Why are 20 orders late at 16:00?** Dry now has 5 workers. They prepare 100 orders by 15:00: 90 for the first truck and
10 for the second. In the next hour they prepare 100 more. That is 110 for the second truck. It needs 130.

**Why is moving 2 workers the worst choice?** They leave together at 14:00 and arrive at 14:10. Cold gets
80 + 16 + 16 = 112 orders, more than it needs. But dry has only 4 workers left. They prepare 80 orders an hour, so 10
are late at 15:00 and 50 at 16:00.

In this first version, workers can move only at 14:00 or at 15:00.

**Moving one worker helps the first truck and hurts the second.** If you look only at 15:00, you make the day worse.
The best choice is easy to miss.

Real days are harder. Workers are not equally fast. Machines slow down. New orders arrive.

## What the system does

1. It sees that a truck is in danger.
2. It copies the warehouse as it is now, and **tries each choice on the copy**, many times.
3. It shows the choices: "Move one now and back at 15:00. I expect 5 to 12 late orders."
4. **A person says yes or no.** The system checks again that nothing changed, then acts.
5. After the truck leaves, it writes down what really happened: "I said 5 to 12. It was 9."

Point 5 is the heart of the project. After many decisions, we can see how often the system was right, and for which
problems we should not trust it.

## Where AI helps

Choosing workers is maths, so normal code does it. The AI reads what people write:

> "Cold is back, but half speed. Don't move anyone from frozen."

It turns the message into rules the system can use. Normal code checks those rules. If the AI is not sure, it asks.

## What already exists

We are not the first with any single part. We read about these projects and did not run them.

| Project | What it does |
|---|---|
| [WareTwin](https://github.com/WayneChou-bot/WareTwin) | Copies a simulated warehouse and compares "what if" scenarios |
| [NVIDIA warehouse blueprint](https://github.com/NVIDIA-AI-Blueprints/Multi-Agent-Intelligent-Warehouse) | An AI suggests, rules check, a person approves, the result is checked |
| [Picnic](https://jobs.picnic.app/en/blogs/our-vision-of-building-an-intelligent-control-center-for-fulfilment) | Suggests actions to the control room. Prediction and simulation are its next steps |
| [Algenta](https://docs.algenta.ai/concepts/decision-memory) | Records business decisions and compares them with the result |

**What we try to do differently:** put these parts together in one warehouse system, show every wrong prediction
openly, and use the score. A kind of decision that is often wrong gets a warning. On 22 December 2026 we found no open
project that does all of this for warehouse decisions. Our search was short, so we do not say "first" or "only".

## What this is not

- It is not a full warehouse system.
- The warehouse is simulated. No real shop uses it, and we always say so.
- It does not act without a person.

## Words

| Word | Meaning |
|---|---|
| **Shift** | The working time we look at, here 14:00 to 16:00 |
| **Late order** | An order that misses its truck |
| **Choice** | One thing the shift leader can do |
| **Copy** | The warehouse in the computer's memory, safe to try things on |
| **Prediction** | What the system expects, as a range, like "5 to 12" |
| **Score** | How often the real result was inside the range |

Next: [How it works](2-how-it-works.md)
