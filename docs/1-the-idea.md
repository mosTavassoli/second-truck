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
- The **16:00 truck** needs 10 cold orders and 30 dry orders.

Now we try four choices.

### Choice A: do nothing

| | Ready | Needed | |
|---|---:|---:|---|
| 15:00 truck, cold | 20 | 28 | **8 late** |
| 15:00 truck, dry | 20 | 20 | OK |
| 16:00 truck, cold | 10 | 10 | OK |
| 16:00 truck, dry | 30 | 30 | OK |

Cold has 2 workers, so it prepares only 20 in the first hour. **Total: 8 late.**

### Choice B: move 1 worker to cold

| | Ready | Needed | |
|---|---:|---:|---|
| 15:00 truck, cold | 20 + 8 = 28 | 28 | OK |
| 15:00 truck, dry | 20 | 20 | OK |
| 16:00 truck, cold | 10 | 10 | OK |
| 16:00 truck, dry | 20 | 30 | **10 late** |

Follow the worker who moved:

- **14:00 to 15:00:** walks to cold and works there. Cold gets 8 more orders.
- **15:00 to 16:00:** is still in cold. Dry has only 2 workers, so it prepares 2 x 10 = 20. It needs 30.

The first truck is perfect, but the second one suffers. **Total: 10 late. This is worse than doing nothing.**

### Choice C: move 1 worker to cold, and back at 15:00

| | Ready | Needed | |
|---|---:|---:|---|
| 15:00 truck, cold | 20 + 8 = 28 | 28 | OK |
| 15:00 truck, dry | 20 | 20 | OK |
| 16:00 truck, cold | 10 | 10 | OK |
| 16:00 truck, dry | 20 + 8 = 28 | 30 | **2 late** |

Follow the worker again:

- **14:00 to 15:00:** walks to cold and works there. Cold gets 8 more orders.
- **15:00 to 16:00:** walks back to dry and works there. Dry gets 8 more orders: 20 + 8 = 28. It needs 30.

**Total: 2 late. This is the best so far.**

### Choice D: move 1 worker to cold, and send 2 back at 15:00

Can we do better? Yes. After 15:00, cold needs only 10 orders, and one worker can do that. So **two** workers go to dry.

| | Ready | Needed | |
|---|---:|---:|---|
| 15:00 truck, cold | 20 + 8 = 28 | 28 | OK |
| 15:00 truck, dry | 20 | 20 | OK |
| 16:00 truck, cold | 10 | 10 | OK |
| 16:00 truck, dry | 20 + 8 + 8 = 36 possible | 30 | OK |

**Total: 0 late. This is the best.** Choice C looked good, and we almost stopped there.

### What we learn

| Choice | Late orders |
|---|---:|
| A. Do nothing | 8 |
| B. Move 1 worker | 10 |
| C. Move 1 worker, then back | 2 |
| **D. Move 1 worker, then send 2 back** | **0** |

**Choice B looks perfect at 15:00. At 16:00 you see that it was a mistake.** That is why the system must look at the whole
day, not only the next truck. And D is easy to miss.

This example is small, so a good simple rule also finds D. Our system must be better on **hard** days, with slow workers
and disruptions. We do not know yet if it is. That is the first thing we test.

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

## Is this a real problem?

Yes. Warehouses call it **labor balancing**. A [2020 study](https://www.sciencedirect.com/science/article/abs/pii/S0360835220300036)
describes shift leaders who move workers at the last minute, from experience, to save the next truck. It says this often
hurts the area that loses workers. That is our example.

## What already exists

Companies already sell tools for this. We read about these products and projects and did not run them.

| Who | What it does |
|---|---|
| [CognitOps](https://cognitops.com/intraday-labor-planning-software-warehouses/) | Shows which orders may miss a truck and suggests moving workers. The shift leader decides |
| [Fulfillment Engines](https://www.fulfillmentengines.com/self-balancing-labor-management) | Suggests moves, or makes them alone |
| [Shipsy](https://shipsy.ai/insights/wave-planning-pick-pack-optimization) | Planned to simulate the next 4 hours and suggest moves |
| [WareTwin](https://github.com/WayneChou-bot/WareTwin) | Open source. Copies a simulated warehouse and compares "what if" |
| [NVIDIA warehouse blueprint](https://github.com/NVIDIA-AI-Blueprints/Multi-Agent-Intelligent-Warehouse) | Open source. An AI suggests, a person approves, the result is checked |
| [Algenta](https://docs.algenta.ai/concepts/decision-memory) | Records business decisions and compares them with the result |

**So the idea is not new.** What we try to do well: an open system where anyone can see each promise next to the real
result, including the wrong ones. On 22 December 2026 we found no open project that does this for warehouse decisions.
Our search was short, so we do not say "first" or "only".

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
