package com.example.campusexpress.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserResponse {

    private String id;
    private String username;
    private String email;
    private String status;
    private String createdAt;
}
