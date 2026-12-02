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
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.My_Todo_App.dto.LoginRequestDTO;
import com.example.My_Todo_App.dto.LoginResponseDTO;
import com.example.My_Todo_App.dto.RegisterRequestDTO;
import com.example.My_Todo_App.exception.UsernameAlreadyExistsException;
import com.example.My_Todo_App.mapper.UserMapper;
import com.example.My_Todo_App.model.Role;
import com.example.My_Todo_App.model.User;
import com.example.My_Todo_App.repository.UserRepository;
import com.example.My_Todo_App.security.JwtService;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    UserService userService;

    @Test
    void register_whenUsernameTaken_throwsException() {
        RegisterRequestDTO registerRequestDTO = new RegisterRequestDTO("jake", "chuong123");
        when(userRepository.existsByUsername("jake")).thenReturn(true);
        assertThrows(UsernameAlreadyExistsException.class, () -> userService.register(registerRequestDTO));
        verify(userRepository, never()).save(any());
    }

    @Test
    void login_whenUserNotFound_throwsException() {
        LoginRequestDTO loginRequestDTO = new LoginRequestDTO("jake", "chuong123");
        when(userRepository.findByUsername("jake")).thenReturn(Optional.empty());
        assertThrows(BadCredentialsException.class, () -> userService.login(loginRequestDTO));
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void login_whenWrongPassword_throwsException() {
        User user = new User(1L, "jake", "hashedPassword", Role.USER);
        LoginRequestDTO loginRequestDTO = new LoginRequestDTO("jake", "wrongPassword");
        when(userRepository.findByUsername("jake")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(loginRequestDTO.password(), user.getPassword())).thenReturn(false);
        assertThrows(BadCredentialsException.class, () -> userService.login(loginRequestDTO));
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void login_whenCorrectPassword_returnsToken() {
        User user = new User(1L, "jake", "hashedPassword", Role.USER);
        LoginRequestDTO loginRequestDTO = new LoginRequestDTO("jake", "correctPassword");
        when(userRepository.findByUsername("jake")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(loginRequestDTO.password(), user.getPassword())).thenReturn(true);
        when(jwtService.generateToken("jake")).thenReturn("fake_token");

        LoginResponseDTO actuaLoginResponseDTO = userService.login(loginRequestDTO);
        assertEquals("fake_token", actuaLoginResponseDTO.token());
    }

    @Test
    void register_whenNewUser_savesEncodedPassword() {
        RegisterRequestDTO registerRequestDTO = new RegisterRequestDTO("jake", "rawPassword");
        when(userRepository.existsByUsername("jake"))
        .thenReturn(false);
        when(passwordEncoder.encode(registerRequestDTO.password())).thenReturn("hashedPassword");

        userService.register(registerRequestDTO);
        ArgumentCaptor<User> argumentCaptor = ArgumentCaptor.forClass(User.class);

        verify(userRepository, times(1)).save(argumentCaptor.capture());

        User savedUser = argumentCaptor.getValue();


        assertEquals(registerRequestDTO.username(), savedUser.getUsername());
        assertEquals("hashedPassword", savedUser.getPassword());
        assertEquals(Role.USER, savedUser.getRole());
        
    }
}
