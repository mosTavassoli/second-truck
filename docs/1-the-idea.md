# 1. The idea

## The problem

It is 14:00 in a warehouse. Workers collect food for online orders. There are two areas: **cold** and **dry**.

Two trucks leave today, at **15:00** and at **16:00**. An order that is not ready misses its truck, and a customer gets
no food.

The cold area is behind. The shift leader asks: **should I move workers from dry to cold?**

It sounds easy. It is not.

## One example with numbers

**The team**

- Cold has **2 workers**. Dry has **3 workers**.
- One worker prepares **10 orders an hour**.
- A worker who changes area walks for 12 minutes. So in that hour, the worker prepares only **8**.

**The work**

- The **15:00 truck** needs 28 cold orders and 20 dry orders.
- The **16:00 truck** needs 10 cold orders and 32 dry orders.

Now we try three choices.

### Choice A: do nothing

| | Ready | Needed | |
|---|---:|---:|---|
| 15:00 truck, cold | 20 | 28 | **8 late** |
| 15:00 truck, dry | 20 | 20 | OK |
| 16:00 truck, cold | 10 | 10 | OK |
| 16:00 truck, dry | 32 | 32 | OK |

Cold has 2 workers, so it prepares only 20. **Total: 8 late.**

Dry has 3 workers and prepares 30 in the first hour. It needs only 20, so it starts early on the next truck.

### Choice B: move 1 worker to cold

| | Ready | Needed | |
|---|---:|---:|---|
| 15:00 truck, cold | 20 + 8 = 28 | 28 | OK |
| 15:00 truck, dry | 20 | 20 | OK |
| 16:00 truck, cold | 10 | 10 | OK |
| 16:00 truck, dry | 20 | 32 | **12 late** |

The first truck is perfect. But dry now has only 2 workers, and the second truck suffers. **Total: 12 late. This is worse
than doing nothing.**

### Choice C: move 1 worker to cold, and back at 15:00

| | Ready | Needed | |
|---|---:|---:|---|
| 15:00 truck, cold | 20 + 8 = 28 | 28 | OK |
| 15:00 truck, dry | 20 | 20 | OK |
| 16:00 truck, cold | 10 | 10 | OK |
| 16:00 truck, dry | 20 + 8 = 28 | 32 | **4 late** |

The worker helps cold, then goes back to help dry. **Total: 4 late. This is the best.**

### What we learn

| Choice | Late orders |
|---|---:|
| A. Do nothing | 8 |
| B. Move 1 worker | 12 |
| **C. Move 1 worker, then back** | **4** |

**Choice B looks perfect at 15:00. At 16:00 you see that it was a mistake.** That is why the system must look at the whole
day, not only the next truck.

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
