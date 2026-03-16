package com.tixora.controller;

import com.tixora.dto.UserResponseDTO;
import com.tixora.model.User;
import com.tixora.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class UserControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private JavaMailSender mailSender;

    @Test
    public void testAccessSecuredEndpointUnauthenticated() throws Exception {
        mockMvc.perform(get("/users/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "testuser", password = "password", roles = "USER")
    public void testAccessSecuredEndpointAuthenticated() throws Exception {
        UserResponseDTO userResponseDTO = new UserResponseDTO(1L, "testuser", "test@test.com", "GOLD");
        when(userService.getUserById(1L)).thenReturn(userResponseDTO);

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk());
    }

    @Test
    public void testAccessPublicEndpoint() throws Exception {
        mockMvc.perform(post("/users/register")
                        .contentType("application/json")
                        .content("{\"name\":\"newuser\",\"email\":\"new@test.com\",\"password\":\"password123\"}"))
                .andExpect(status().isCreated());
    }
}
