package com.example.campusexpress.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FaqEntryResponse {

    private String id;
    private String question;
    private String answer;
    private String createdAt;
}
