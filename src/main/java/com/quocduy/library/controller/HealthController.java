package com.quocduy.library.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    @PostMapping("/health")
    @GetMapping()
    public ResponseEntity health(){
        Map<String, String> res = Map.of(
                "status", "ok",
                "msg", "hello"
        );
        return  ResponseEntity.ok(res);
    }

}
