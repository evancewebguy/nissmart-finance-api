package com.akellosoftwares.nissmart_finance_api.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.akellosoftwares.nissmart_finance_api.service.UserService;
import com.akellosoftwares.nissmart_finance_api.dto.CreateUserRequest;
import com.akellosoftwares.nissmart_finance_api.dto.UserDetailsDto;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * POST /users
     * Create a new user.
     */
    @PostMapping
    public ResponseEntity<UserDetailsDto> createUser(@Valid @RequestBody CreateUserRequest request) {
        UserDetailsDto createdUserDto = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUserDto);
    }


    /**
     *  GET /users/{id}
     *  Retrieve user details by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserDetailsDto> getUserById(@PathVariable UUID id) {
        UserDetailsDto userDetails = userService.getUserDetails(id);
        return ResponseEntity.ok(userDetails);
    }

    /**
     * GET /users
     * Retrieve all users.
     */
    @GetMapping
    public ResponseEntity<List<UserDetailsDto>> listUsers() {
        List<UserDetailsDto> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }



}