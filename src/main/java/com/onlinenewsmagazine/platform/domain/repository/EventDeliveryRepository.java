package com.onlinenewsmagazine.platform.domain.repository;

import com.onlinenewsmagazine.platform.domain.entity.EventDelivery;
import java.time.Instant;
import java.util.List;

/** The outbox and its deliveries, in each publishing module's own store (NEWS-DEC-63, NEWS-DEC-64). */
public interface EventDeliveryRepository {

    List<EventDelivery> findDue(Instant now);

    void save(EventDelivery delivery);
}
