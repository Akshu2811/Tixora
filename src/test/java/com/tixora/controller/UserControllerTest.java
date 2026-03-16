package com.tixora.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tixora.dto.LoginRequestDTO;
import com.tixora.dto.PasswordRequestDTO;
import com.tixora.dto.UserRequestDTO;
import com.tixora.dto.UserResponseDTO;
import com.tixora.exception.InvalidCredentialsException;
import com.tixora.exception.UserNotFoundException;
import com.tixora.service.UserService;
import org.junit.jupiter.api.Test;
import com.tixora.config.SecurityConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testLoginUser_Success() throws Exception {
        LoginRequestDTO loginRequestDTO = new LoginRequestDTO("test@example.com", "password");
        UserResponseDTO userResponseDTO = new UserResponseDTO(1L, "Test User", "test@example.com", "GOLD");

        when(userService.loginUser(any(LoginRequestDTO.class))).thenReturn(userResponseDTO);

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Test User"))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.membershipLevel").value("GOLD"));
    }

    @Test
    public void testLoginUser_InvalidPassword() throws Exception {
        LoginRequestDTO loginRequestDTO = new LoginRequestDTO("test@example.com", "wrongpassword");

        when(userService.loginUser(any(LoginRequestDTO.class))).thenThrow(new InvalidCredentialsException("Invalid password"));

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequestDTO)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testLoginUser_UserNotFound() throws Exception {
        LoginRequestDTO loginRequestDTO = new LoginRequestDTO("nonexistent@example.com", "password");

        when(userService.loginUser(any(LoginRequestDTO.class))).thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequestDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    public void testGetUserById_Success() throws Exception {
        UserResponseDTO userResponseDTO = new UserResponseDTO(1L, "Test User", "test@example.com", "GOLD");

        when(userService.getUserById(1L)).thenReturn(userResponseDTO);

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Test User"))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.membershipLevel").value("GOLD"));
    }

    @Test
    @WithMockUser
    public void testGetUserById_NotFound() throws Exception {
        when(userService.getUserById(1L)).thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    public void testUpdateUser_Success() throws Exception {
        UserRequestDTO userRequestDTO = new UserRequestDTO();
        userRequestDTO.setName("Updated User");
        userRequestDTO.setEmail("test@example.com");
        userRequestDTO.setPassword("password123");
        UserResponseDTO userResponseDTO = new UserResponseDTO(1L, "Updated User", "test@example.com", "GOLD");

        when(userService.updateUser(eq(1L), any(UserRequestDTO.class))).thenReturn(userResponseDTO);

        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated User"));
    }

    @Test
    @WithMockUser
    public void testUpdateUser_NotFound() throws Exception {
        UserRequestDTO userRequestDTO = new UserRequestDTO();
        userRequestDTO.setName("Updated User");
        userRequestDTO.setEmail("test@example.com");
        userRequestDTO.setPassword("password123");

        when(userService.updateUser(eq(1L), any(UserRequestDTO.class))).thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequestDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    public void testUpdateUser_ValidationFailure() throws Exception {
        UserRequestDTO userRequestDTO = new UserRequestDTO();
        userRequestDTO.setName(""); // Blank name
        userRequestDTO.setEmail("test@example.com");
        userRequestDTO.setPassword("password");

        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequestDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    public void testDeleteUser_Success() throws Exception {
        doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    public void testDeleteUser_NotFound() throws Exception {
        doThrow(new UserNotFoundException("User not found")).when(userService).deleteUser(1L);

        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    public void testGetAllUsers() throws Exception {
        UserResponseDTO user1 = new UserResponseDTO(1L, "User 1", "user1@example.com", "GOLD");
        UserResponseDTO user2 = new UserResponseDTO(2L, "User 2", "user2@example.com", "SILVER");
        List<UserResponseDTO> users = Arrays.asList(user1, user2);

        when(userService.getAllUsers()).thenReturn(users);

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].name").value("User 1"))
                .andExpect(jsonPath("$[1].name").value("User 2"));
    }

    @Test
    @WithMockUser
    public void testUpdatePassword_Success() throws Exception {
        PasswordRequestDTO passwordRequestDTO = new PasswordRequestDTO("oldPassword", "newPassword");

        doNothing().when(userService).updatePassword(eq(1L), any(PasswordRequestDTO.class));

        mockMvc.perform(put("/users/1/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(passwordRequestDTO)))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    public void testUpdatePassword_InvalidOldPassword() throws Exception {
        PasswordRequestDTO passwordRequestDTO = new PasswordRequestDTO("wrongOldPassword", "newPassword");

        doThrow(new InvalidCredentialsException("Invalid old password")).when(userService).updatePassword(eq(1L), any(PasswordRequestDTO.class));

        mockMvc.perform(put("/users/1/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(passwordRequestDTO)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    public void testUpdatePassword_UserNotFound() throws Exception {
        PasswordRequestDTO passwordRequestDTO = new PasswordRequestDTO("oldPassword", "newPassword");

        doThrow(new UserNotFoundException("User not found")).when(userService).updatePassword(eq(1L), any(PasswordRequestDTO.class));

        mockMvc.perform(put("/users/1/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(passwordRequestDTO)))
                .andExpect(status().isNotFound());
    }
}
