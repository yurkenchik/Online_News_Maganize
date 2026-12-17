Within System Scope I've intended to organize the modules we will have and their contains

In the result we received that we'll have the next modules:
1) Accounts: The primary module that will be wired to all needed modules but it doesn't wire any and works like some publisher or orchestrator if to tell from technical perspectives
This module will contain organization for accounts like: Author, Editor, Reader, Administrator
2) Editorial: This module will be dedicated to Editor role which will have the responsibilities of reviewing articles, publishing them. Here I've already shaped 2 basic requirements
for this module like:
- Editor has 48 hours window to review the article and then publish 
- In case an assigned Editor didn't manage review within the window they will receive the sanction and in case sanctions number reaches an allowed limit they will be reviewed by
an Administrator will the final verdict whether they're kicked off of the platform or not 
- In case we have only one Editor then the Editor's article will be automatically published without another Editor's review 
- In case there is no any active Editor then Authors should receive the informational message as staff 
- Readers shouldn't receive any messages that concern operational part related to Editor workflow
- Editor doesn't change the original article but only returns the message with remarks list
3) News feed: This module is dedicated to the line of news every user receives, there are no still any concrete shaped requirements for this module but this module responds for
showing news to a user where trends are decided by one of the next modules like Personalisation
4) User profile: This module responds for user account configuration, name, personal information, another features and its configured data will be shared to another modules like
articles for example, shown user information for Administration that helps admins quickly identify some concrete person in case that one violated some rules or needs some
technical support to figure something out
5) Personalisation: As I mentioned it in News feed module this module will respond for personal loved content, preferences with its one algorytmph that pushes some content to user
6) Engagement: This module is responsible for different interactions like commenting on posts, answering some questions, rating, likes and another actions with people in the
community where as an example I can take Reddit. Also likes, ratings will be used in Personalisation data sets
7) Notifications: This module will have its own configuration to allow/forbid push notifications, sending some notifications on concrete topics, tags etc.
8) Subscriptions: This module responds for billing system of users or to be more precise setting them permissions and roles. We have currently the next roles:
- Reader: a common user that reads the articles, gives some feedback, sends comments
- Author: platform staff that writes the articles
- Editor: a person that responds for reviewing Authors' articles, publishing them, moderating some comments and in overall can upgrade the quality of articles
- Administrator: an admin and also a staff of the platform
And for subscriptions we have 1 role that has subscriptions tiers - Readers and there are next tiers:
- Free (default one)
- Student (with real documents confirmation)
- Premium (full permissions suite for an individual)
- Corporate (has the same or custom permissions set with custom pricing that depends on the number of people that are invited on this platform)
9) Advertising: This module will respond for mechanism of pushing adds to user that are on Free subscription tier and it concerns only Reader role and staff shouldn't receive any
kind of advertisement

I've decided that as a base launch pivot we will have this modules implementation order: Accounts -> Editorial -> News feed
And then after that we'll have the next logical chain like: User profile -> Engagement -> Personalisation -> Subscriptions

About roles
- I wanna notice that Administrator can never touch the content that an Author created
- A Reader without account will still be able to read some articles but can't participate
- We don't switch between roles regarding to a case but system just validates if a user has concrete permissions to an intended action according to roles they have
- Administrator roles will have 2 types at the MVP and its SystemAdministrator and HumanAdministrator where SystemAdministrator responds for overall system management and
HumanAdministrator observes people, behavior, rules violation and forbidden content, spamming. And SystemAdministrator also has these responsibilities with additional duty to 
analyze HumanAdministrators. HumanAdministrator can be created, deleted, managed by SystemAdministrator whereas SystemAdministrator himself is created and managed on database
level