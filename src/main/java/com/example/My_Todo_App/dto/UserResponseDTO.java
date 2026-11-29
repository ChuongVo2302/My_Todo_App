package com.example.My_Todo_App.dto;

import com.example.My_Todo_App.model.Role;

public record UserResponseDTO(Long id, String username, Role role) {

}
