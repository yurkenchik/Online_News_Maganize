# Open questions — feature/accounts (Requirements room)

**Raised:** 2026-12-21, by the agent, for the owner to answer before any requirement is proposed.

**Scope (owner, 2026-12-21):** the Accounts requirements already in `REQUIREMENTS.md` (NEWS-BR-05, 06, 07, 11, 12, 13, 23 and NEWS-FR-02, 04, 05), refined by the roadmap items for Accounts: staff created only by an Administrator (PARK-010 of `analysis/system-scope`), the blocked browser mark (PARK-002 of `infra/system-architecture`), unblocking and deletion (PARK-003), email rules (PARK-004). Out: the Administrator people page (PARK-007) and the support form (PARK-009).


| # | Area | Question | Why it matters | Agent's recommendation | Owner's answer |
|---|------|----------|----------------|------------------------|----------------|
| Q1 | Sign-up | What does a Visitor give to sign up? | NEWS-BR-13 says only "sign up"; the name and picture belong to User profile (NEWS-DEC-31) | Email and password only | Resolved: A Visitor has not signed up, so nothing about email, password or profile data exists or shows on their side (2026-12-21). Follow-up F1: the sign-up fields |
| Q2 | Email | Is the email checked as really the person's before the account works? | A confirmation email has to be sent, and Accounts depends on no module (NEWS-FR-02), Notifications included | No confirmation in the first version; one account per email, compared ignoring letter case | Resolved: No real email confirmation for now; one account per email; letter case is **not** ignored (2026-12-21). Follow-up F2 |
| Q3 | Password | What makes a password acceptable, and what happens after many wrong sign-ins? | Guessing passwords; locking out the real owner | At least 8 characters; no lock-out, the per-client rate limit slows guessing | Resolved: At least 10 characters, Latin by default, at least one special character, one capital letter and one digit. No cool-down after wrong attempts: it over-complicates the system (2026-12-21). Follow-up F3 |
| Q4 | Forgotten password | Can a person who forgot their password get back in, and how? | Same email problem as Q2 | Out of the first version; a Human Administrator sets a temporary password on request | Resolved: No forgotten-password feature now; handled at database or personal-management level (2026-12-21) |
| Q5 | Staff accounts | When an Administrator creates an Author or Editor, who chooses the first password, and can an existing Reader be made an Author or Editor? | PARK-010 says staff never sign up; NEWS-BR-13 says the Administrator "appoints a person" | The Administrator sets a temporary password that must be changed at first sign-in; an existing account can also be given Author or Editor | Resolved: The Administrator sets the first password; at the first sign-in the person is offered to change it (2026-12-21). Follow-up F4 |
| Q6 | Unblocking | Can a block be lifted, by whom, and must the reason be given? | NEWS-BR-11 has blocking only; a mistaken block is otherwise forever | Yes, by any Administrator allowed to block that person (NEWS-BR-23), always with a reason, recorded (NEWS-FR-04) | Resolved: A blocked person can be unblocked, with a reason given for the unblock (2026-12-21). Follow-up F5: who may unblock |
| Q7 | Blocked browser mark | How long does the browser keep showing the block screen, and what happens to it after an unblock? | NEWS-DEC-55 keeps the screen after sign-out; an unblocked person must not stay locked out in that browser | Until the person is unblocked; the next visit after the unblock clears it | Resolved through follow-up F6 and ACC-Q-01 |
| Q8 | Deletion | Who can delete an account, and what happens to what the person wrote? | Comments, ratings and articles live in other modules; history (NEWS-FR-04) must survive | The person deletes their own account, an Administrator can too; their personal data is erased; articles stay credited to "former author", comments to "deleted user"; history keeps only the account ID | Resolved: Readers delete their own account to end their interactions; staff the same. A blocked account is not deleted, only blocked, and is deleted automatically 3 months after the block. When an Author's or Editor's account is deleted, their articles and the like show "Author" and their comments "deleted user"; the same for Readers' comments (2026-12-21). Follow-up F7 |
| Q9 | System Administrator | Who creates the first System Administrator, and when? | NEWS-BR-23 keeps it outside the application (PARK-006); without one nobody can appoint a Human Administrator | The operator runs a one-off command on the server at installation; it refuses to run if one already exists | Resolved: A separate seeder creates the main System Administrator (2026-12-21) |
| Q10 | Other browsers | Does the accepted limit NEWS-BTL-03 (a blocked person can read from another browser) stay accepted? | BLOCKERS.md says the owner settles it in the Accounts run | Keep it accepted for the first version | Resolved: Left as-is, no action: handling it is an over-complication now (2026-12-21) |

