# As-built reconciliation — feature/accounts

VERIFIED 2026-12-30 against `1bc33d6`: each claim was compared with the code named and with a passing test (RUN-065, full suite).

## Claims of `docs/accounts/AS-BUILT.md`

| Claim | Code | Test |
|---|---|---|
| Whoever signs up gets an account with the Reader role, and is signed in by the page right after (ACC-BR-01) | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/SignUpUseCase.java:40` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR01SignUpTest.java` |
| One account per email, compared exactly as typed; two sign-ups at the same moment give one account (ACC-BR-02) | `src/main/resources/db/migration/accounts/V2026_12_30_1__one_account_per_email.sql:2` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR02OneAccountPerEmailTest.java` |
| A password has at least 10 characters, a capital letter, a digit and a special character, and Latin letters only; a refusal names every broken part (ACC-BR-03) | `src/main/java/com/onlinenewsmagazine/accounts/domain/vo/NewPassword.java:11` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR03PasswordRuleTest.java` |
| Signing in puts a signed token into a protected cookie; wrong details are refused without saying which one is wrong (ACC-BR-04) | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/SignInUseCase.java:37` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR04SignInTest.java` |
| An Administrator creates staff accounts; only the System Administrator creates or governs Administrators (ACC-BR-05) | `src/main/java/com/onlinenewsmagazine/accounts/domain/entity/Account.java:88` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR05StaffAccountsTest.java` |
| A staff member is offered to replace the first password until they answer (ACC-BR-06) | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/KeepFirstPasswordUseCase.java:22` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR06FirstPasswordOfferTest.java` |
| A blocked browser gets only the reason, signed in or not, until the account is deleted (ACC-BR-08) | `src/main/java/com/onlinenewsmagazine/platform/application/usecase/AuthenticateRequestUseCase.java:30` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR08BlockScreenTest.java` |
| A person deletes their own account; the email and password are erased, the ID stays (ACC-BR-09) | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/DeleteOwnAccountUseCase.java:25` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR09DeleteOwnAccountTest.java` |
| A block is final; the account is deleted on the same day 3 months later, by a task that runs daily and at every start (ACC-BR-10) | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/DeleteAllDueAccountsUseCase.java:32` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR10BlockedAccountTest.java` |
| Taking a role away changes that role only and counts from the next request (ACC-BR-11) | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/SetRolesUseCase.java:23` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR11TakingRolesAwayTest.java` |
| A new password signs out every other device (ACC-BR-12) | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/ChangePasswordUseCase.java:31` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR12ChangePasswordTest.java` |
| Every change leaves one history record, saved with the change; the database refuses to change or remove records (ACC-FR-01) | `src/main/resources/db/migration/accounts/V2026_12_30_6__account_history.sql:22` | `src/test/java/com/onlinenewsmagazine/accounts/ACCFR01HistoryTest.java` |
| The seeder creates the one System Administrator; start.sh runs it before the magazine (ACC-FR-02) | `src/main/java/com/onlinenewsmagazine/accounts/presentation/SeederCommand.java:30` | `src/test/java/com/onlinenewsmagazine/accounts/ACCFR02SeederTest.java` |
| Other modules learn that an account exists, was deleted or is unknown, and get the events accounts.created and accounts.deleted after the change is saved (ACC-FR-03) | `src/main/java/com/onlinenewsmagazine/accounts/application/usecase/AnswerAboutAccountUseCase.java:20` | `src/test/java/com/onlinenewsmagazine/accounts/ACCFR03DeletionMadeKnownTest.java` |
| Every function has its place on a web page (NEWS-BR-13) | `src/main/resources/static/shared/magazine.js:113` | `src/test/java/com/onlinenewsmagazine/accounts/NEWSBR13AccountsForEveryoneTest.java` |

## Claims of `docs/news-magazine/AS-BUILT.md`

| Claim | Code | Test |
|---|---|---|
| Every API request is checked at the edge first: who is asking, and whether they are blocked | `src/main/java/com/onlinenewsmagazine/platform/presentation/AuthenticationFilter.java:46` | `src/test/java/com/onlinenewsmagazine/accounts/ACCBR04SignInTest.java` |
| An event reaches its receivers a moment after the sender's change is saved, on a thread of its own and in the order raised; a failing receiver is logged and harms nobody | `src/main/java/com/onlinenewsmagazine/platform/infrastructure/InProcessEventPublisher.java:45` | `src/test/java/com/onlinenewsmagazine/platform/infrastructure/InProcessEventPublisherTest.java` |
| Every refusal has one shape: code, message, details, retryable | `src/main/java/com/onlinenewsmagazine/platform/presentation/ErrorMapper.java:31` | `src/test/java/com/onlinenewsmagazine/platform/presentation/ErrorFormatTest.java` |
| While the database can't be reached, requests get 503 | `src/main/java/com/onlinenewsmagazine/platform/presentation/ErrorMapper.java:51` | `src/test/java/com/onlinenewsmagazine/platform/presentation/DatabaseOutageTest.java` |
| A use case marked @InOneTransaction is saved as a whole or not at all | `src/main/java/com/onlinenewsmagazine/platform/infrastructure/InOneTransactionAdvisor.java:14` | `src/test/java/com/onlinenewsmagazine/accounts/application/usecase/InOneTransactionTest.java` |
| Modules meet only through published contracts; the build fails otherwise | `src/test/java/com/onlinenewsmagazine/architecture/ArchitectureRulesTest.java:58` | `src/test/java/com/onlinenewsmagazine/architecture/ArchitectureRulesTest.java` |
| The web pages are plain files that get all data from the API | `src/main/resources/static/shared/magazine.js:7` | `src/test/java/com/onlinenewsmagazine/accounts/NEWSBR13AccountsForEveryoneTest.java` |

