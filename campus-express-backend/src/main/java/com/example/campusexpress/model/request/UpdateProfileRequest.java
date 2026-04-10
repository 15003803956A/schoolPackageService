package com.example.campusexpress.model.request;

import lombok.Data;

@Data
public class UpdateProfileRequest {

    private String username;
    private String email;
    private String password;
}
