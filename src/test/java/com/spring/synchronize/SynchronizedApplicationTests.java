package com.spring.synchronize;

import com.spring.synchronize.domain.SyncTestEntity;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class SynchronizedApplicationTests {

    @Autowired
    private SyncTestRepository syncTestRepository;

    @DisplayName("factory method로 엔티티 생성할 때 메서드 내부에서 id를 null로 설정해도 정상적으로 생성되는지와 테이블에 id가 정상적으로 생성되는지 확인")
    @Test
    void testEntityCreation() {
        //given
        SyncTestEntity entity = SyncTestEntity.of("test data");

        //when
        SyncTestEntity saveEntity = syncTestRepository.save(entity);

        //then
        Assertions.assertThat(saveEntity.getId()).isNotNull();
        Assertions.assertThat(saveEntity.getData()).isEqualTo("test data");
    }

    @DisplayName("factory method로 엔티티를 여러개 생성해서 저장할 떄 메서드 내부에서 id를 null로 설정해도 테이블에 id가 정상적으로 증가하여 저장되는지 확인")
    @Test
    void testEntityDeletion() {
        //given
        SyncTestEntity entity1 = SyncTestEntity.of("test data1");
        SyncTestEntity entity2 = SyncTestEntity.of("test data2");

        //when
        SyncTestEntity saveEntity1 = syncTestRepository.save(entity1);
        SyncTestEntity saveEntity2 = syncTestRepository.save(entity2);


        Assertions.assertThat(saveEntity1.getId()).isNotNull();
        Assertions.assertThat(saveEntity2.getId()).isNotNull();

        Assertions.assertThat(saveEntity1.getData()).isEqualTo("test data1");
        Assertions.assertThat(saveEntity2.getData()).isEqualTo("test data2");

        //id가 generatedValue로 생성되는 경우 id 값이 서로 다르게 생성되는지 확인.
        Assertions.assertThat(saveEntity2.getId()).isNotEqualTo(saveEntity1.getId());
        Assertions.assertThat(saveEntity2.getId()).isGreaterThan(saveEntity1.getId());
    }
}
