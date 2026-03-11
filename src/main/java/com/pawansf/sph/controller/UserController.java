package com.pawansf.sph.controller;

import com.pawansf.sph.dto.*;
import com.pawansf.sph.entity.User;
import com.pawansf.sph.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse> getCurrentUser(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        UserResponse response = userService.getCurrentUser(user);
        return ResponseEntity.ok(ApiResponse.success("Current user", response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createUser(Authentication authentication,
            @RequestBody CreateUserRequest request) {
        User user = (User) authentication.getPrincipal();
        UserResponse response = userService.createUser(user, request);
        return ResponseEntity.ok(ApiResponse.success("User created", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getUsers(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        List<UserResponse> responses = userService.getUsers(user);
        return ResponseEntity.ok(ApiResponse.success("Users list", responses));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getUser(Authentication authentication, @PathVariable Long id) {
        User user = (User) authentication.getPrincipal();
        UserResponse response = userService.getUser(user, id);
        return ResponseEntity.ok(ApiResponse.success("User details", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateUser(Authentication authentication,
            @PathVariable Long id,
            @RequestBody CreateUserRequest request) {
        User user = (User) authentication.getPrincipal();
        UserResponse response = userService.updateUser(user, id, request);
        return ResponseEntity.ok(ApiResponse.success("User updated", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteUser(Authentication authentication, @PathVariable Long id) {
        User user = (User) authentication.getPrincipal();
        userService.deleteUser(user, id);
        return ResponseEntity.ok(ApiResponse.success("User deleted"));
    }
}
