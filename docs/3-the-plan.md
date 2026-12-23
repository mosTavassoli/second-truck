# 3. The plan

**Think big, build small.** Version 1 has five steps. After that, the system can grow level by level.

## Version 1

**Each step is finished and useful alone**, so we can stop after any of them.

| Step | What you can show | Done when |
|---|---|---|
| **1. Test the idea** | A table: tested choices against a simple rule | 500 new shifts were played once, and the result is written down, good or bad |
| **2. Real system** | A page where you see the warehouse and say yes or no | One decision goes from question to result, and is still there after a restart |
| **3. Make it safe** | Proof that it survives trouble | Double clicks, old answers, and crashes never move a worker twice |
| **4. Keep score** | "Inside my range 82 times out of 100" *(example)* | Every decision has a promise and a result, and weak areas get a warning |
| **5. Read messages** | Write "cold is half speed" and see the rule | The AI is compared with simple text rules on messages it has not seen |

## The big picture, after version 1

Each level makes the system closer to a real one. **We plan a level only when the level before it is finished.**

| Level | The real problem | What it brings |
|---|---|---|
| **1. One warehouse** (version 1) | Should I move workers? | Java, Spring Boot, PostgreSQL, a little AI |
| **2. Two systems** | In real life, the warehouse is a different system. Its messages come late, twice, or in the wrong order | Kafka and the outbox pattern |
| **3. It runs all day** | It must work at night, when nobody looks. We must see problems and update it without stopping | Monitoring, alerts, automatic deployment, Kubernetes |
| **4. More decisions** | Milk is missing. A machine is slow. Too many orders come | Stock, and many people changing the same data |
| **5. An AI agent** | Somebody must find out *why* cold is slow, and suggest a new choice | An agent with tools and limits. A good score gives it more freedom, a bad score takes it away |
| **6. Many warehouses** | Two warehouses share trucks and products | Many systems that must agree |

### The rule for new technology

A new technology may enter only when:

1. we can **show the problem** without it, for example with a test that fails,
2. we add **one** at a time,
3. the reason is written in [decisions](decisions.md).

Example: we do not add Kafka because it is modern. At level 2, we first show that a message is lost when our program is
down. Then we test if Kafka solves it. If something simpler works, we use that.

The **outbox pattern** is for another problem at level 2. We save "move 1 worker" in PostgreSQL, and then we must tell the
warehouse. If the program stops between the two, the move is saved but nobody hears about it. With an outbox, we save the
decision and the message together, and send the message later. It can be sent twice, so the warehouse must ignore the second one.

## When we stop or change

- **Step 1:** if trying choices on a copy passes the whole exam, the real system uses it. If not, the real system uses the
  simple rule, and we say so.
- **Step 5 fails:** we publish that the simple rules were better. The project is still good without AI.
- **A step grows** beyond its plan: we cut it, or we move the extra part to a later step.

## Rules against a big mess

- One program and one database until a written decision says otherwise.
- A step has one plan folder. When it is done, the folder goes to the archive.
- Five documents to read, not fifty. A new page must replace something or answer a real question.
- If Mostafa cannot explain a part, we make it simpler before we add more.

Next: [Step 1](../openspec/changes/test-the-idea/proposal.md)
