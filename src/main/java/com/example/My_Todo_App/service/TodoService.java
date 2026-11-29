package com.example.My_Todo_App.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.My_Todo_App.dto.TodoRequestDTO;
import com.example.My_Todo_App.dto.TodoResponseDTO;
import com.example.My_Todo_App.exception.ResourceNotFoundException;
import com.example.My_Todo_App.mapper.TodoMapper;
import com.example.My_Todo_App.model.Todo;
import com.example.My_Todo_App.model.User;
import com.example.My_Todo_App.repository.TodoRepository;
import com.example.My_Todo_App.repository.UserRepository;

@Service
public class TodoService {
    private final TodoRepository todoRepository;
    private final TodoMapper todoMapper;
    private final UserRepository userRepository;

    public TodoService(TodoRepository todoRepository, TodoMapper todoMapper, UserRepository userRepository){
        this.todoRepository = todoRepository;
        this.todoMapper = todoMapper;
        this.userRepository = userRepository;
    }

    public String getHello(){
        return "Hello world";
    }

    public List<TodoResponseDTO> getAllTodo(String username){
        return todoMapper.toResponseList(todoRepository.findAllByUserUsername(username));
    }

    public TodoResponseDTO getTodoById(Long id, String username){
        return todoMapper.toResponse(todoRepository.findByIdAndUserUsername(id, username).orElseThrow(() -> new ResourceNotFoundException("Todo Not Found")));
    }

    public TodoResponseDTO addTodo(TodoRequestDTO todoRequestDTO, String username){
        User user = userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Todo todo = todoMapper.toEntity(todoRequestDTO);
        todo.setUser(user);
        return todoMapper.toResponse(todoRepository.save(todo));
    }

    public TodoResponseDTO putTodo(Long id, TodoRequestDTO todoRequestDTO, String username){
        Todo todo = todoRepository.findByIdAndUserUsername(id, username).orElseThrow(() -> new ResourceNotFoundException("Todo Not Found"));
        todo.setTitle(todoRequestDTO.title());
        todo.setDescription(todoRequestDTO.description());
        todo.setStatus(todoRequestDTO.status());
        todoRepository.save(todo);

        return todoMapper.toResponse(todo);
    }

    public void deleteTodo(Long id, String username){
        Todo todo = todoRepository.findByIdAndUserUsername(id, username).orElseThrow(() -> new ResourceNotFoundException("Todo Not Found"));
        todoRepository.delete(todo);
    }
}
