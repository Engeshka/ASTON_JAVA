package com.example.user_service.controller;

import com.example.user_service.dto.CreateUser;
import com.example.user_service.dto.UpdateUser;
import com.example.user_service.dto.User_DTO;
import com.example.user_service.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(final UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<User_DTO>> getAll() {
        List<User_DTO> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<User_DTO> getById(@PathVariable String id) {
        if (id == null || id.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        User_DTO user = userService.getUserById(id);
        return (user != null) ? ResponseEntity.ok(user) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<User_DTO> create(@RequestBody CreateUser request) {
        try {
            User_DTO created = userService.createUser(request);
            URI location = (created != null && created.getId() != null)
                    ? URI.create("/api/users/" + created.getId())
                    : null;
            return (location != null)
                    ? ResponseEntity.created(location).body(created)
                    : ResponseEntity.ok(created);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<User_DTO> update(@PathVariable String id, @RequestBody UpdateUser request) {
        if (id == null || id.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        try {
            User_DTO updated = userService.updateUser(id, request);
            return (updated != null) ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        if (id == null || id.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/by-email")
    public ResponseEntity<User_DTO> getByEmail(@RequestParam String email) {
        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        User_DTO user = userService.getUserByEmail(email);
        return (user != null) ? ResponseEntity.ok(user) : ResponseEntity.notFound().build();
    }
}
