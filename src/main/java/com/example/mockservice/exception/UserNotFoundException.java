package com.example.mockservice.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String login) {
        super("Пользователь с логином '" + login + "' не найден в базе данных");
    }
}