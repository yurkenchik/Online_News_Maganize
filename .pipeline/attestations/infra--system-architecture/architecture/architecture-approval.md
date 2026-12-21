System architecture is the main definition of the news magazine system at all. So I would like to describe how it should look like.

The main architecture of the system is DDD (Domain-Driven Design) with bounded contexts that clearly maintains separation between business requirements and real implementation.
The repository will be written on Java + Spring Boot. In the system we will have these 9 bounded contexts (modules):
- Accounts
- Editorial
- News Feed
- User Profile
- Personalisation
- Notifications
- Subscriptions
- Engagement
- Advertising
In addition to that there will to another modules:
- Shared
- Platform
Shared will serve as a core of the system and respond for different preselects, validators, naming records. Platform will respond for different components that can't be either 
extracted to a separate module because it violates DDD rules nor integrated within needed modules. Platform will use different components like Idempotency, Traceability, Error
Handling, Despatching, ... that our system needs from my designed system design.

Queries and events
Queries will be obviously handled by ports where adapters be implemented on infrastructure level whatever its database or vendor however vendor queries have their own rules and
these rules I've even described in the framework. I've decided that events will be used as an additional or primary way to handle communication between modules despite aggregators.
Events will be used in case account created for example and other modules need to know that to make some certain operations on their hand. It'll work by principal or some market
when there's demand for certain good that the store produces and it's being sold and seller doesn't prepare the goods for some concrete buyer, that's buyer who comes for that good,
not store applies to their condition. That was just an example of events organization and what they're needed to us for. For example "accounts.created", "articles.published" and so
on.

Consistency rule
I've considered it yet back to system scope in the System Design room. We'll have 2 main cases like:
1) Action A passed and action B failed
2) Action B failed and action B passed
The main goal will be to prevent forward or backward race condition. It's gonna be implemented in the Platform module that exactly responds for such the universal for the system
solutions as I mentioned it before.

Per-request check at the edge
For this there will be primarily implemented Java Spring Security with JWT that allows us to have a basic for us authentication system. Each request will be guarded by that check.
The point of that check is to answer the next questions:
1) Who is the person?
2) What the person is trying to do?
3) What roles does that person carry?
4) Does that person have the needed for that request role or one of allowed roles?
5) Is that person signed-in?
6) Is that person active

Schema and collections per module
Our system will have 2 databases integrated: PostgreSQL and MongoDB. In System Design:system scope session I've explained that decision. As we have DDD architecture, our system
is protected from direct wiring any of the data source so the implementation will be isolated in infrastructure layer. Each of feature/product module will have separate PostgeSQL
and MongoDB configuration but only declaration - I mean that PostgeSQL will have schema description needed for that module entities and MongoDB will have a similar approach but
with prefix of a module for each. And then they'll be wired into the main data source files/configurations.

Outbox and dispatcher
It'll handle the system consistency that I've mentioned earlier. Every module saves its own change and stores and has events it into their own transaction. Other modules can catch
that information later when it's needed.

Status history
I would like to have some dynamic records that will serve will be a part of tracing responsibility. The point is to keep track of each status changes: what status has been, what
it turned into, transitions are crucial. I'll be universal and it'll be approved for each module separately according to the business needs. There won't be some separate
configuration for that, except entities, repositories etc. within needed modules for these entities.

Platform context
I've already partially covered it in this file and it'll respond for some universal, non-business parts that each or concrete modules require. There will be some scheduling,
idempotency etc, event-driven setup and so on. Each of these components mainly derive from system design projection and have their own application, domain, presentation, 
infrastructure layers to write real implementation.

Platform is architecture-only
It'll respond for some units like handling inputs, outputs, scheduling that helps to building asynchronous processing, maybe in future there will be added some webhook dispatching
and another parts.