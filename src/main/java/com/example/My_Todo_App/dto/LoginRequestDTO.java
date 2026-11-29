package com.example.My_Todo_App.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(@NotBlank String username,@NotBlank String password) {
    
}
