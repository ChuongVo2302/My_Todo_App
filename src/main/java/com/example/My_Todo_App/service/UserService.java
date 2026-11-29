package com.example.My_Todo_App.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.My_Todo_App.dto.LoginRequestDTO;
import com.example.My_Todo_App.dto.RegisterRequestDTO;
import com.example.My_Todo_App.dto.UserResponseDTO;
import com.example.My_Todo_App.exception.UsernameAlreadyExistsException;
import com.example.My_Todo_App.model.User;
import com.example.My_Todo_App.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponseDTO register(RegisterRequestDTO registerRequestDTO){
        if(userRepository.existsByUsername(registerRequestDTO.username())){
            throw new UsernameAlreadyExistsException("Username already taken");
        }
        User user = new User();
        user.setUsername(registerRequestDTO.username());
        user.setPassword(passwordEncoder.encode(registerRequestDTO.password()));

        User result = userRepository.save(user);

        return toResponse(result);
        
    }

    public String login(LoginRequestDTO loginRequestDTO){
        User user = userRepository.findByUsername(loginRequestDTO.username()).orElseThrow(() -> new BadCredentialsException("Username not found"));
        if(!passwordEncoder.matches(loginRequestDTO.password(), user.getPassword())){
            throw new BadCredentialsException("Invalid Credential");
        }
        return "login success";
    }

    //No Mapper
    private UserResponseDTO toResponse(User user){
        return new UserResponseDTO(user.getId(), user.getUsername());
    }
}
