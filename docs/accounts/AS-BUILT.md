> **Status:** as-built · **Feature:** ACC · **Fragment:** AS-BUILT.
> **Created:** 2026-12-30 · **Last updated at:** 2027-01-01 · **Last updated by:** yurkenchik · **Verified against:** online-news-magazine @ 1bc33d6

# Accounts — As Built

## 1. Behaviour

Each row is covered by the tests of the requirement named in it (`pipeline test`, RUN-065).

| Behaviour | Where (code citation) | Provenance |
|---|---|---|
| Whoever signs up gets an account with the Reader role, and is signed in by the page right after (ACC-BR-01) | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/SignUpUseCase.java:40` | VERIFIED 2026-12-30 |
| One account per email, compared exactly as typed; two sign-ups at the same moment give one account (ACC-BR-02) | `src/main/resources/db/migration/accounts/V2026_12_30_1__one_account_per_email.sql:2` | VERIFIED 2026-12-30 |
| A password has at least 10 characters, a capital letter, a digit and a special character, and Latin letters only; a refusal names every broken part (ACC-BR-03) | `src/main/java/com/onlinenewsmagazine/accounts/domain/vo/NewPassword.java:11` | VERIFIED 2026-12-30 |
| Signing in puts a signed token into a protected cookie; wrong details are refused without saying which one is wrong (ACC-BR-04) | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/SignInUseCase.java:37` | VERIFIED 2026-12-30 |
| An Administrator creates staff accounts; only the System Administrator creates or governs Administrators (ACC-BR-05) | `src/main/java/com/onlinenewsmagazine/accounts/domain/entity/Account.java:88` | VERIFIED 2026-12-30 |
| A staff member is offered to replace the first password until they answer (ACC-BR-06) | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/KeepFirstPasswordUseCase.java:22` | VERIFIED 2026-12-30 |
| A blocked browser gets only the reason, signed in or not, until the account is deleted (ACC-BR-08) | `src/main/java/com/onlinenewsmagazine/platform/application/usecase/AuthenticateRequestUseCase.java:30` | VERIFIED 2026-12-30 |
| A person deletes their own account; the email and password are erased, the ID stays (ACC-BR-09) | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/DeleteOwnAccountUseCase.java:25` | VERIFIED 2026-12-30 |
| A block is final; the account is deleted on the same day 3 months later, by a task that runs daily and at every start (ACC-BR-10) | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/DeleteAllDueAccountsUseCase.java:32` | VERIFIED 2026-12-30 |
| Taking a role away changes that role only and counts from the next request (ACC-BR-11) | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/SetRolesUseCase.java:23` | VERIFIED 2026-12-30 |
| A new password signs out every other device (ACC-BR-12) | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/ChangePasswordUseCase.java:31` | VERIFIED 2026-12-30 |
| Every change leaves one history record, saved with the change; the database refuses to change or remove records (ACC-FR-01) | `src/main/resources/db/migration/accounts/V2026_12_30_6__account_history.sql:22` | VERIFIED 2026-12-30 |
| The seeder creates the one System Administrator; `start.sh` runs it before the magazine (ACC-FR-02) | `src/main/java/com/onlinenewsmagazine/accounts/presentation/SeederCommand.java:30` | VERIFIED 2026-12-30 |
| Other modules learn that an account exists, was deleted or is unknown, and get the events `accounts.created` and `accounts.deleted` after the change is saved (ACC-FR-03) | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/AnswerAboutAccountUseCase.java:20` | VERIFIED 2026-12-30 |
| Every function has its place on a web page (NEWS-BR-13) | `src/main/resources/static/shared/magazine.js:113` | VERIFIED 2026-12-30 |

## 2. Configuration that changes behaviour

| Setting | Default | Effect | Provenance |
|---|---|---|---|
| `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD` | none, required | The PostgreSQL database | VERIFIED |
| `TOKEN_SIGNING_KEY` | none, required | Signs the sign-in token and the block mark; a new value signs everybody out | VERIFIED |
| `SECURE_COOKIES` | `true` | `false` lets cookies travel over plain HTTP, for local use only | VERIFIED |
| `SEED_EMAIL`, `SEED_PASSWORD` | none | The System Administrator the seeder creates | VERIFIED |
| `magazine.accounts.deletion-schedule` | every day at 00:00 UTC | When due accounts are deleted | VERIFIED |

## 3. Known gaps vs the design

VERIFIED 2026-12-30 against the code; both gaps are accepted in the decisions named.

| Gap | Design says | System does | Tracked in |
|---|---|---|---|
| An event is lost when its receiver fails or the server stops at that moment | the same, accepted | logs the failure and goes on | NEWS-DEC-75, PARK-004 |
| Nothing slows down password guessing except the password rule and the slow hash | the same, accepted | no limit | ACC-BTL-02, NEWS-DEC-75 |
