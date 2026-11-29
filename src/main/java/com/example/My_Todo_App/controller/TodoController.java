package com.example.My_Todo_App.controller;

import org.springframework.web.bind.annotation.RestController;

import com.example.My_Todo_App.dto.TodoRequestDTO;
import com.example.My_Todo_App.dto.TodoResponseDTO;
import com.example.My_Todo_App.service.TodoService;

import jakarta.validation.Valid;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PutMapping;



@RestController
@RequestMapping("/api")
public class TodoController {
    private final TodoService todoService;

    public TodoController(TodoService todoService){
        this.todoService = todoService;
    }

    @GetMapping("/hello")
    public String getHello() {
        return todoService.getHello();
    }

    @GetMapping("/todos")
    public List<TodoResponseDTO> getAllTodos(@AuthenticationPrincipal UserDetails userDetails) {
        return todoService.getAllTodo(userDetails.getUsername());
    }

    @GetMapping("/todos/{id}")
    public ResponseEntity<TodoResponseDTO> getTodoById(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(todoService.getTodoById(id, userDetails.getUsername()));
    }
    
    @PostMapping("/todos")
    public ResponseEntity<TodoResponseDTO> addTodo(@Valid @RequestBody TodoRequestDTO todoRequestDTO, @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED).body(todoService.addTodo(todoRequestDTO, userDetails.getUsername()));
    }

    @PutMapping("/todos/{id}")
    public ResponseEntity<TodoResponseDTO> putTodo(@PathVariable Long id, @Valid @RequestBody TodoRequestDTO todoRequestDTO, @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(todoService.putTodo(id, todoRequestDTO, userDetails.getUsername()));
    }

    @DeleteMapping("/todos/{id}")
    public ResponseEntity<Void> deleteTodo(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails){
        todoService.deleteTodo(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
