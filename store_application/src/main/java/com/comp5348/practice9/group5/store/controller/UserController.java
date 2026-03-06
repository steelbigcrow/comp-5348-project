package com.comp5348.practice9.group5.store.controller;

import com.comp5348.practice9.group5.store.dto.UserDTO;
import com.comp5348.practice9.group5.store.security.AuthenticatedUserPrincipal;
import com.comp5348.practice9.group5.store.service.UserService;
import com.comp5348.practice9.group5.store.util.ServiceResult;
import com.comp5348.practice9.group5.store.util.ValidationUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin(origins = "${app.cors.allowed-origin:https://localhost:3000}")
@RequestMapping("/store/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterUserRequest request) {
        if (request.firstName == null || request.firstName.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "First name cannot be empty"));
        }
        if (request.lastName == null || request.lastName.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Last name cannot be empty"));
        }
        if (!ValidationUtils.isValidEmail(request.email)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Invalid email format"));
        }
        if (!ValidationUtils.isValidPassword(request.password)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Invalid password format"));
        }

        ServiceResult<UserDTO> result = userService.registerUser(request.firstName, request.lastName, request.email, request.password);
        if (!result.isSuccess()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", result.getErrorMessage()));
        }
        return ResponseEntity.ok(result.getData());
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginUserRequest request) {
        if (!ValidationUtils.isValidEmail(request.email)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Invalid email format"));
        }
        if (request.password == null || request.password.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Invalid password format"));
        }

        ServiceResult<UserDTO> result = userService.loginUser(request.email, request.password);
        if (!result.isSuccess()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", result.getErrorMessage()));
        }
        return ResponseEntity.ok(result.getData());
    }

    @GetMapping("/{userId}/info")
    public ResponseEntity<?> getUserInfo(@PathVariable Long userId, @AuthenticationPrincipal AuthenticatedUserPrincipal principal) {
        if (principal == null || principal.userId() != userId) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Forbidden"));
        }
        ServiceResult<UserDTO> result = userService.getUserInfoById(userId);
        if (!result.isSuccess()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", result.getErrorMessage()));
        }
        return ResponseEntity.ok(result.getData());
    }

    @PutMapping("/{userId}/info/update")
    public ResponseEntity<?> updateUserInfo(@PathVariable Long userId,
                                            @AuthenticationPrincipal AuthenticatedUserPrincipal principal,
                                            @RequestBody UpdateUserInfoRequest request) {
        if (principal == null || principal.userId() != userId) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Forbidden"));
        }
        if (request.firstName == null || request.firstName.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "First name cannot be empty"));
        }
        if (request.lastName == null || request.lastName.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Last name cannot be empty"));
        }
        if (!ValidationUtils.isValidPassword(request.password)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Invalid password format"));
        }

        ServiceResult<UserDTO> result = userService.updateUser(userId, request.firstName, request.lastName, request.password);
        if (!result.isSuccess()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", result.getErrorMessage()));
        }
        return ResponseEntity.ok(result.getData());
    }

    public static class RegisterUserRequest {
        public String firstName;
        public String lastName;
        public String email;
        public String password;
    }

    public static class LoginUserRequest {
        public String email;
        public String password;
    }

    public static class UpdateUserInfoRequest {
        public String firstName;
        public String lastName;
        public String password;
    }
}

