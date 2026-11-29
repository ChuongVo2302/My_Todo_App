package com.example.My_Todo_App.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.My_Todo_App.dto.UserResponseDTO;
import com.example.My_Todo_App.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/admin")
public class AdminController {
        private final UserService userService;

        public AdminController(UserService userService) {
            this.userService = userService;
        }

        @GetMapping("/users")      
        public List<UserResponseDTO> getAllUser(){
            return userService.getAllUser();
        }

}
