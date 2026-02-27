package com.example.linkedInProject.user_service.service;

import com.example.linkedInProject.user_service.dto.LoginRequestDto;
import com.example.linkedInProject.user_service.dto.SignupRequestDto;
import com.example.linkedInProject.user_service.dto.UserDto;
import com.example.linkedInProject.user_service.entity.User;
import com.example.linkedInProject.user_service.exception.BadRequestException;
import com.example.linkedInProject.user_service.exception.ResourceNotFoundException;
import com.example.linkedInProject.user_service.repository.UserRepository;
import com.example.linkedInProject.user_service.utils.BCrypt;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.UserCreatedEvent;
import org.modelmapper.ModelMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;

    private final ModelMapper modelMapper;

    private final JwtService jwtService;

    private final KafkaTemplate<Long, UserCreatedEvent> userCreatedEventKafkaTemplate;

    public UserDto signUp(SignupRequestDto signupRequestDto){
        log.info("Sign Up User with this email :- "+ signupRequestDto.getEmail());

        boolean exists = userRepository.existsByEmail(signupRequestDto.getEmail());

        if(exists) throw new BadRequestException("User Already Exist Do login...");

        User user = modelMapper.map(signupRequestDto, User.class);
        user.setPassword(BCrypt.hash(signupRequestDto.getPassword()));
        user = userRepository.save(user);
         UserCreatedEvent userCreatedEvent = UserCreatedEvent.builder()
                 .userId(user.getId())
                 .name(user.getName())
                 .build();

         userCreatedEventKafkaTemplate.send("user_created_topic",userCreatedEvent);
        return modelMapper.map(user, UserDto.class);
    }

    public String login(LoginRequestDto loginRequestDto) {
        log.info("login request for user with email : {}", loginRequestDto.getEmail());
        User user =  userRepository.findByEmail(loginRequestDto.getEmail())
                .orElseThrow(()-> new ResourceNotFoundException("Incorrect Email Or Password"));

        boolean isPasswordMatch = BCrypt.match(loginRequestDto.getPassword(),user.getPassword());

        if(!isPasswordMatch)
            throw new BadRequestException("Incorrect Email Or Password....");

        return jwtService.generateAccessToken(user);

    }
}
