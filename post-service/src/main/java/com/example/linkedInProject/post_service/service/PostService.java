package com.example.linkedInProject.post_service.service;

import com.example.linkedInProject.post_service.auth.AuthContextHolder;
import com.example.linkedInProject.post_service.client.ConnectionServiceClient;
import com.example.linkedInProject.post_service.dto.PersonDto;
import com.example.linkedInProject.post_service.dto.PostCreateRequestDto;
import com.example.linkedInProject.post_service.dto.PostDto;
import com.example.linkedInProject.post_service.entity.Post;
import com.example.linkedInProject.post_service.exception.ResourceNotFoundException;
import com.example.linkedInProject.post_service.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.PostCreated;
import org.modelmapper.ModelMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostService {

    private final PostRepository postRepository;

    private final ModelMapper modelMapper;

    private final ConnectionServiceClient  connectionServiceClient;

    private final KafkaTemplate<Long, PostCreated> kafkaTemplate;



    public PostDto createPost(PostCreateRequestDto postCreateRequestDto,Long userId){
        log.info("creating post for user with id: {}", userId);
        Post post = modelMapper.map(postCreateRequestDto,Post.class);
        post.setUserId(userId);
        post = postRepository.save(post);

        List<PersonDto> personDtoList = connectionServiceClient.getFirstDegreeConnections(userId);

        for(PersonDto personDto : personDtoList){
            log.info("person Dto-----------"+personDto.getUserId());
            PostCreated postCreated = PostCreated.builder()
                    .postId(post.getId())
                    .content(post.getContent())
                    .ownerUserId(userId)
                    .userId(personDto.getUserId()).build();
            kafkaTemplate.send("post_created_topic",postCreated);
        }
        return modelMapper.map(post,PostDto.class);
    }

    public PostDto getPostById(Long postId){
        log.info("Getting the Post With Id: {}",postId);


        Long userId = AuthContextHolder.getCurrentUserId();
        log.info("userId, {}",userId);
        //Call the connection service form postservice and passed the usedId inside the header
        List<PersonDto> personDtoList = connectionServiceClient.getFirstDegreeConnections(userId);

        Post post = postRepository.findById(postId)
                .orElseThrow(()-> new ResourceNotFoundException("Post Not Found With Id: " + postId));
        return modelMapper.map(post,PostDto.class);
    }

    public List<PostDto> getAllPostsOfUser(Long userId){
        log.info("Getting All the posts of a user with ID : {}", userId);
        List<Post> postList =postRepository.findByUserId(userId);
        return postList.stream()
                .map(element -> modelMapper.map(element,PostDto.class))
                .collect(Collectors.toList());
    }

}
