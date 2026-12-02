package com.example.My_Todo_App.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.My_Todo_App.dto.TodoRequestDTO;
import com.example.My_Todo_App.dto.TodoResponseDTO;
import com.example.My_Todo_App.exception.ResourceNotFoundException;
import com.example.My_Todo_App.mapper.TodoMapper;
import com.example.My_Todo_App.model.Todo;
import com.example.My_Todo_App.model.User;
import com.example.My_Todo_App.repository.TodoRepository;
import com.example.My_Todo_App.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class TodoServiceTest {
    @Mock
    private TodoRepository todoRepository;

    @Mock
    private TodoMapper todoMapper;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    TodoService todoService;

    @Test
    void getTodoById_whenNotFound_throwsException() {
        when(todoRepository.findByIdAndUserUsername(1L, "jake")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> todoService.getTodoById(1L, "jake"));
    }
    @Test
    void getTodoById_whenFound_returnsDto() {
        Todo todo = new Todo();
        TodoResponseDTO responseDTO = new TodoResponseDTO(1L, "title", "description", false);
        
        when(todoRepository.findByIdAndUserUsername(1L, "jake")).thenReturn(Optional.of(todo));
        when(todoMapper.toResponse(todo)).thenReturn(responseDTO);

        TodoResponseDTO newResponseDTO = todoService.getTodoById(1L, "jake");
        assertEquals(responseDTO, newResponseDTO);
    }

    @Test
    void addTodo_whenUserExists_savesTodoWithUser() {
        User user = new User();
        Todo todo = new Todo();
        TodoRequestDTO todoRequestDTO = new TodoRequestDTO("title", "description", false);
        TodoResponseDTO todoResponseDTO = new TodoResponseDTO(1L, "title", "description", false);

        when(userRepository.findByUsername("jake")).thenReturn(Optional.of(user));
        when(todoMapper.toEntity(todoRequestDTO)).thenReturn(todo);
        when(todoRepository.save(todo)).thenReturn(todo);
        when(todoMapper.toResponse(todo)).thenReturn(todoResponseDTO);

        TodoResponseDTO actualResponseDTO = todoService.addTodo(todoRequestDTO, "jake");

        assertEquals(todoResponseDTO, actualResponseDTO);
        verify(todoRepository, times(1)).save(todo);
        assertEquals(user, todo.getUser());
    }

    @Test
    void addTodo_whenUserNotFound_throwsException() {
        when(userRepository.findByUsername("jake")).thenReturn(Optional.empty());
        TodoRequestDTO todoRequestDTO = new TodoRequestDTO("title", "description", false);
        assertThrows(ResourceNotFoundException.class, () -> todoService.addTodo(todoRequestDTO, "jake"));
        verify(todoRepository, never()).save(any());
    }
}
