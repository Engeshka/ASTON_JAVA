package com.example.user_service.service;


import com.example.user_service.dto.CreateUser;
import com.example.user_service.dto.UpdateUser;
import com.example.user_service.dto.User_DTO;

import java.util.List;

public interface Service {
    List<User_DTO> getAllUsers();
    User_DTO getUserById(String id);
    User_DTO createUser(CreateUser req);
    User_DTO updateUser(String id, UpdateUser req);
    void deleteUser(String id);
    User_DTO getUserByEmail(String email);
}
