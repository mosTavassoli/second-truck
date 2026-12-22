# Decisions

Short notes: what we chose, and why. Newest first.

| Date | Decision | Why |
|---|---|---|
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

- The name. "Before Dispatch" is a working name. We have not checked if it is free.
- Is a free local AI model good enough for step 5? We test this before we plan step 5.
