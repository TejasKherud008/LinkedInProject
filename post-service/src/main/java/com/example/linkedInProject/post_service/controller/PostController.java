package com.example.linkedInProject.post_service.controller;

import com.example.linkedInProject.post_service.auth.AuthContextHolder;
import com.example.linkedInProject.post_service.dto.PostCreateRequestDto;
import com.example.linkedInProject.post_service.dto.PostDto;
import com.example.linkedInProject.post_service.service.PostService;
import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/core")
@Slf4j
public class PostController {

        private final PostService postService;

        @PostMapping
        public ResponseEntity<PostDto> createPost(@RequestBody PostCreateRequestDto postCreateDto){
            PostDto postDto = postService.createPost(postCreateDto,1L);
            return new ResponseEntity<>(postDto, HttpStatus.CREATED);

        }

        @GetMapping("/{postId}")
        public ResponseEntity<PostDto> getPost(@PathVariable Long postId){
            Long userId = AuthContextHolder.getCurrentUserId();
            log.info("Mutated User Id :- {}",userId);
            PostDto post = postService.getPostById(postId);
            return ResponseEntity.ok(post);
        }

        @GetMapping("/users/{userId}/allposts")
        public ResponseEntity<List<PostDto>> getAllPostsOfUser(@PathVariable Long userId){
            List<PostDto> posts = postService.getAllPostsOfUser(userId);
            return ResponseEntity.ok(posts);
        }
}
