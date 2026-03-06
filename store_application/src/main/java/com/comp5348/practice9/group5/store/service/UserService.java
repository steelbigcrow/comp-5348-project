package com.comp5348.practice9.group5.store.service;

import com.comp5348.practice9.group5.store.dto.UserDTO;
import com.comp5348.practice9.group5.store.model.User;
import com.comp5348.practice9.group5.store.repository.UserRepository;
import com.comp5348.practice9.group5.store.util.ServiceResult;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /*
    register a new user
     */
    @Transactional
    public ServiceResult<UserDTO> registerUser(String firstName, String lastName, String email, String password) {
        if (userRepository.existsByEmail(email)) {
            return ServiceResult.failure("Email already exists");
        }
        User user = new User(firstName, lastName, email, passwordEncoder.encode(password));
        userRepository.save(user);

        return ServiceResult.success(new UserDTO(user));
    }

    /*
    login a user
     */
    @Transactional
    public ServiceResult<UserDTO> loginUser(String email, String password) {
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isEmpty()) {
            return ServiceResult.failure("User not found");
        }
        if (!passwordEncoder.matches(password, user.get().getPasswordHash())) {
            return ServiceResult.failure("Incorrect password");
        }

        return ServiceResult.success(new UserDTO(user.get()));
    }

    /*
    get user info
     */
    @Transactional
    public ServiceResult<UserDTO> getUserInfoById(Long id) {
        Optional<User> user = userRepository.findById(id);
        if (user.isEmpty()) {
            return ServiceResult.failure("User not found");
        }

        return ServiceResult.success(new UserDTO(user.get()));
    }

    /*
    update user info
     */
    @Transactional
    public ServiceResult<UserDTO> updateUser(Long id, String newFirstName, String newLastName, String newPassword) {
        Optional<User> userOptional = userRepository.findById(id);
        if (userOptional.isEmpty()) {
            return ServiceResult.failure("User not found");
        }

        User user = userOptional.get();
        user.setFirstName(newFirstName);
        user.setLastName(newLastName);
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return ServiceResult.success(new UserDTO(user));
    }
}
