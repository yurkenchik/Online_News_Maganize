Accounts if a primary module for this project.

Accounts will contain all of that management over users, from their observability to the system to deletion or deactivation.
When a user just watches the website, reads some articles but can't write any comments or writing for help, they're Visitors and it means they have an account. Once a user decides 
they want to not only read articles, but also participate in some activities, be visible on some posts, then they are required to pass registration process and after its completion
they become Readers.

Also in the system will exist the next roles like: Administrator, Editor, Author.

Administrator is the main figure that operates over that system and is shared between HumanAdministrator and SystemAdministrator. Editor and Author belong to staff and their
accounts can be only created via admins, not manually on their own as Readers can do it. In case staff sign-ins in the system for a first time, then they get a chance to change
their set by an admin password.

Also accounts can be either deleted or blocked. Each of these roles, except admins, can delete their accounts and in that case the records will still have the links with their
accounts. In case account is blocked, then this account will still have 3 month retention window until automatic deletion for some observation purposes. SystemAdministrator will
be seeded and if one is already seeded, then nothing happens except some message, but the system definitely shouldn't fall because of it.