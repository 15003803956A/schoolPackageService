package com.example.campusexpress.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.campusexpress.common.BusinessException;
import com.example.campusexpress.mapper.FaqEntryMapper;
import com.example.campusexpress.mapper.FeedbackIssueMapper;
import com.example.campusexpress.model.entity.FaqEntryEntity;
import com.example.campusexpress.model.entity.FeedbackIssueEntity;
import com.example.campusexpress.model.entity.UserEntity;
import com.example.campusexpress.model.request.CreateFeedbackIssueRequest;
import com.example.campusexpress.model.request.ResolveFeedbackIssueRequest;
import com.example.campusexpress.model.response.FaqEntryResponse;
import com.example.campusexpress.model.response.FeedbackIssueResponse;
import com.example.campusexpress.model.response.ResolveFeedbackResultResponse;
import com.example.campusexpress.util.DateTimeUtils;
import com.example.campusexpress.util.IdGenerator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HelpService {

    private final FaqEntryMapper faqEntryMapper;
    private final FeedbackIssueMapper feedbackIssueMapper;
    private final AuthSupportService authSupportService;

    public HelpService(FaqEntryMapper faqEntryMapper, FeedbackIssueMapper feedbackIssueMapper, AuthSupportService authSupportService) {
        this.faqEntryMapper = faqEntryMapper;
        this.feedbackIssueMapper = feedbackIssueMapper;
        this.authSupportService = authSupportService;
    }

    public List<FaqEntryResponse> listFaqs() {
        return faqEntryMapper.selectList(new LambdaQueryWrapper<FaqEntryEntity>()
                        .orderByDesc(FaqEntryEntity::getCreatedAt))
                .stream()
                .map(this::toFaqResponse)
                .toList();
    }

    public List<FeedbackIssueResponse> listFeedbackIssues(String authorizationHeader) {
        UserEntity user = authSupportService.requireActiveUser(authorizationHeader);
        LambdaQueryWrapper<FeedbackIssueEntity> wrapper = new LambdaQueryWrapper<FeedbackIssueEntity>()
                .orderByDesc(FeedbackIssueEntity::getCreatedAt);
        if (!"admin".equals(user.getUsername())) {
            wrapper.eq(FeedbackIssueEntity::getCreatedById, user.getId());
        }
        return feedbackIssueMapper.selectList(wrapper)
                .stream()
                .map(this::toIssueResponse)
                .toList();
    }

    @Transactional
    public FeedbackIssueResponse createFeedbackIssue(String authorizationHeader, CreateFeedbackIssueRequest request) {
        UserEntity user = authSupportService.requireActiveUser(authorizationHeader);
        String content = trimOrEmpty(request.getContent());
        if (content.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, 400, "问题内容不能为空");
        }

        FeedbackIssueEntity entity = new FeedbackIssueEntity();
        entity.setId(IdGenerator.nextId("feedback"));
        entity.setContent(content);
        entity.setCreatedById(user.getId());
        entity.setCreatedByName(user.getUsername());
        entity.setCreatedAt(LocalDateTime.now());
        entity.setStatus("pending");
        entity.setAddedToFaq(false);
        feedbackIssueMapper.insert(entity);
        return toIssueResponse(entity);
    }

    @Transactional
    public ResolveFeedbackResultResponse resolveFeedbackIssue(
            String authorizationHeader,
            String issueId,
            ResolveFeedbackIssueRequest request
    ) {
        UserEntity admin = authSupportService.requireAdmin(authorizationHeader);
        String reply = trimOrEmpty(request.getReply());
        if (reply.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, 400, "回复内容不能为空");
        }

        FeedbackIssueEntity issue = feedbackIssueMapper.selectById(issueId);
        if (issue == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, 404, "问题反馈不存在");
        }
        if ("resolved".equals(issue.getStatus())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, 400, "这条问题已经处理过了");
        }

        LocalDateTime now = LocalDateTime.now();
        issue.setStatus("resolved");
        issue.setReply(reply);
        issue.setRepliedAt(now);
        issue.setRepliedById(admin.getId());
        issue.setRepliedByName(admin.getUsername());
        issue.setAddedToFaq(Boolean.TRUE.equals(request.getAddToFaq()));
        feedbackIssueMapper.updateById(issue);

        FaqEntryResponse faqEntryResponse = null;
        if (Boolean.TRUE.equals(request.getAddToFaq())) {
            FaqEntryEntity faqEntry = new FaqEntryEntity();
            faqEntry.setId(IdGenerator.nextId("faq"));
            faqEntry.setQuestion(issue.getContent());
            faqEntry.setAnswer(reply);
            faqEntry.setCreatedAt(now);
            faqEntryMapper.insert(faqEntry);
            faqEntryResponse = toFaqResponse(faqEntry);
        }

        return new ResolveFeedbackResultResponse(toIssueResponse(issue), faqEntryResponse);
    }

    private FaqEntryResponse toFaqResponse(FaqEntryEntity entity) {
        return new FaqEntryResponse(
                entity.getId(),
                entity.getQuestion(),
                entity.getAnswer(),
                DateTimeUtils.format(entity.getCreatedAt())
        );
    }

    private FeedbackIssueResponse toIssueResponse(FeedbackIssueEntity entity) {
        return new FeedbackIssueResponse(
                entity.getId(),
                entity.getContent(),
                entity.getCreatedById(),
                entity.getCreatedByName(),
                DateTimeUtils.format(entity.getCreatedAt()),
                entity.getStatus(),
                entity.getReply(),
                DateTimeUtils.format(entity.getRepliedAt()),
                entity.getRepliedById(),
                entity.getRepliedByName(),
                entity.getAddedToFaq()
        );
    }

    private String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
