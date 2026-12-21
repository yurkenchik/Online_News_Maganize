package com.onlinenewsmagazine.platform.domain.repository;

import com.onlinenewsmagazine.platform.domain.entity.IdempotencyRecord;
import com.onlinenewsmagazine.shared.IdempotencyKey;
import java.util.Optional;

/** Kept idempotency keys (system-design.md §7). */
public interface IdempotencyRecordRepository {

    Optional<IdempotencyRecord> findByKey(String clientId, IdempotencyKey key);

    void save(IdempotencyRecord record);
}
