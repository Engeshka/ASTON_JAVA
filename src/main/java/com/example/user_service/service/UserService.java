package com.example.user_service.service;

import com.example.user_service.dto.CreateUser;
import com.example.user_service.dto.UpdateUser;
import com.example.user_service.dto.User_DTO;
import com.example.user_service.model.User;
import com.example.user_service.repository.UserRepo;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService implements com.example.user_service.service.Service {

    private final UserRepo repo;

    public UserService(UserRepo repo) {
        this.repo = repo;
    }

    @Override
    public List<User_DTO> getAllUsers() {
        return repo.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public User_DTO getUserById(String id) {
        long lid = parseId(id);
        return repo.findById(lid).map(this::toDto).orElse(null);
    }

    @Override
    public User_DTO createUser(CreateUser req) {
        User u = new User(req.getName(), req.getEmail(), req.getAge());
        User saved = repo.save(u);
        return toDto(saved);
    }

    @Override
    public User_DTO updateUser(String id, UpdateUser req) {
        long lid = parseId(id);
        User u = repo.findById(lid).orElse(null);
        if (u == null) return null;

        if (req.getName() != null && !req.getName().isBlank()) u.setName(req.getName());
        if (req.getEmail() != null && !req.getEmail().isBlank()) u.setEmail(req.getEmail());
        if (req.getAge() != null) u.setAge(req.getAge());

        return toDto(repo.save(u));
    }

    @Override
    public void deleteUser(String id) {
        long lid = parseId(id);
        if (repo.existsById(lid)) {
            repo.deleteById(lid);
        }
    }
    @Override
    public User_DTO getUserByEmail(String email) {
        return repo.findByEmail(email)
                .map(this::toDto)
                .orElse(null);
    }

    private long parseId(String id) {
        try {
            return Long.parseLong(id);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Неверный формат id: " + id);
        }
    }

    private User_DTO toDto(User u) {
        return new User_DTO(
                u.getId(),
                u.getName(),
                u.getEmail(),
                u.getAge()
        );
    }
}
