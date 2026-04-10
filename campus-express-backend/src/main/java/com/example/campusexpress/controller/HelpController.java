package com.example.campusexpress.controller;

import com.example.campusexpress.common.ApiResponse;
import com.example.campusexpress.model.request.CreateFeedbackIssueRequest;
import com.example.campusexpress.model.request.ResolveFeedbackIssueRequest;
import com.example.campusexpress.model.response.FaqEntryResponse;
import com.example.campusexpress.model.response.FeedbackIssueResponse;
import com.example.campusexpress.model.response.ResolveFeedbackResultResponse;
import com.example.campusexpress.service.HelpService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class HelpController {

    private final HelpService helpService;

    public HelpController(HelpService helpService) {
        this.helpService = helpService;
    }

    @GetMapping("/api/faqs")
    public ApiResponse<List<FaqEntryResponse>> listFaqs() {
        return ApiResponse.success(helpService.listFaqs());
    }

    @GetMapping("/api/feedback-issues")
    public ApiResponse<List<FeedbackIssueResponse>> listFeedbackIssues(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader
    ) {
        return ApiResponse.success(helpService.listFeedbackIssues(authorizationHeader));
    }

    @PostMapping("/api/feedback-issues")
    public ApiResponse<FeedbackIssueResponse> createFeedbackIssue(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @RequestBody CreateFeedbackIssueRequest request
    ) {
        return ApiResponse.success("问题已提交", helpService.createFeedbackIssue(authorizationHeader, request));
    }

    @PostMapping("/api/feedback-issues/{issueId}/resolve")
    public ApiResponse<ResolveFeedbackResultResponse> resolveFeedbackIssue(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @PathVariable String issueId,
            @RequestBody ResolveFeedbackIssueRequest request
    ) {
        return ApiResponse.success("问题已处理", helpService.resolveFeedbackIssue(authorizationHeader, issueId, request));
    }
}
