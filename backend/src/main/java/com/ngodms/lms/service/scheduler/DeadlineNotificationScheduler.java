package com.ngodms.lms.service.scheduler;

import com.ngodms.lms.service.interfaces.NotificationService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Hourly background job that sends deadline reminders.
 *
 * @Scheduled(cron) format: second minute hour day month weekday
 * "0 0 * * * *" = top of every hour.
 *
 * @EnableScheduling is on BackendApplication so this runs automatically.
 * The actual work is in NotificationServiceImpl.createDeadlineNotifications()
 * which is kept there (not here) so it can also be called manually in tests.
 */
@Component
@RequiredArgsConstructor
public class DeadlineNotificationScheduler {

    private static final Logger log = LoggerFactory.getLogger(DeadlineNotificationScheduler.class);

    private final NotificationService notificationService;

    // Runs at the top of every hour.
    @Scheduled(cron = "0 0 * * * *")
    public void scanDeadlines() {
        log.info("Running deadline notification scan...");
        notificationService.createDeadlineNotifications();
    }
}