## Requirement statuses

| Requirement | Status | Tests |
|---|---|---|
| ACC-BR-01 | built, tests pass in RUN-065 | 3 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR01SignUpTest.java` |
| ACC-BR-02 | built, tests pass in RUN-065 | 3 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR02OneAccountPerEmailTest.java` |
| ACC-BR-03 | built, tests pass in RUN-065 | 3 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR03PasswordRuleTest.java` |
| ACC-BR-04 | built, tests pass in RUN-065 | 3 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR04SignInTest.java` |
| ACC-BR-05 | built, tests pass in RUN-065 | 5 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR05StaffAccountsTest.java` |
| ACC-BR-06 | built, tests pass in RUN-065 | 5 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR06FirstPasswordOfferTest.java` |
| ACC-BR-08 | built, tests pass in RUN-065 | 2 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR08BlockScreenTest.java` |
| ACC-BR-09 | built, tests pass in RUN-065 | 4 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR09DeleteOwnAccountTest.java` |
| ACC-BR-10 | built, tests pass in RUN-065 | 5 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR10BlockedAccountTest.java` |
| ACC-BR-11 | built, tests pass in RUN-065 | 4 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR11TakingRolesAwayTest.java` |
| ACC-BR-12 | built, tests pass in RUN-065 | 3 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCBR12ChangePasswordTest.java` |
| ACC-FR-01 | built, tests pass in RUN-065 | 3 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCFR01HistoryTest.java` |
| ACC-FR-02 | built, tests pass in RUN-065 | 3 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCFR02SeederTest.java` |
| ACC-FR-03 | built, tests pass in RUN-065 | 2 IDs in `src/test/java/com/onlinenewsmagazine/accounts/ACCFR03DeletionMadeKnownTest.java` |
| NEWS-BR-13 | built, tests pass in RUN-065 | 2 IDs in `src/test/java/com/onlinenewsmagazine/accounts/NEWSBR13AccountsForEveryoneTest.java` |
| NEWS-FR-05 | standing warning: holds for the modules built so far, checked by the architecture rules; to be tested again in every module's run | none of its own yet |
| NEWS-FR-04 | the Accounts part (role changes, blocks) is built, tests pass in RUN-065; standing warning for publications and moderation until the Editorial and Engagement runs | `src/test/java/com/onlinenewsmagazine/accounts/ACCFR01HistoryTest.java` |
| NEWS-FR-03 | standing warning: holds for the modules built so far, checked by the architecture rules; to be tested again in every module's run | none of its own yet |
| NEWS-FR-02 | standing warning: holds for the modules built so far, checked by the architecture rules; to be tested again in every module's run | none of its own yet |
| NEWS-BR-01 | not built — standing warning until the Editorial run builds and tests it | none yet |
| NEWS-BR-02 | not built — standing warning until the Editorial run builds and tests it | none yet |
| NEWS-BR-03 | not built — standing warning until the Editorial run builds and tests it | none yet |
| NEWS-BR-04 | not built — standing warning until the Editorial and Engagement runs build and test it | none yet |
| NEWS-BR-05 | the Accounts part is built, tests pass in RUN-065; standing warning for the rest until its module is built | 2 IDs under `src/test/java/com/onlinenewsmagazine/accounts/` |
| NEWS-BR-06 | not built — standing warning until the Editorial and News feed run builds and tests it | none yet |
| NEWS-BR-07 | not built — standing warning until the Editorial and Engagement runs build and test it | none yet |
| NEWS-BR-09 | not built — standing warning until the Subscription system run builds and tests it | none yet |
| NEWS-BR-11 | the Accounts part is built, tests pass in RUN-065; standing warning for the rest until its module is built | 5 IDs under `src/test/java/com/onlinenewsmagazine/accounts/` |
| NEWS-BR-12 | not built — standing warning until the Editorial and News feed run builds and tests it | none yet |
| NEWS-BR-22 | not built — standing warning until the Editorial run builds and tests it | none yet |
| NEWS-BR-23 | the Accounts part is built, tests pass in RUN-065; standing warning for the rest until its module is built | 3 IDs under `src/test/java/com/onlinenewsmagazine/accounts/` |
| NEWS-BR-14 | not built — standing warning until the Editorial run builds and tests it | none yet |
| NEWS-BR-15 | not built — standing warning until the News feed run builds and tests it | none yet |
| NEWS-BR-16 | not built — standing warning until the Engagement run builds and tests it | none yet |
| NEWS-BR-17 | not built — standing warning until the Content personalisation run builds and tests it | none yet |
| NEWS-BR-18 | not built — standing warning until the User profile run builds and tests it | none yet |
| NEWS-BR-19 | not built — standing warning until the Notifications run builds and tests it | none yet |
| NEWS-BR-20 | not built — standing warning until the Subscription system run builds and tests it | none yet |
| NEWS-BR-21 | not built — standing warning until the Advertising run builds and tests it | none yet |
| NEWS-FR-01 | not built — standing warning until every module's run builds and tests its part | none yet |

**Standing warnings:** the system requirements marked above; none for Accounts. The web pages were also walked through in a real browser on 2026-12-30: sign-up, sign-in, staff account, first-password offer, roles, password, deletion, block.
