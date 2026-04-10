package com.example.campusexpress.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthSessionResponse {

    private String token;
    private UserResponse user;
}
