package com.example.My_Todo_App.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequestDTO(@NotBlank @Size(min = 4, max = 50, message = "Name must be 4 to 50 characters") String username,
                                 @NotBlank @Size(min = 8, max = 64, message = "Password must be 8 to 64 characters") String password) {

}
