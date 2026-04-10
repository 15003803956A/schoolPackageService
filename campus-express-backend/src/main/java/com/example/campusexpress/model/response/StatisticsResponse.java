package com.example.campusexpress.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StatisticsResponse {

    private int totalTasks;
    private int openTasks;
    private int claimedTasks;
    private int completedTasks;
    private int totalUsers;
    private int activeUsers;
    private int disabledUsers;
}
