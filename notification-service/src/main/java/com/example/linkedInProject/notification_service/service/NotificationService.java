package com.example.linkedInProject.notification_service.service;

import com.example.linkedInProject.notification_service.entity.Notification;
import com.example.linkedInProject.notification_service.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public void addnotification(Notification notification){
        log.info("adding notification to DB ",notification.getMessage());
        notificationRepository.save(notification);
        //send mailer to sendMail
        //FCM
    }
}
