package com.example.linkedInProject.notification_service.consumer;

import com.example.linkedInProject.notification_service.entity.Notification;
import com.example.linkedInProject.notification_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.PostCreated;
import org.example.dto.PostLiked;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class PostsConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "post_created_topic")
    public void handlePostCreated(PostCreated postCreated){
        log.info("received Notification : {}", postCreated);

        String message = String.format("Your Connection With Id :%d has created post: %d",postCreated.getOwnerUserId(),postCreated.getPostId());
        Notification notification = Notification.builder()
                .message(message)
                .userId(postCreated.getUserId())
                .build();
        notificationService.addnotification(notification);
    }

    @KafkaListener(topics = "post_liked_topic")
    public void handlePostLiked(PostLiked postLiked){
        log.info("Handle Post Liked:{}", postLiked);

        String message = String.format("Your Connection With Id :%d has liked the post : %d",postLiked.getLikedUserId(),postLiked.getPostId());
        Notification notification = Notification.builder()
                .message(message)
                .userId(postLiked.getOwnerUserId())
                .build();
        notificationService.addnotification(notification);

    }


}
