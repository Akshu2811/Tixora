package com.tixora.service;

import com.tixora.dto.LoginRequestDTO;
import com.tixora.dto.UserRequestDTO;
import com.tixora.dto.UserResponseDTO;
import com.tixora.exception.InvalidCredentialsException;
import com.tixora.exception.UserNotFoundException;
import com.tixora.model.User;
import com.tixora.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testLoginUser_Success() {
        LoginRequestDTO loginRequestDTO = new LoginRequestDTO("test@example.com", "password");
        User user = new User();
        user.setId(1L);
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setPassword("hashedPassword");
        user.setMembershipLevel("GOLD");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "hashedPassword")).thenReturn(true);

        UserResponseDTO userResponseDTO = userService.loginUser(loginRequestDTO);

        assertNotNull(userResponseDTO);
        assertEquals(user.getId(), userResponseDTO.getId());
        assertEquals(user.getName(), userResponseDTO.getName());
        assertEquals(user.getEmail(), userResponseDTO.getEmail());
        assertEquals(user.getMembershipLevel(), userResponseDTO.getMembershipLevel());
    }

    @Test
    public void testLoginUser_InvalidPassword() {
        LoginRequestDTO loginRequestDTO = new LoginRequestDTO("test@example.com", "wrongpassword");
        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("hashedPassword");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongpassword", "hashedPassword")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> {
            userService.loginUser(loginRequestDTO);
        });
    }

    @Test
    public void testLoginUser_UserNotFound() {
        LoginRequestDTO loginRequestDTO = new LoginRequestDTO("nonexistent@example.com", "password");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            userService.loginUser(loginRequestDTO);
        });
    }

    @Test
    public void testGetUserById_Success() {
        User user = new User();
        user.setId(1L);
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setMembershipLevel("GOLD");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponseDTO userResponseDTO = userService.getUserById(1L);

        assertNotNull(userResponseDTO);
        assertEquals(user.getId(), userResponseDTO.getId());
        assertEquals(user.getName(), userResponseDTO.getName());
        assertEquals(user.getEmail(), userResponseDTO.getEmail());
        assertEquals(user.getMembershipLevel(), userResponseDTO.getMembershipLevel());
    }

    @Test
    public void testGetUserById_NotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            userService.getUserById(1L);
        });
    }

    @Test
    public void testUpdateUser_Success() {
        UserRequestDTO userRequestDTO = new UserRequestDTO();
        userRequestDTO.setName("Updated User");

        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setName("Test User");
        existingUser.setEmail("test@example.com");
        existingUser.setMembershipLevel("GOLD");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponseDTO updatedUser = userService.updateUser(1L, userRequestDTO);

        assertNotNull(updatedUser);
        assertEquals("Updated User", updatedUser.getName());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    public void testUpdateUser_NotFound() {
        UserRequestDTO userRequestDTO = new UserRequestDTO();
        userRequestDTO.setName("Updated User");

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            userService.updateUser(1L, userRequestDTO);
        });
    }

    @Test
    public void testDeleteUser_Success() {
        User user = new User();
        user.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.deleteUser(1L);

        verify(userRepository, times(1)).delete(user);
    }

    @Test
    public void testDeleteUser_NotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            userService.deleteUser(1L);
        });
    }

    @Test
    public void testGetAllUsers() {
        User user1 = new User();
        user1.setId(1L);
        user1.setName("Test User 1");
        user1.setEmail("test1@example.com");
        user1.setMembershipLevel("GOLD");

        User user2 = new User();
        user2.setId(2L);
        user2.setName("Test User 2");
        user2.setEmail("test2@example.com");
        user2.setMembershipLevel("SILVER");

        when(userRepository.findAll()).thenReturn(Arrays.asList(user1, user2));

        List<UserResponseDTO> users = userService.getAllUsers();

        assertEquals(2, users.size());
        assertEquals("Test User 1", users.get(0).getName());
        assertEquals("Test User 2", users.get(1).getName());
    }
}
