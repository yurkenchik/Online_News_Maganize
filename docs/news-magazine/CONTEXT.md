> **Status:** living glossary · **Feature:** NEWS · **Fragment:** CONTEXT.
> **Created:** 2026-12-15 · **Last updated at:** 2026-12-26 · **Last updated by:** yurkenchik

# Online News Magazine — Ubiquitous Language

> Glossary only (DOC-009) — no problem statements, no design, no implementation. Every term below is used **strictly** in every other fragment; vendor or legacy terms map *onto* these, never replace them.

| Term | Definition |
|------|------------|
| **Actor** | Anyone or anything that interacts with the system, seen from the business domain as it is: a person, an organisation, an external system or a schedule. The original business projection: it says *who is there*, not what they are allowed to do. Not a **Role**. (OWNER-STATED 2026-12-15) |
| **Role** | A business role: an actor's responsibilities after the responsibility split has been settled, meaning what it is accountable for and allowed to do. Derived from the actors; one actor may hold several roles, and one role may be held by several actors. Not an **Actor**. (OWNER-STATED 2026-12-15) |
| **Access level** | What a Reader may read and whether they see ads: Free, Premium, Student or Corporate. Belongs only to the Reader role; Free is the default. Changes when the Reader pays, upgrades, lets it lapse or cancels; changes nothing about responsibility. Not a **Role**. (OWNER-STATED 2026-12-15) |
| **External system** | A non-human party the business depends on, such as the payment provider or email/push delivery. Not an **Actor**; never holds a **Role**. (OWNER-STATED 2026-12-15) |
| **Subscription owner** | The person who pays for a given subscription. A relation between one person and one subscription, not a **Role**. The owner of a Corporate subscription may add and remove its members. (OWNER-STATED 2026-12-15) |
| **Free reader** | A Reader at the Free access level. Not a separate role. (OWNER-STATED 2026-12-15) |
| **Remark** | One point an Editor raises on a submitted article. An article is returned to its author with a list of remarks; the author revises and resubmits. The Editor never edits the text. (OWNER-STATED 2026-12-15) |
| **Section** | A topical part of the magazine (politics, economy, culture, sport, technology, …). Which sections exist is the Editor's decision. (VERIFIED: assignment p. 8 · owner OWNER-STATED 2026-12-15) |
| **Active Editor** | A person who holds the Editor role and is not blocked. Whether they are online has nothing to do with it. The count of active Editors decides how Editors' own articles are reviewed (BRU-09). (OWNER-STATED 2026-12-15) |
| **Review after publication** | The review of an article that was published without review because the magazine had only one active Editor. It happens once a second active Editor exists. (OWNER-STATED 2026-12-15) |
| **Module rule** | A rule, a function or a scope that belongs to one module, e.g. *an article is reviewed by an Editor before it is published*. Shaped in that module's own run. Not a **Cross-module rule**. (OWNER-STATED 2026-12-16) |
| **Cross-module rule** | A rule no single module can own because it changes several modules at once, e.g. *a reader deletes their account*, *an article is taken down*. Each module run that it touches must agree on it. Not a **Module rule**. (OWNER-STATED 2026-12-16) |
| **Engagement** | The module of what **readers** actively do with **published** articles: comments, ratings and likes (M6). Ratings and likes are two separate reactions in this one module. Not **Editorial**, which covers the work before publication; a view is not engagement either (it is passive, and belongs to the News feed). (OWNER-STATED 2026-12-16) |
| **Editorial** | The module of everything that happens to an article before readers see it, and of the decision to publish or take it down (M7). Not the **News feed**, which presents published articles. (OWNER-STATED 2026-12-16) |
| **Accounts** | The module of a person's account: signing up, roles, blocking, deletion (M8). Not the **User profile**, which is what the person shows and keeps (profile, every per-Reader setting, saved articles; NEWS-DEC-45). Sign-in details stay with Accounts. (OWNER-STATED 2026-12-16) |
| **Advertising** | The module of advertisers' ads and of showing them to readers whose access level includes ads (M9). (OWNER-STATED 2026-12-16) |
| **View** | A reader opening a published article. Passive, unlike a rating or a like, so it belongs to the News feed, not to **Engagement**. Recommendations use views. (OWNER-STATED 2026-12-16) |
| **Administrator** | Either level of the Administrator role: a **Human Administrator** or a **System Administrator**. A rule that names "the Administrator" holds for both (BRU-14). (OWNER-STATED 2026-12-16) |
| **Human Administrator** | The common Administrator: runs the magazine (people, money, settings) but never acts on another Administrator. (OWNER-STATED 2026-12-16) |
| **System Administrator** | The top Administrator level: may do everything a Human Administrator may, and governs the Human Administrators. A live person, not an **External system**. Managed only outside the application in the first version. (OWNER-STATED 2026-12-16) |
| **Blocked** | The state of a person who has no access to the platform at all, whatever roles they hold. Total, with no exceptions (BRU-15): they see only the reason for the block, also after signing out in the same browser. Final: a block is never lifted, and ends only when the account is deleted 3 months later (ACC-DEC-15, ACC-DEC-16). (OWNER-STATED 2026-12-16 · 2026-12-17 · 2026-12-26) |
