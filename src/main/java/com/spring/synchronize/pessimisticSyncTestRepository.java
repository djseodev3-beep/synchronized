package com.spring.synchronize;

import com.spring.synchronize.domain.SyncTestEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface pessimisticSyncTestRepository extends JpaRepository<SyncTestEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<SyncTestEntity> findById(Long id);
}
