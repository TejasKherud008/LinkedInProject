package com.example.linkedInProject.notification_service.consumer;

import com.example.linkedInProject.notification_service.entity.Notification;
import com.example.linkedInProject.notification_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.RequestAccepted;
import org.example.dto.RequestCreated;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class RequestConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "connection_request_topic")
    public void handleRequestSend(RequestCreated requestCreated){
        String message = String.format("Person with id : %d send you a connection request",requestCreated.getSenderId());
        Notification notification = Notification
                .builder()
                .userId(requestCreated.getRecieverId())
                .message(message).build();
        notificationService.addnotification(notification);
    }

    @KafkaListener(topics = "request_accepted_topic")
    public void handleRequestAccepted(RequestAccepted requestAccepted){
        String message = String.format("Person with id : %d Accepted Yout Request",requestAccepted.getRecieverId());
        Notification notification = Notification
                .builder()
                .userId(requestAccepted.getSenderId())
                .message(message)
                .build();
        notificationService.addnotification(notification);
    }
}
