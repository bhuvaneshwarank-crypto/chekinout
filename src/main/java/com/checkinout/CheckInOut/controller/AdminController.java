package com.checkinout.CheckInOut.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.checkinout.CheckInOut.model.User;
import com.checkinout.CheckInOut.repository.UserRepository;
import com.checkinout.CheckInOut.dto.DeleteUserRequest;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    @GetMapping("/users/{empId}")
    public ResponseEntity<?> getUserByEmpId(@PathVariable String empId) {
        java.util.Optional<User> userOptional = userRepository.findByEmpId(empId);
        if (!userOptional.isPresent()) {
            return ResponseEntity.badRequest().body("Error: User not found!");
        }
        return ResponseEntity.ok(userOptional.get());
    }

    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestBody User userRequest) {
        if (userRepository.existsByEmailId(userRequest.getEmailId())) {
            return ResponseEntity.badRequest().body("Error: Email is already in use!");
        }

        // Create new user's account
        User user = new User();
        user.setEmailId(userRequest.getEmailId());
        user.setPassword(userRequest.getPassword());
        user.setName(userRequest.getName());
        user.setEmpId(userRequest.getEmpId());

        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully!");
    }

    @DeleteMapping("/users")
    public ResponseEntity<?> deleteUser(@RequestBody DeleteUserRequest request) {
        if (request.getEmpId() == null || request.getName() == null) {
            return ResponseEntity.badRequest().body("Error: empId and name are required!");
        }

        java.util.Optional<User> userOptional = userRepository.findByEmpId(request.getEmpId());
        if (!userOptional.isPresent()) {
            return ResponseEntity.badRequest().body("Error: User not found!");
        }

        User user = userOptional.get();
        if (user.getName() == null || !user.getName().equals(request.getName())) {
            return ResponseEntity.badRequest().body("Error: User name does not match!");
        }

        userRepository.delete(user);
        
        return ResponseEntity.ok("User deleted successfully!");
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody com.checkinout.CheckInOut.dto.ChangePasswordRequest request) {
        if (request.getEmpId() == null || request.getName() == null || request.getNewPassword() == null || request.getNewPassword().isEmpty()) {
            return ResponseEntity.badRequest().body("Error: Missing required fields!");
        }

        java.util.Optional<User> userOptional = userRepository.findByEmpId(request.getEmpId());
        if (!userOptional.isPresent()) {
            return ResponseEntity.badRequest().body("Error: User not found!");
        }

        User user = userOptional.get();
        if (user.getName() == null || !user.getName().equals(request.getName())) {
            return ResponseEntity.badRequest().body("Error: User name does not match!");
        }

        user.setPassword(request.getNewPassword());
        userRepository.save(user);

        return ResponseEntity.ok("Password updated successfully!");
    }
}
