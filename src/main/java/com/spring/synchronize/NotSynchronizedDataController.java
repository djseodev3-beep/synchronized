package com.spring.synchronize;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/not-synchronize-data")
@RestController
public class NotSynchronizedDataController {

    private final SyncTestService service;

    public NotSynchronizedDataController(SyncTestService service) {
        this.service = service;
    }

    @PostMapping("/add")
    public ResponseEntity<Void> addData(@RequestBody String data) {
        service.addData(data);
        return ResponseEntity.ok().build();
    }
    @PostMapping("/increment")
    public ResponseEntity<Void> incrementCounter(@RequestParam Long id) {
        service.syncIncrementCounter(id);
        return ResponseEntity.ok().build();
    }

}
