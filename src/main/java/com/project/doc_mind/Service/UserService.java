package com.project.doc_mind.Service;

import com.project.doc_mind.dto.RegisterUserRequest;
import com.project.doc_mind.dto.UserDto;
import com.project.doc_mind.entity.Role;
import com.project.doc_mind.entity.User;
import com.project.doc_mind.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;


    public UserDto registerUser(@Valid RegisterUserRequest registerUserRequest) {

        if(registerUserRequest.username().isBlank()){
            throw new IllegalArgumentException("Username can not be blank");
        }

        if(userRepository.existsByUsername(registerUserRequest.username())){
            throw new IllegalArgumentException("Username already exists");
        }

        if(registerUserRequest.email().isBlank()){
            throw new IllegalArgumentException("Email can not be blank");
        }

        if(userRepository.existsByEmail(registerUserRequest.email())){
            throw new IllegalArgumentException("Email already exists");
        }

        User user=new User();

        user.setUsername(registerUserRequest.username());
        user.setEmail(registerUserRequest.email());
        user.setPassword(passwordEncoder.encode(registerUserRequest.password()));
        user.setRole(Role.USER);

        User savedUser=userRepository.save(user);

        return new UserDto(savedUser.getId(), savedUser.getUsername(), savedUser.getEmail(), savedUser.getRole());
    }
}
