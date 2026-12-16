package com.project.doc_mind.dto;

import com.project.doc_mind.entity.Role;

public record RegisterUserRequest(
        String username,
        String email,
        String password
) {

}
