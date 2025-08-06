package com.spring.synchronize.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity
public class SyncTestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String data;

    private int counter;

    //팩토리 메서드 생성을 위해 생성자는 private 선언
    // 클래스 내부에 private 생성자에 접근하여 객체를 생성하는 역활을 한다?
    // 이는 객체 생성 로직을 클래스 내부에 캡슐화하여 외부에서는 직접 접근할 수 없도록 하는것.
    // private는 접근제한자 키워드로 해당 멤버(필드, 메서드, 생성자 등)가 정의된 클래스 내부에서만 접근 가능하도록 제한합니다.
    private SyncTestEntity(Long id, String data){
        this.id = id;
        this.data = data;
        this.counter = 0;
    }

    //팩토리 메서드 선언
    // private로 new 을 할 수 없으니 static 메서드를 통해 생성할 수 있음.
    public static SyncTestEntity of(String data){
        return new SyncTestEntity(null, data);
    }

    public void incrementCounter(){
        this.counter++;
    }
}
