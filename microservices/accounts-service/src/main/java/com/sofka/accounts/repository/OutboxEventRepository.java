package com.sofka.accounts.repository;

import com.sofka.accounts.domain.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {
    @Query(value = "select * from outbox_event where processed_at is null order by id asc limit :limit", nativeQuery = true)
    List<OutboxEvent> findUnprocessed(@Param("limit") int limit);
}
