package com.codewithmosh.store.controllers;

import com.codewithmosh.store.dtos.*;
import com.codewithmosh.store.entities.User;
import com.codewithmosh.store.mappers.UserMapper;
import com.codewithmosh.store.repositories.UserRepository;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RestController
@AllArgsConstructor
@RequestMapping("/users")
public class UserController {
    public UserMapper userMapper;
    public UserRepository userRepository;

    @GetMapping
    public Iterable<UserDto> getAllUsers(
            @RequestParam(required = false, defaultValue = "", name="sort") String sortBy
    ) {
        if(!Set.of("name","email").contains(sortBy))
            sortBy = "name"; //have a fallback sortBy

        return userRepository.findAll(Sort.by(sortBy).descending()).stream().map(userMapper::toDot).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id){
        var user = userRepository.findById(id).orElse(null);

        if(user == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(userMapper.toDot(user));
    }

    @PostMapping
    public ResponseEntity<?> registerUser(
            @Valid @RequestBody RegisterUserDto data,
            UriComponentsBuilder uriBuilder
    ) {
        // 1. validate business rules
        if(userRepository.existsByEmail(data.getEmail())){
            return ResponseEntity.badRequest().body(
                    Map.of("email","Email is already registered")
            );
        }
        // 2. the rest
        var user = userMapper.toEntity(data);
        userRepository.save(user);
        var userDto = userMapper.toDot(user);
        var uri = uriBuilder.path("/users/{id}").buildAndExpand(userDto.getId()).toUri();

        System.out.println("USER DOT: "+userMapper.toDot(user));
        return ResponseEntity.created(uri).body(userDto);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<UserDto> updateUser(
            @PathVariable(name="id") Long id,
            @RequestBody UpdateUserDto data
    ){
        var user =  userRepository.findById(id).orElse(null);

        if(user == null) {
            return ResponseEntity.notFound().build();
        }

        userMapper.update(data, user);
        userRepository.save(user);
        return ResponseEntity.ok(userMapper.toDot(user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id
    ){
        var user = userRepository
                .findById(id).orElse(null);
        if(user == null) {
            return ResponseEntity.notFound().build();
        }
        userRepository.delete(user);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/change-password")
    public ResponseEntity<UserDto> changePassword(
            @PathVariable(name="id") Long id,
            @RequestBody UserChangePasswordDto data
            ) {
        var user = userRepository.findById(id).orElse(null);
        if(user == null) {
            return ResponseEntity.notFound().build();
        }

        if(!user.getPassword().equals(data.getOldPassword())) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        user.setPassword(data.getNewPassword());
        userRepository.save(user);
        return ResponseEntity.ok(userMapper.toDot(user));
    }


}
