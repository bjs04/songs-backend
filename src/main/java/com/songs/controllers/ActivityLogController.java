package com.songs.controllers;

import com.songs.models.ActivityLog;
import com.songs.services.ActivityLogService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/logs")
public class ActivityLogController {

    private static final int DEFAULT_LIMIT = 50;
    private static final int MAX_LIMIT = 200;

    private final ActivityLogService activityLogService;

    public ActivityLogController(ActivityLogService activityLogService) {
        this.activityLogService = activityLogService;
    }

    @GetMapping
    public ResponseEntity<Page<ActivityLog>> getActivityLogs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int limit) {
        if (page < 1 || limit < 1 || limit > MAX_LIMIT) {
            return ResponseEntity.badRequest().build();
        }

        Pageable pageable = PageRequest.of(
                page - 1,
                limit == DEFAULT_LIMIT ? DEFAULT_LIMIT : limit,
                Sort.by(Sort.Direction.DESC, "timestamp")
        );
        return ResponseEntity.ok(activityLogService.getActivityLogs(pageable));
    }
}
