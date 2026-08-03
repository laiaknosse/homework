package com.example.mockservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserRequest {

    @NotBlank(message = "login не может быть пустым")
    private String login;

    @NotBlank(message = "password не может быть пустым")
    private String password;

    @NotBlank(message = "email не может быть пустым")
    @Email(message = "email имеет неверный формат")
    private String email;
}