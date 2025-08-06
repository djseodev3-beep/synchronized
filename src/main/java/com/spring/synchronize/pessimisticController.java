package com.spring.synchronize;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pessimistic-data")
public class pessimisticController {

    private final SyncTestService service;

    public pessimisticController(SyncTestService service) {
        this.service = service;
    }

    @PostMapping("/add")
    public ResponseEntity<Void> addData(@RequestBody String data) {
        service.addData(data);
        return ResponseEntity.ok().build();
    }
    @PostMapping("/increment")
    public ResponseEntity<Void> incrementCounter(@RequestParam Long id) {
        service.pessimisticIncrementCounter(id);
        return ResponseEntity.ok().build();
    }
}
