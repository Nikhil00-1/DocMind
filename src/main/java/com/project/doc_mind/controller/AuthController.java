package com.project.doc_mind.controller;

import com.project.doc_mind.Service.CustomUserDetail;
import com.project.doc_mind.Service.JwtService;
import com.project.doc_mind.Service.UserService;
import com.project.doc_mind.dto.LoginRequest;
import com.project.doc_mind.dto.LoginResponse;
import com.project.doc_mind.dto.RegisterUserRequest;
import com.project.doc_mind.dto.UserDto;
import com.project.doc_mind.entity.User;
import com.project.doc_mind.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest loginRequest
    ){
        Authentication authentication=new UsernamePasswordAuthenticationToken(
                loginRequest.username(),
                loginRequest.password()
        );

        Authentication authenticated=authenticationManager.authenticate(authentication);

        User user=userRepository.findByUsername(loginRequest.username()).orElseThrow(()->new RuntimeException("User not Found"));

        String token=jwtService.generateToken(new CustomUserDetail(user));

        var reponse=new LoginResponse(token, new UserDto(user.getId(), user.getUsername(), user.getEmail(), user.getRole()));
        return ResponseEntity.ok(reponse);
    }

    @PostMapping("/register")
    public ResponseEntity<UserDto> register(
            @Valid @RequestBody RegisterUserRequest registerUserRequest){

        UserDto userDto=userService.registerUser(registerUserRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(userDto);
    }
}
