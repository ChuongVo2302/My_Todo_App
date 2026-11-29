package com.example.My_Todo_App.mapper;

import org.mapstruct.Mapper;

import com.example.My_Todo_App.dto.UserResponseDTO;
import com.example.My_Todo_App.model.User;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponseDTO toResponse(User user);
}
