> **Status:** living log — append only, never rewrite history · **Feature:** ACC · **Fragment:** DECISIONS.
> **Created:** 2026-12-25 · **Last updated at:** 2026-12-30 · **Last updated by:** yurkenchik

# Accounts — Decisions

> One row per decision; IDs are never reused. System-wide decisions stay in [`../news-magazine/DECISIONS.md`](../news-magazine/DECISIONS.md) (`NEWS-DEC-NN`). The source column names the question in the room's `open-questions.md` that the owner answered.

## 1. Decision log

| ID | Date | Decision (what) | Why | Alternatives rejected | Source | Provenance |
|----|------|-----------------|-----|-----------------------|--------|------------|
| ACC-DEC-01 | 2026-12-25 | A Visitor has no data at all. Becoming a Reader takes an email and a password, nothing else; the profile is filled in later, in User profile | Signing up stays short, and Accounts keeps only what signing in needs | Asking for name and picture at sign-up | Q1, F1, F1a | OWNER-STATED |
| ACC-DEC-02 | 2026-12-21 | No email confirmation in the first version; one account per email | Real confirmation needs an email to be sent, which is not planned now | Confirming the address before the account works | Q2 | OWNER-STATED |
| ACC-DEC-03 | 2026-12-25 | Letter case in an email counts: two spellings that differ only in case are two emails | They may belong to different people or brands | Comparing emails ignoring letter case | F2 | OWNER-STATED |
| ACC-DEC-04 | 2026-12-25 | A password has at least 10 characters, at least one capital letter, one digit and one special character; its letters are Latin only | Consistent, and simpler for the first version | At least 8 characters with no other rule; allowing any alphabet | Q3, F3 | OWNER-STATED |
| ACC-DEC-05 | 2026-12-21 | No cool-down or lock-out after wrong sign-in attempts | It over-complicates the system | A lock-out after several attempts | Q3 | OWNER-STATED |
| ACC-DEC-06 | 2026-12-21 | No forgotten-password feature; handled by the operator outside the application | Not needed now | A temporary password set by an Administrator on request | Q4 | OWNER-STATED |
| ACC-DEC-07 | 2026-12-25 | The Administrator sets a staff member's first password. At the first sign-in the offer to change it is always shown; keeping or changing it is the person's choice | The person decides about their own password | A forced change at the first sign-in | Q5, F4 | OWNER-STATED |
| ACC-DEC-08 | 2026-12-25 | A block can be lifted, with a reason, by the same Administrators who may block that person | Keeps the hierarchy among Administrators | No unblocking; any Administrator unblocking anyone | Q6, F5 | OWNER-STATED |
| ACC-DEC-09 | 2026-12-25 | The block screen stays in the browser until the person is unblocked; their next visit after that clears it | An unblocked person must not stay locked out | A fixed lifetime for the block screen | Q7, F6 | OWNER-STATED |
| ACC-DEC-10 | 2026-12-25 | Only the person deletes their own account, Readers and staff alike. No Administrator deletes anyone's account | An Administrator's tool against a person is the block | An Administrator deleting accounts too | Q8, F7 | OWNER-STATED |
| ACC-DEC-11 | 2026-12-25 | A blocked account is deleted automatically 3 months after the block; an unblock before then cancels the deletion | Blocked accounts are not kept forever | Keeping blocked accounts; deleting them at once | Q8, F7 | OWNER-STATED |
| ACC-DEC-12 | 2026-12-25 | After a deletion, the person's articles show "Former author" and their comments "deleted user" | What was published stays, without naming the person | Removing their articles and comments | Q8, F7 | OWNER-STATED |
| ACC-DEC-13 | 2026-12-21 | A separate seeder creates the first System Administrator | No one inside the application may create one (NEWS-BR-23) | A one-off command in the application | Q9 | OWNER-STATED |
| ACC-DEC-14 | 2026-12-21 | NEWS-BTL-03 stays accepted: a blocked person can read from another browser | Handling it is an over-complication now | Recognising the person across browsers | Q10 | OWNER-STATED |
| ACC-DEC-15 | 2026-12-26 | No unblocking: a block cannot be lifted, and the blocked account is deleted 3 months after the block. Supersedes ACC-DEC-08 and the unblock parts of ACC-DEC-09 and ACC-DEC-11 | Keeps blocking simple | Unblocking with a reason within the 3 months (ACC-DEC-08) | ACC-Q-01 | OWNER-STATED |
| ACC-DEC-16 | 2026-12-26 | The deletion of a blocked account ends the block: the block screen clears at the next visit, and the email can be used again | The account no longer exists, so nothing is left to block | A block screen that stays forever; an email refused forever | ACC-Q-01 | OWNER-STATED |
| ACC-DEC-17 | 2026-12-26 | Taking a staff role away does not make the person a Reader; they keep exactly the roles they still hold | What is left depends on the roles the person has | Turning the account into a Reader account | ACC-Q-02 | OWNER-STATED |
| ACC-DEC-18 | 2026-12-26 | Anyone can change their password at any time | — | Only at a staff member's first sign-in | ACC-Q-03 | OWNER-STATED |
| ACC-DEC-19 | 2026-12-26 | Changing a password does not ask for the current one | The owner chose the simpler step | Asking for the current password first (recommended) | review 2026-12-26 | OWNER-STATED |
| ACC-DEC-20 | 2026-12-26 | A person left with no role can sign in, change their password and delete their account; otherwise they do only what a Visitor may | The account still belongs to the person | — | review 2026-12-26 | OWNER-STATED |
| ACC-DEC-21 | 2026-12-26 | Deleting an account erases its email and password; the records of its history keep only the account ID | The history must survive without personal data | — | review 2026-12-26 | OWNER-STATED |
| ACC-DEC-22 | 2026-12-26 | Running the seeder again changes and erases nothing, without exception | Setting up an environment twice must be harmless | — | review 2026-12-26 | OWNER-STATED |
| ACC-DEC-23 | 2026-12-26 | A blocked account is deleted on the same day of the month 3 months later; when that month has no such day, on its last day | It is how calendars usually count months | The first day of the next month | PARK-003 (Design) | OWNER-STATED |
| ACC-DEC-24 | 2026-12-26 | A special character is any visible symbol that is neither a letter nor a digit. A space is allowed in a password but does not count as one | Refuses no good password | Refusing spaces; a short fixed list of symbols | PARK-003 (Design) | OWNER-STATED |
| ACC-DEC-25 | 2026-12-26 | Changing a password signs the person out on every other device; the device used for the change stays signed in | It removes anyone who had learned the old password | Leaving other devices signed in for up to 24 hours | Design room | OWNER-STATED |
| ACC-DEC-26 | 2026-12-26 | Accounts announces a deletion with an event that carries only the account ID and the time, and also answers when a module asks about an ID | User profile must erase the person's name and picture, and nobody would tell it otherwise | Only answering when asked | Design room | OWNER-STATED |
| ACC-DEC-27 | 2026-12-27 | Passwords are stored as Argon2id hashes, each with its own random salt | The strongest common choice, and it takes passwords of any practical length | bcrypt, which uses only the first 72 bytes | Architecture room | OWNER-STATED |
| ACC-DEC-28 | 2026-12-27 | The sign-in token is kept in a cookie that page scripts can't read and other sites can't use, and is signed with one secret key from the environment. Replacing the key signs everyone out | There is only one server, so one key is enough, and a harmful script can't steal the token | A key pair; keeping the token in the browser's storage | Architecture room | OWNER-STATED |
| ACC-DEC-29 | 2026-12-27 | The one check at the edge also compares the sign-in number and reads the block mark, asking Accounts through the interface it already uses | One place decides who may pass, so no request can go around it | A second check inside Accounts | Architecture room | ASSUMED ⏳ (agent; accepted by the owner's approval of `ARCHITECTURE.md`) |
| ACC-DEC-30 | 2026-12-30 | The due day of a blocked account is saved with the block, and a small daily task deletes the accounts that are due | The same result with far less code | A general scheduler that stores one job for each block | Architecture review with the owner | OWNER-STATED |
| ACC-DEC-31 | 2026-12-30 | The seeder stays separate from the magazine; one start script runs the seeder, then the magazine | ACC-FR-02 and NEWS-BR-23 stay as they are, and the demo is still one command | Creating the System Administrator when the magazine starts | Architecture review with the owner | ASSUMED ⏳ (agent; the owner sent the run back on this proposal without objecting) |
| ACC-DEC-32 | 2026-12-30 | Requests forged by other sites are stopped by the cookie's `SameSite=Strict` and by accepting only JSON bodies | The idempotency header was the second barrier and is gone (NEWS-DEC-75); JSON takes its place with no extra code | A separate anti-forgery token on every form | Architecture room | ASSUMED ⏳ (agent) |

## 2. Open questions

ASSUMED ⏳ — found while drafting the requirements; the recommendations are the agent's, and each status is the owner's answer.

| ID | Question | Recommendation | Owner | Status |
|----|----------|----------------|-------|--------|
| ACC-Q-01 | A blocked account is deleted after 3 months, so it can never be unblocked. Does the block screen then stay in that browser forever, and may the person sign up again with the same email? | The deletion ends the block: the screen clears at the next visit, and the email can be used again | yurkenchik | resolved 2026-12-26 — ACC-DEC-15, ACC-DEC-16 |
| ACC-Q-02 | When a staff member's last staff role is taken away, what is left of their account? | It stays as an ordinary Reader account | yurkenchik | resolved 2026-12-26 — ACC-DEC-17 |
| ACC-Q-03 | Can a signed-in person change their password at any later time, or only when offered at a staff member's first sign-in? | At any time, by giving the current password first; otherwise a password someone else has learned can never be replaced | yurkenchik | resolved 2026-12-26 — ACC-DEC-18 |
