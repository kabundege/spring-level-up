package com.codewithmosh.store.controllers;

import com.codewithmosh.store.config.JwtConfig;
import com.codewithmosh.store.dtos.JWTResponseDot;
import com.codewithmosh.store.dtos.LoginUserDto;
import com.codewithmosh.store.dtos.RegisterUserDto;
import com.codewithmosh.store.entities.Role;
import com.codewithmosh.store.mappers.UserMapper;
import com.codewithmosh.store.repositories.UserRepository;
import com.codewithmosh.store.services.JwtService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@AllArgsConstructor
@RestController
@RequestMapping("/auth")
public class AuthController {
    private final JwtService jwtService;
    public UserMapper userMapper;
    public UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private AuthenticationManager authenticationManager;
    private final JwtConfig jwtConfig;

    @PostMapping("/register")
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
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.USER);
        userRepository.save(user);
        var userDto = userMapper.toDot(user);
        var uri = uriBuilder.path("/users/{id}").buildAndExpand(userDto.getId()).toUri();

        System.out.println("USER DOT: "+userMapper.toDot(user));
        return ResponseEntity.created(uri).body(userDto);
    }

    @PostMapping("/login")
    public ResponseEntity<JWTResponseDot> login(
            @Valid @RequestBody LoginUserDto request,
            HttpServletResponse response
    ){
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        var user = userRepository.findByEmail(request.getEmail()).orElse(null);
        assert user != null;
        var accessToken = jwtService.generateAccessToken(user);
        var refreshToken = jwtService.generateRefreshToken(user);
        // 3. success
        var cookie = new Cookie(
                "refreshToken", refreshToken.toString()
        );
        cookie.setHttpOnly(true);
        cookie.setPath("/auth/refresh");
        cookie.setMaxAge(Math.toIntExact(jwtConfig.getRefreshTokenExpiration())); //7d
        cookie.setSecure(true);
        response.addCookie(cookie);
        return ResponseEntity.ok(new JWTResponseDot(accessToken.toString()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<JWTResponseDot> refresh(
            @CookieValue(value = "refreshToken") String refreshToken
    ){
        var jwt = jwtService.parseToken(refreshToken);
        if(jwt == null || jwt.isExpired()){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        var userId = jwt.getUserId();
        var user = userRepository.findById(userId).orElse(null);
        var accessToken = jwtService.generateAccessToken(user);

        return ResponseEntity.ok(new JWTResponseDot(accessToken.toString()));

    }

    @PostMapping("/validate")
    public boolean validate(
            @RequestHeader("Authorization") String authHeader
    ) {
        System.out.println("Validate Called");
        var token = authHeader.replace("Bearer ", "");
        var jwt = jwtService.parseToken(token);
        return jwt != null && !jwt.isExpired();
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(){
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        assert authentication != null;

        var userId = (Long) authentication.getPrincipal();
        assert userId != null;
        var user = userRepository.findById(userId).orElse(null);

        if(user == null){
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(userMapper.toDot(user));
    }

    @GetMapping("/lgout")
    public ResponseEntity<?> logout(){
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        assert authentication != null;
        return ResponseEntity.ok().build();
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Void> handleBadCredentialsException() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}
