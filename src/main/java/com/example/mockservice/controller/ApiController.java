package com.example.mockservice.controller;

import com.example.mockservice.db.DataBaseWorker;
import com.example.mockservice.dto.UserRequest;
import com.example.mockservice.exception.UserNotFoundException;
import com.example.mockservice.model.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class ApiController {

    private static final int MIN_DELAY_MS = 1000;
    private static final int MAX_DELAY_MS = 2000;

    private final DataBaseWorker dataBaseWorker;

    @GetMapping("/{login}")
    public ResponseEntity<User> getUser(@PathVariable String login) {
        simulateDelay();
        log.info("GET запрос по login={}", login);

        User user = dataBaseWorker.findByLogin(login);
        if (user == null) {
            throw new UserNotFoundException(login);
        }
        return ResponseEntity.ok(user);
    }

    @PostMapping
    public ResponseEntity<User> createUser(@Valid @RequestBody UserRequest request) {
        simulateDelay();
        log.info("POST запрос, login={}", request.getLogin());

        User user = User.builder()
                .login(request.getLogin())
                .password(request.getPassword())
                .email(request.getEmail())
                .date(LocalDateTime.now())
                .build();

        int rows = dataBaseWorker.insert(user);
        log.info("Вставлено строк: {}", rows);

        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    private void simulateDelay() {
        int delayMs = ThreadLocalRandom.current().nextInt(MIN_DELAY_MS, MAX_DELAY_MS + 1);
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}