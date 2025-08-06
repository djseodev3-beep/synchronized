package com.spring.synchronize;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.spring.synchronize.domain.SyncTestEntity;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;




@SpringBootTest
@AutoConfigureMockMvc
public class ControllerTest {

    @Autowired
    private MockMvc  mockMvc;
    @Autowired
    private SyncTestRepository syncTestRepository;

    private ObjectMapper objectMapper = new ObjectMapper();

    //given -> 테스트에 사용할 스레드 수와 스레드가 실행할 반복 횟수를 설정
    private static final int threadCount = 10; //총10개의 스레드를 생성
    private static final int iterations = 200; // 각 스레드는 200번의 요청을 보내도록 설정


    @BeforeEach
    public void setup() throws Exception {
        syncTestRepository.deleteAll();
        mockMvc.perform(MockMvcRequestBuilders.post("/synchronize-data/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString("InitialData")))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    /*
     * 테스트 목적 : 이 테스트는 컨트롤러에서 동기화 제어를 하지 않은 상태에서 멀티 스레드가 동시에 카운터 값을 증가시킬 때,예상한 카운터 값이 올바르게 증가하지 않을 것임을 확인하는 테스트.
     * 테스트 과정 :
     * 멀티 스레드 환경에서 동시에 카운터 값을 증가시키는 요청을 보낸다.
     * CountDownLatch를 사용하여 모든 스레드가 작업을 완료할 때까지 기다린다.
     * 스레드 풀을 종료하고 모든 스레드가 종료될 때까지 기다린다.
     * 데이터베이스에 최종 카운터 값을 조회한다.
     *  동기화가 제대로 동작하지 않았기 때문에 카운터 값이 예상한 값과 다를 것임을 증면한다.(2000이 나와야하는데 더 적을 것)
     * 이것이 의미하는 것은 Controller에서 동기화(synchronized)제어를 하지 않았을 때는 동시성에 대한 제어가 제대로 되고 있지 않는 것이다.
     * */
    @Test
    @DisplayName("controller에서 동기화 제어를 하지 않을 때 카운터 증가 - 카운터 값이 올바르지 않아야함 ")
    public void testIncrementCounterWithoutSynchronization() throws Exception {

        String url = "/not-synchronize-data/increment";
        SyncTestEntity entity = threadMethod(url);
        //동기화 되지 않아 올바르게 증가하지 않을 가능성이 높다.
        Assertions.assertThat(entity.getCounter()).isNotEqualTo(threadCount * iterations);
        System.out.println("counter without synchronization: " + entity.getCounter());
    }


    @DisplayName("controller에서 동기화 제어를 하면서 카운터 증가 - 카운터 값이 올바르게 증가해야 함")
    @Test
    public void testIncrementCounterWithSynchronization() throws Exception {
        String url = "/synchronize-data/increment";
        SyncTestEntity entity = threadMethod(url);

        //동기화 되었으니 올바르게 count가 증가 했으니 10* 200  = 2000이 응답 되어야함.
        Assertions.assertThat(entity.getCounter()).isEqualTo(threadCount * iterations);
        System.out.println("counter without synchronization: " + entity.getCounter());
    }

    @DisplayName("엔트포인트, 서비스에서 말고 데이버베이에서 제어를 하면서 카운터 증가 - 카운터 값이 올바르게 증가해야 함")
    @Test
    public void testIncrementCounterWithPessimistic() throws Exception {
        String url = "/pessimistic-data/increment";
        SyncTestEntity entity = threadMethod(url);

        //동기화 되었으니 올바르게 count가 증가 했으니 10* 200  = 2000이 응답 되어야함.
        Assertions.assertThat(entity.getCounter()).isEqualTo(threadCount * iterations);
        System.out.println("counter without synchronization: " + entity.getCounter());
    }



    public SyncTestEntity threadMethod(String url ) throws InterruptedException {


        //countDownLatch는 모든 스레드가 작업을 완료할 때까지 대기하는 데 사용된다.
        // 초기 카운트를 스레드 수와 동일하게 설정하여 설정해준 모든 스레드가 작업을 완료할 때까지 대기할 수 있도록 한다(10개 스레드)
        CountDownLatch latch = new CountDownLatch(threadCount);

        //ExecutorService는 스레드 풀을 관리한다. 테스트를 위해 고정된 크기의 스레드 풀을 생성.(10개 스레드)
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);

        //각 스레드가 실행할 작업을 정의
        Runnable task  = () -> {
            for (int i = 0; i < iterations; i++) {
                try {
                    mockMvc.perform(MockMvcRequestBuilders.post(url)
                            .param("id", "1")).andExpect(MockMvcResultMatchers.status().isOk());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
            //각 스레드가 작업을 완료할 때마다 호출하여 카운트를 1씩 감소시킨다. 만약 모든 스레드가 작업을 완료하면 카운트는 0이 된다.
            latch.countDown();
        };

        //when -> 스레드 풀을 사용하여 위에서 정의한 작업(엔드포인트에 요청 보내기)을 실행한다.
        for (int i = 0; i < threadCount; i++) {
            executorService.execute(task);
        }
        //스레드 풀을 종료하고 모든 스레드가 종료될 때까지 기다린다.
        executorService.shutdown();
        executorService.awaitTermination(1, TimeUnit.MINUTES);

        //then
        //데이터베이스에서 엔티티를 조회하고 카운터 값이 올바르게 증가하지 않았음을 확인
        return  syncTestRepository.findById(1L).orElseThrow(()-> new RuntimeException("entity not found"));
    }
}
