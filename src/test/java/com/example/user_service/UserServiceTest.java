package com.example.user_service;

import com.example.user_service.controller.UserController;
import com.example.user_service.dto.CreateUser;
import com.example.user_service.dto.UpdateUser;
import com.example.user_service.dto.User_DTO;
import com.example.user_service.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserServiceTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    UserService userService;

    @Test
    @DisplayName("GET /api/users список пользователей")
    void getAll_ok() throws Exception {
        var u1 = new User_DTO("1","Марк","mark@mail.ru",23);
        var u2 = new User_DTO("2","Ян","yan@mail.ru",25);
        Mockito.when(userService.getAllUsers()).thenReturn(List.of(u1, u2));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value("1"))
                .andExpect(jsonPath("$[1].email").value("yan@mail.ru"));
    }


    @Test
    @DisplayName("GET /api/users/{id} пользователь по id, если найден")
    void getById_found() throws Exception {
        var u = new User_DTO("1","Марк","mark@mail.ru",23);
        Mockito.when(userService.getUserById("1")).thenReturn(u);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Марк"));
    }

    @Test
    @DisplayName("GET /api/users/{id}  если не найден пользователь по ID")
    void getById_notFound() throws Exception {
        Mockito.when(userService.getUserById("999")).thenReturn(null);

        mockMvc.perform(get("/api/users/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/users/{id}  если пустой id")
    void getById_badRequest_blank() throws Exception {
        mockMvc.perform(get("/api/users/ "))
                .andExpect(status().isBadRequest());
    }


    @Test
    @DisplayName("GET /api/users/by-email  если найден пользователь по почте")
    void getByEmail_found() throws Exception {
        var u = new User_DTO("2","Ян","yan@mail.ru",25);
        Mockito.when(userService.getUserByEmail("yan@mail.ru")).thenReturn(u);

        mockMvc.perform(get("/api/users/by-email").param("email","yan@mail.ru"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("2"));
    }

    @Test
    @DisplayName("GET /api/users/by-email  если не найден")
    void getByEmail_notFound() throws Exception {
        Mockito.when(userService.getUserByEmail("no@gmail.com")).thenReturn(null);

        mockMvc.perform(get("/api/users/by-email").param("email","no@gmail.com"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/users создание нового пользователя")
    void create_ok() throws Exception {
        var req = new CreateUser("Катерина","kate@gmail.com",30);
        var resp = new User_DTO("1","Катерина","kate@gmail.com",30);
        Mockito.when(userService.createUser(any(CreateUser.class))).thenReturn(resp);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/users/1"))
                .andExpect(jsonPath("$.id").value("1"));
    }

    @Test
    @DisplayName("POST /api/users  при некорректных данных")
    void create_badRequest() throws Exception {
        var req = new CreateUser("", "", -1);
        Mockito.when(userService.createUser(any(CreateUser.class)))
                .thenThrow(new IllegalArgumentException("bad"));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }


    @Test
    @DisplayName("PUT /api/users/{id} обновление данных о пользователях")
    void update_ok() throws Exception {
        var req = new UpdateUser("Катерина","kate@gmail.com",31);
        var resp = new User_DTO("1","Катерина","kate@gmail.com",31);
        Mockito.when(userService.updateUser(eq("1"), any(UpdateUser.class))).thenReturn(resp);

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Катерина"));
    }


    @Test
    @DisplayName("DELETE /api/users/{id} удаление")
    void delete_noContent() throws Exception {
        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());
        Mockito.verify(userService).deleteUser("1");
    }

    @Test
    @DisplayName("DELETE /api/users/{id} удаление при пустом id")
    void delete_badRequest_blankId() throws Exception {
        mockMvc.perform(delete("/api/users/ "))
                .andExpect(status().isBadRequest());
    }
}
