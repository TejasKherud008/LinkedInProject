package com.example.linkedInProject.post_service.service;

import com.example.linkedInProject.post_service.auth.AuthContextHolder;
import com.example.linkedInProject.post_service.entity.Post;
import com.example.linkedInProject.post_service.entity.PostLike;
import com.example.linkedInProject.post_service.exception.BadRequestException;
import com.example.linkedInProject.post_service.exception.ResourceNotFoundException;
import com.example.linkedInProject.post_service.repository.PostLikesRepository;
import com.example.linkedInProject.post_service.repository.PostRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.PostLiked;
import org.modelmapper.ModelMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostLikesService {

    private final PostLikesRepository postLikesRepository;

    private final PostRepository postRepository;

    private final ModelMapper modelMapper;

    private final KafkaTemplate<Long, PostLiked> postLikedKafkaTemplate;

    public void likePost(Long postId) {
        Long userId = AuthContextHolder.getCurrentUserId();
        log.info("User with id : {} liking the post with id : {}",userId,postId);
        Post post = postRepository.findById(postId)
                .orElseThrow(()-> new ResourceNotFoundException("Post Not Found With Id : " + postId));

        boolean hasAlreadyLiked = postLikesRepository.existsByUserIdAndPostId(userId,postId);
        if(hasAlreadyLiked) throw new BadRequestException("You Cannot Like The Post Again....");

        PostLike postLike = new PostLike();
        postLike.setPostId(postId);
        postLike.setUserId(userId);
        postLikesRepository.save(postLike);

        // TODO : To Send the Notification To Owner Of Post

        PostLiked postLiked = PostLiked.builder()
                .postId(postId)
                .likedUserId(userId)
                .ownerUserId(post.getUserId())
                .build();

        postLikedKafkaTemplate.send("post_liked_topic",postLiked);

    }

    @Transactional
    public void unlikePost(Long postId) {
        Long userId = 1L;
        log.info("User with id : {} unliking the post with id : {}",userId,postId);
        Post post = postRepository.findById(postId)
                .orElseThrow(()-> new ResourceNotFoundException("Post Not Found With Id : " + postId));
        boolean hasAlreadyLiked = postLikesRepository.existsByUserIdAndPostId(userId,postId);
        if(!hasAlreadyLiked) throw new BadRequestException("You Cannot unLike The Post Again....");
        postLikesRepository.deleteByUserIdAndPostId(userId,postId);
    }
}
