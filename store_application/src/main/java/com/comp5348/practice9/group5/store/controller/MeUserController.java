package com.comp5348.practice9.group5.store.controller;

import com.comp5348.practice9.group5.store.dto.UserDTO;
import com.comp5348.practice9.group5.store.security.AuthenticatedUserPrincipal;
import com.comp5348.practice9.group5.store.service.UserService;
import com.comp5348.practice9.group5.store.util.ServiceResult;
import com.comp5348.practice9.group5.store.util.ValidationUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@CrossOrigin(origins = "${app.cors.allowed-origin:https://localhost:3000}", allowCredentials = "true")
@RequestMapping("/store/me")
public class MeUserController {
    private final UserService userService;

    public MeUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/info")
    public ResponseEntity<?> getCurrentUserInfo(@AuthenticationPrincipal AuthenticatedUserPrincipal principal) {
        ServiceResult<UserDTO> result = userService.getUserInfoById(principal.userId());
        if (!result.isSuccess()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", result.getErrorMessage()));
        }
        return ResponseEntity.ok(result.getData());
    }

    @PutMapping("/info")
    public ResponseEntity<?> updateUserInfo(@AuthenticationPrincipal AuthenticatedUserPrincipal principal, @RequestBody UpdateUserInfoRequest request) {
        if (request.firstName == null || request.firstName.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "First name cannot be empty"));
        }
        if (request.lastName == null || request.lastName.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Last name cannot be empty"));
        }
        if (!ValidationUtils.isValidPassword(request.password)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Invalid password format"));
        }

        ServiceResult<UserDTO> result = userService.updateUser(principal.userId(), request.firstName, request.lastName, request.password);
        if (!result.isSuccess()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", result.getErrorMessage()));
        }
        return ResponseEntity.ok(result.getData());
    }

    public static class UpdateUserInfoRequest {
        public String firstName;
        public String lastName;
        public String password;
    }
}
