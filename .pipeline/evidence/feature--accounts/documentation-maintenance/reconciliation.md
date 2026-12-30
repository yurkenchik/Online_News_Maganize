# As-built reconciliation — feature/accounts

VERIFIED 2026-12-30 against `33245f2`: each claim was compared with the code named and with a passing test (RUN-057, full suite).

## Claims of `docs/accounts/AS-BUILT.md`

| Claim | Code | Test |
|---|---|---|
| Whoever signs up gets an account with the Reader role, and is signed in by the page right after | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/SignUpUseCase.java:38` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR01SignUpTest.java` |
| One account per email, compared exactly as typed; two sign-ups at the same moment give one account | `src/main/resources/db/migration/accounts/V2026_12_30_1__one_account_per_email.sql:2` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR02OneAccountPerEmailTest.java` |
| A password has at least 10 characters, a capital letter, a digit and a special character, and Latin letters only; a refusal names every broken part | `src/main/java/com/onlinenewsmagazine/accounts/domain/vo/NewPassword.java:11` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR03PasswordRuleTest.java` |
| Signing in puts a signed token into a protected cookie; wrong details are refused without saying which one is wrong | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/SignInUseCase.java:38` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR04SignInTest.java` |
| An Administrator creates staff accounts; only the System Administrator creates or governs Administrators | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/CreateStaffAccountUseCase.java:38` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR05StaffAccountsTest.java` |
| A staff member is offered to replace the first password until they answer | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/KeepFirstPasswordUseCase.java:24` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR06FirstPasswordOfferTest.java` |
| A blocked browser gets only the reason, signed in or not, until the account is deleted | `src/main/java/com/onlinenewsmagazine/platform/application/usecase/AuthenticateRequestUseCase.java:31` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR08BlockScreenTest.java` |
| A person deletes their own account; the email and password are erased, the ID stays | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/DeleteOwnAccountUseCase.java:27` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR09DeleteOwnAccountTest.java` |
| A block is final; the account is deleted on the same day 3 months later, by a task that runs daily and at every start | `src/main/java/com/onlinenewsmagazine/accounts/presentation/DueDeletionTask.java:34` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR10BlockedAccountTest.java` |
| Taking a role away changes that role only and counts from the next request | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/SetRolesUseCase.java:25` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR11TakingRolesAwayTest.java` |
| A new password signs out every other device | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/ChangePasswordUseCase.java:33` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR12ChangePasswordTest.java` |
| Every change leaves one history record, saved with the change; the database refuses to change or remove records | `src/main/resources/db/migration/accounts/V2026_12_30_6__account_history.sql:22` | `src/test/java/com/onlinenewsmagazine/accounts/ACCFR01HistoryTest.java` |
| The seeder creates the one System Administrator; `start.sh` runs it before the magazine | `src/main/java/com/onlinenewsmagazine/accounts/presentation/SeederCommand.java:32` | `src/test/java/com/onlinenewsmagazine/accounts/ACCFR02SeederTest.java` |
| Other modules learn that an account exists, was deleted or is unknown, and get the events `accounts.created` and `accounts.deleted` after the change is saved | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/AnswerAboutAccountUseCase.java:22` | `src/test/java/com/onlinenewsmagazine/accounts/ACCFR03DeletionMadeKnownTest.java` |
| Every function has its place on a web page | `src/main/resources/static/shared/magazine.js:113` | `src/test/java/com/onlinenewsmagazine/accounts/NEWSBR13AccountsForEveryoneTest.java` |

## Claims of `docs/news-magazine/AS-BUILT.md`

| Claim | Code | Test |
|---|---|---|
| Every API request is checked at the edge first: who is asking, and whether they are blocked | `src/main/java/com/onlinenewsmagazine/platform/presentation/AuthenticationFilter.java:45` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR04SignInTest.java` |
| An event reaches its receivers after the sender's change is saved; a failing receiver is logged and harms nobody | `src/main/java/com/onlinenewsmagazine/platform/infrastructure/InProcessEventPublisher.java:41` | `src/test/java/com/onlinenewsmagazine/accounts/ACCFR03DeletionMadeKnownTest.java` |
| Modules meet only through published contracts; the build fails otherwise | `src/test/java/com/onlinenewsmagazine/architecture/ArchitectureRulesTest.java` | `src/test/java/com/onlinenewsmagazine/architecture/ArchitectureRulesTest.java` |
| The web pages are plain files that get all data from the API | `src/main/resources/static/shared/magazine.js:7` | `src/test/java/com/onlinenewsmagazine/accounts/NEWSBR13AccountsForEveryoneTest.java` |

## Requirement statuses

| Requirement | Status | Tests |
|---|---|---|
| ACC-BR-01 | built, tests pass | 3 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR01SignUpTest.java` |
| ACC-BR-02 | built, tests pass | 3 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR02OneAccountPerEmailTest.java` |
| ACC-BR-03 | built, tests pass | 3 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR03PasswordRuleTest.java` |
| ACC-BR-04 | built, tests pass | 3 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR04SignInTest.java` |
| ACC-BR-05 | built, tests pass | 4 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR05StaffAccountsTest.java` |
| ACC-BR-06 | built, tests pass | 4 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR06FirstPasswordOfferTest.java` |
| ACC-BR-08 | built, tests pass | 2 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR08BlockScreenTest.java` |
| ACC-BR-09 | built, tests pass | 4 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR09DeleteOwnAccountTest.java` |
| ACC-BR-10 | built, tests pass | 4 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR10BlockedAccountTest.java` |
| ACC-BR-11 | built, tests pass | 3 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR11TakingRolesAwayTest.java` |
| ACC-BR-12 | built, tests pass | 3 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR12ChangePasswordTest.java` |
| ACC-FR-01 | built, tests pass | 3 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCFR01HistoryTest.java` |
| ACC-FR-02 | built, tests pass | 3 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCFR02SeederTest.java` |
| ACC-FR-03 | built, tests pass | 2 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCFR03DeletionMadeKnownTest.java` |
| NEWS-BR-13 | built, tests pass | 2 IDs in `src/test/java/com/onlinenewsmagazine/accounts/NEWSBR13AccountsForEveryoneTest.java` |

**Standing warnings:** none. The web pages were also walked through in a real browser on 2026-12-30: sign-up, sign-in, staff account, first-password offer, roles, password, deletion, block.
