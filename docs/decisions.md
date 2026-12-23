# Decisions

Short notes: what we chose, and why. Newest first.

| Date | Decision | Why |
|---|---|---|
| 2026-12-23 | New days and a new measure for the exam, and the real system uses the policy that wins | With the first days, even the best possible result could not pass the exam. The details are under "Changes" in the design |
| 2026-12-23 | The macOS tests run once a week, not for each pull request | GitHub often had no free Mac. Then the tests were red, but nothing was broken |
| 2026-12-23 | The outbox pattern is part of level 2, together with Kafka | Mostafa wants it, and it solves a real problem: a decision that is saved but never sent |
| 2026-12-23 | The code uses the usual engineering words: scenario, disruption, policy, baseline | The project is public and serious. The first names, like `HiddenWorld`, sounded like a game |
| 2026-12-23 | One pull request for each feature. Code can be public before Mostafa reads it, but not in `main` | We can see later what we built and why. It replaces the rule "no commit before reading" |
| 2026-12-23 | The project is public, with the Apache 2.0 license | Anyone can read, run and check it |
| 2026-12-23 | GitHub runs the tests on Windows, Linux and macOS after each push to `main` | We see quickly if something breaks, or works on only one system |
| 2026-12-22 | The name is Second Truck | It tells the story. A quick search found no software project with this purpose. This is not a legal check |
| 2026-12-22 | No commit of code before Mostafa has read it | The owner must know which code belongs to which task |
| 2026-12-22 | We write all numbers before practice, and we removed the "3 of 5 choices" test | Astra's second review: a useless move could pass that test, and a good system could fail it |
| 2026-12-22 | Think big, build small: six levels, and one new technology at a time | The owner wants a system that grows close to real life without becoming a mess |
| 2026-12-22 | No code before Mostafa can explain the plan | The owner must understand the project |
| 2026-12-22 | OpenSpec for plans, simple pages for the big picture | Short plans before code. Mostafa already knows OpenSpec from work |
| 2026-12-22 | Test the idea before building the system | An independent AI review (GPT-6.3 Astra) and Claude agreed: a nice backend would not show that the idea works |
| 2026-12-22 | One question only: moving workers between two areas | Easy to explain, and the best answer is not obvious |
| 2026-12-22 | AI reads messages. It does not choose workers | Counting and planning are cheaper and safer in normal code |
| 2026-12-22 | No Kafka or Kubernetes at the start | One program is enough for this problem |
| 2026-12-22 | We never say "first" or "only" | Each part exists somewhere, and our search was short |

## Open questions

- Is a free local AI model good enough for step 5? We test this before we plan step 5.