## Follow-ups (raised 2026-12-21)

| # | From | Question | Owner's answer |
|---|------|----------|----------------|
| F1 | Q1 | What does a Visitor fill in to sign up: email and password only, or more? | Resolved: The owner: a Visitor fills in nothing (2026-12-25). Agent's reading to confirm: the sign-up form is what ends being a Visitor; see F1a |
| F2 | Q2 | With letter case kept, `Anna@mail.com` and `anna@mail.com` are two accounts, and signing in needs the exact case. Intended? | Resolved: Letter case is kept: different people or brands may use `UserUnknown@gmail.com` and `userunknown@gmail.com` (2026-12-25) |
| F3 | Q3 | "Latin by default": are letters outside the Latin alphabet (e.g. Cyrillic) refused in a password, or only not required? | Resolved: Latin letters only; other alphabets are refused. More consistent, and simpler for the first version (2026-12-25) |
| F4 | Q5 | Is changing the first password at first sign-in required or optional? And can an existing Reader account be given Author or Editor? | Resolved: At the first sign-in the offer to change the password is always shown; keeping or changing the password is the person's choice (2026-12-25) |
| F5 | Q6 | Who may unblock: the same Administrators who may block that person? | Resolved: The same Administrators who may block that person; it keeps the hierarchy among Administrators (2026-12-25) |
| F6 | Q7 | How long does the blocked screen stay in the browser, and does an unblock clear it? | Resolved: The block screen stays until the person is unblocked; their next visit after the unblock clears it (2026-12-25) |
| F7 | Q8 | Can an Administrator delete someone's account? Does an unblock before 3 months cancel the automatic deletion? Exact label on a deleted author's articles? | Resolved: No Administrator deletes anyone's account: an Administrator blocks, and a blocked account is deleted automatically 3 months after the block; only the person deletes their own account. An unblock before the automatic deletion cancels it. A deleted author's articles show "Former author" (2026-12-25). The owner's wordings for labels are close values, not final |
| F1a | F1 | Signing up is the step where a Visitor stops being a Visitor; the sign-up form itself asks for the email and the password that Q2 and Q3 rule on, and nothing else (name and picture come later, in User profile). Is that the intent? | Resolved: Yes. A Visitor has no data at all; to become a Reader they give their email and a password, which creates the account, and they can fill in their profile later in User profile (2026-12-25) |

## Raised while drafting (2026-12-25)

Full text and recommendations in `docs/accounts/DECISIONS.md` §2.

| # | From | Question | Owner's answer |
|---|------|----------|----------------|
| ACC-Q-01 | Q7, Q8 | After the automatic deletion of a blocked account, does the block screen clear, and can the email be used again? | Resolved: No business logic for unblocking within the 3 months: keep it simple. "Alright" is read as accepting that the deletion ends the block (2026-12-26) |
| ACC-Q-02 | Q5 | What is left of a staff account when its last staff role is taken away? | Resolved: They do not automatically become a Reader; it depends on which roles they have (2026-12-26) |
| ACC-Q-03 | Q4, Q5 | Can a person change their password at any later time? | Resolved: Anyone can change it at any time (2026-12-26) |

The answer to ACC-Q-01 replaces the earlier answers to Q6 and F5, and the unblock parts of F6 and F7 (ACC-DEC-15).

## Review of the draft (2026-12-26)

| # | Point put to the owner | Owner's answer |
|---|------------------------|----------------|
| a | A mistaken block cannot be undone (ACC-BTL-03): accepted for the first version? | Resolved: Yes |
| b | Changing a password asks for the current one first? | Resolved: No |
| c | A person left with no role can sign in, change their password and delete their account, otherwise only what a Visitor may? | Resolved: Yes |
| d | Deletion erases email and password; records keep only the account ID? | Resolved: Yes |
| e | A second seeder run changes nothing? | Resolved: Yes, without exception; nothing is erased |
| f | NEWS-BR-13 reworded from "appoints a person" to "creates a staff account"? | Resolved: Yes |
