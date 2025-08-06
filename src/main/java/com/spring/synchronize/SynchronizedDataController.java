package com.spring.synchronize;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/synchronize-data")
@RestController
public class SynchronizedDataController {
    private final SyncTestService syncTestService;

    public SynchronizedDataController(SyncTestService syncTestService) {
        this.syncTestService = syncTestService;
    }

    @PostMapping("/add")
    public synchronized ResponseEntity<Void> addData(@RequestBody String data) {
        syncTestService.addData(data);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/increment")
    public synchronized ResponseEntity<Void> incrementCounter(@RequestParam Long id) {
        syncTestService.incrementCounter(id);
        return ResponseEntity.ok().build();
    }

}
