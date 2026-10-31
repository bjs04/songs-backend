package com.songs.services;

import com.songs.models.ActivityLog;
import com.songs.repositories.ActivityLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;

    public ActivityLogService(ActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    public ActivityLog logActivity(String action, String entityId, String summary) {
        ActivityLog activityLog = new ActivityLog(
                null,
                action,
                entityId,
                summary,
                Instant.now()
        );
        return activityLogRepository.save(activityLog);
    }

    public Page<ActivityLog> getActivityLogs(Pageable pageable) {
        return activityLogRepository.findAll(pageable);
    }
}
