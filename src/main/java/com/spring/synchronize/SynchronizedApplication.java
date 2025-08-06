package com.spring.synchronize;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.*;
import java.util.Base64;

@SpringBootApplication
public class SynchronizedApplication {

    public static void main(String[] args) throws IOException {
        SpringApplication.run(SynchronizedApplication.class, args);

    }
}

