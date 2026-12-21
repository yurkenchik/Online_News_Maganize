package com.onlinenewsmagazine.platform.domain.entity;

/**
 * One delivery of one event to one receiver: delivered only after the receiver commits, retried with growing
 * delays for up to 24 hours, then set aside (NEWS-DEC-64). Behaviour arrives test-first in feature/accounts.
 */
public final class EventDelivery {

    private EventDelivery() {}
}
