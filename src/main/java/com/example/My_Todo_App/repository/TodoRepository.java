package com.example.My_Todo_App.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.My_Todo_App.model.Todo;

public interface TodoRepository extends JpaRepository<Todo, Long>{
    List<Todo> findAllByUserUsername(String username);

    Optional<Todo> findByIdAndUserUsername(Long id, String username);
}
