package com.spring.synchronize;

import com.spring.synchronize.domain.SyncTestEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SyncTestService {

    private final SyncTestRepository syncTestRepository;
    private final pessimisticSyncTestRepository pessimisticSyncTestRepository;

    public SyncTestService(SyncTestRepository syncTestRepository, pessimisticSyncTestRepository pessimisticSyncTestRepository) {
        this.syncTestRepository = syncTestRepository;
        this.pessimisticSyncTestRepository = pessimisticSyncTestRepository;
    }

    @Transactional
    public void addData(String data) {
        SyncTestEntity entity = SyncTestEntity.of(data);
        syncTestRepository.save(entity);
    }

    /**
     * synchronized 키워드를 사용하여 id에 해당하는 데이터의 counter를 1 증가시킨다.
     */

    /*
    * 서비스 로직 동작 원리 설명
    * 1. 트랜잭션 시작: @Transactional 어노테이션에 의해 트랜잭션이 시작된다
    * 2. synchronized로 lock 획득 : synchronized (this) 블록에 의해 메서드에 대한 락을 획득
    *  3. 내부 로직 동작 :
        * findById를 통해 데이터베이스에서 SyncTestEntity 엔티티를 조회한다.
        *  incrementCounter() 메서드를 호출하여 엔티티의 카운터를 증가한다.
        *  syncTestRepository.save 를 호출하여 변경된 엔티티를 저장한다.
    *  4. lock 반답 : synchronized 블록을 벗어나면서 락을 반납하게 된다.
    *  5. 트랜잭션 커밋 : 메서드가 종료되면서 트랜잭션이 커밋된다.
    * */

    /*
    * 서비스 로직에서 synchronized를 사용하면 동시성 문제가 발생하는 이유?
    *  1. 스레드 A가 syncIncrementCounter() 메서드 호출
        * 트랜잭션을 시작하고, synchronized 블록에 들어가 락을 획득.
    * 2. 스레드 A의 작업
        * findById(id)로 현재 카운터 값이 99인 엔티티를 조회한다
        *  incrementCounter()를 호출하여 카운터를 100으로 증가.
        *  save(entity)를 호출하지만, 트랜잭션이 커밋되지 전이므로 데이터베이스에 반영되지 않는다.
    * 3.스레드 B가 syncIncrementCounter() 호출
        * 스레드 A가 획득했던 락이 반납된 상태라 synchronized 블록에 들어가 락을 획득한다.
        * 이때 아직 데이터베이스에는 스레드 A가 증가시킨 카운터가 반영되지 않은 상태이다.
    *  4.스레드 B의 작업
        * findById(id)로 데이터를 조회
        * 이때 조회한 데이터는 스레드 A의 트랜잭션이 아직 커밋되지 않았기 때문에 카운터가 99다
        * incrementCounter()를 호출하여 카운터를 100으로 증가시킨다.
        * save(entity)를 호출한다.
        * 락을 반납한다.
    * 5. 스레드 A가 트랜잭션을 커밋
        * 스레드 B의 동작과 무관하게 스레드 A의 트랜잭션이 커밋되면서 카운터 값이 100이 데이터베이스에 반영된다.
    * 6. 스레드 B가 트랜잭션을 커밋
        * 스레드 B의 트랜잭션도 커밋되면서 카운터 값이 100이 데이터베이스에 반영된다.
    * 결과
        * 두 스레드 모두 카운터 값을 99에서 100으로 증가시켰기 때문에, 최종 카운터 값은 100이 된다.
        *  정상적인 경우라면 최종 카운터 값은 101이 되어야 한다.
     * */
    @Transactional
    public void syncIncrementCounter(Long id) {
        synchronized (this) {
            SyncTestEntity entity = syncTestRepository.findById(id).orElseThrow();
            entity.incrementCounter();
            syncTestRepository.save(entity);
        }
    }
    /**
     * id에 해당하는 데이터의 counter를 1 증가시킨다.
     */
    @Transactional
    public void incrementCounter(Long id) {
        SyncTestEntity entity = syncTestRepository.findById(id).orElseThrow();
        entity.incrementCounter();
        syncTestRepository.save(entity);
    }

    @Transactional
    public void pessimisticIncrementCounter(Long id) {
        SyncTestEntity entity = pessimisticSyncTestRepository.findById(id).orElseThrow();
        entity.incrementCounter();
        pessimisticSyncTestRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public List<SyncTestEntity> getAllData() {
        return syncTestRepository.findAll();
    }

}
