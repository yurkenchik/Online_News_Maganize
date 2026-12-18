System scope would be the core place to launch and project the system

In this system design room for system scope my intention was to accept the system global and common patterns, different behavioral patterns, main concepts. Finding the pivot
module to implement

Scaling
Our system won't include the scaling at the bootstrap stage in any way, no matter horizontal, vertical scaling.My intended approach to handle scaling for this system would be
replications but this topic is really not on its time

Data Contracts
We'll use Inputs/Outputs approach in our system and it means that we should always have strong, reasonably defined data contracts for what we put into the request and what we
receive from that request. There shouldn't be any water information or information that conflicts with our rules

API
1) As endpoints convention I prefer using domains, context appointing instead of verbs, so:
- BAD PATTERN: {baseUrl}/v1/accounts/{accountId}/change-role
- GOOD PATTERN: {baseUrl}/v1/accounts/accountsId}/roles
2) We should maintain versioning and it'll be demonstrated for our endpoints at the begging right after base url
3) Headers should maintain X-Header-Example case like Idempotency-Key, X-Request-Id for example
4) Status codes should be defined by outcomes, not by HTTP method, so if some POST request for a comment writing to an article has passed then we receive CREATED (201) status
or FORBIDDEN (403) instead of default 400 in case the error is associated not just with some validation failure but with some resources inappropriate role is trying to reach
5) All requests should accept, return a valid JSON format where it's required

Idempotency
I would like to organize idempotency for handling some requests with exactly the same payload, data, parameters that were sent one-by-one within Idempotency period. For example,
a Reader wanted to send a comment and the website got frozen for a second so user instinctively pressed the send button again and frontend requested the same data from backend.
I would like Idempotency to be handled via Idempotency-Key header

Traceability
I would like to achieve this via different sources and the primary one is via logging we'll have throughout our entire request that will carry all reasonable, not sensitive
information needed for potential debugging. logs should carry a message that identifies what that log is carries and a JSON object that can be later folded, unfolded. Also I want
to have database records like some events, status changes, some dynamic actions history. Status change would be the most important out of this examples list because it's important
for a proper state machine handling

Behavioral components
Despite DDD I projected that our system will also need Inputs/Ouputs approach that's heavily descried in the framework, also non-negotiably we'll need Event-driven architecture
to communicate between modules and actually I intend this would be one also important source of interaction between modules despite domain boundary aggregates

Database
I prefer using 2 database for our system: PostgeSQL and MongoDB and each role will have its own responsibility zone.
- PostgreSQL: This database will respond for non-dynamic, sensitive or configuration, settings data like accounts, profile
- MongoDB: This database will respond for more dynamic data needed for some engagement with people in the public, news feed, personalisation, some trends mechanism calculation etc
Also wanted to mention that our codebase won't almost be aware of some concrete database integration and usage because of DDD layer isolation and I managed it not once and it
worked

First module
As a primary module to develop I've chosen Accounts. It's not reach for business value however technically speaking that's a module that is quite important for another modules as
all or almost all modules will depend on Accounts one

Race condition
There are 2 cases when race condition can happen:
1) Action A passed and action B failed
2) Action A failed and action B passed
And each should be handled with a common pattern for each that our system will adapt from this and will use everywhere

