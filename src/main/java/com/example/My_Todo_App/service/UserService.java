package com.example.My_Todo_App.service;

import java.util.List;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.My_Todo_App.dto.LoginRequestDTO;
import com.example.My_Todo_App.dto.LoginResponseDTO;
import com.example.My_Todo_App.dto.RegisterRequestDTO;
import com.example.My_Todo_App.dto.UserResponseDTO;
import com.example.My_Todo_App.exception.UsernameAlreadyExistsException;
import com.example.My_Todo_App.mapper.UserMapper;
import com.example.My_Todo_App.model.Role;
import com.example.My_Todo_App.model.User;
import com.example.My_Todo_App.repository.UserRepository;
import com.example.My_Todo_App.security.JwtService;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, UserMapper userMapper, JwtService jwtService){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
    }

    public UserResponseDTO register(RegisterRequestDTO registerRequestDTO){
        if(userRepository.existsByUsername(registerRequestDTO.username())){
            throw new UsernameAlreadyExistsException("Username already taken");
        }
        User user = new User();
        user.setUsername(registerRequestDTO.username());
        user.setPassword(passwordEncoder.encode(registerRequestDTO.password()));
        user.setRole(Role.USER);

        User result = userRepository.save(user);

        return userMapper.toResponse(result);
        
    }

    public LoginResponseDTO login(LoginRequestDTO loginRequestDTO){
        User user = userRepository.findByUsername(loginRequestDTO.username()).orElseThrow(() -> new BadCredentialsException("Invalid Credential"));
        if(!passwordEncoder.matches(loginRequestDTO.password(), user.getPassword())){
            throw new BadCredentialsException("Invalid Credential");
        }
        String token = jwtService.generateToken(user.getUsername());
        return new LoginResponseDTO(token);
    }

    public List<UserResponseDTO> getAllUser() {
        return userMapper.toResponseList(userRepository.findAll());
    }
}
