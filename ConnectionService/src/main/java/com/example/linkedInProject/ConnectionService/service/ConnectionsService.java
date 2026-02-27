package com.example.linkedInProject.ConnectionService.service;

import com.example.linkedInProject.ConnectionService.auth.AuthContextHolder;
import com.example.linkedInProject.ConnectionService.entity.Person;
import com.example.linkedInProject.ConnectionService.exception.BadRequestException;
import com.example.linkedInProject.ConnectionService.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.RequestAccepted;
import org.example.dto.RequestCreated;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ConnectionsService {

    private final PersonRepository personRepository;

    private final KafkaTemplate<Long, RequestCreated> requestCreatedKafkaTemplate;

    private final KafkaTemplate<Long, RequestAccepted> requestAcceptedKafkaTemplate;

    public List<Person> getFirstDegreeConectionOfUser(Long userId){
        log.info("Getting First Degree Connection Form User By User Id : {}" + userId);
        return personRepository.getFirstDegreeConnection(userId);
    }

    public void sendConnectionRequest(Long recieverUserId){
        Long senderUserId = AuthContextHolder.getCurrentUserId();
        log.info("Sending Connection Request...");
        if(senderUserId.equals(recieverUserId)){
            throw new BadRequestException("Both sender and reciever are the same");
        }
        boolean alreadySentRequest = personRepository.connectionRequestExist(senderUserId,recieverUserId);
        if(alreadySentRequest){
            throw new BadRequestException("Connection Request Already Exists, Cannot Sent Again");
        }
        boolean alreadyConnected = personRepository.alreadyConnected(senderUserId,recieverUserId);
        if(alreadyConnected){
            throw new BadRequestException("Already Connected Users, Cannot Add Connection Request");
        }
        log.info("Sucessfully Sent Connection Request...");
        personRepository.addConnectionRequest(senderUserId,recieverUserId);
        RequestCreated requestCreated = RequestCreated.builder()
                .senderId(senderUserId)
                .recieverId(recieverUserId)
                .build();
        requestCreatedKafkaTemplate.send("connection_request_topic",requestCreated);

    }

    public void acceptConnectionRequest(Long senderUserId){
        Long recieverUserId = AuthContextHolder.getCurrentUserId();
        log.info("Accept Connection Request with senderUserId :{},reciverUserId :{}",senderUserId,recieverUserId);
        if(senderUserId.equals(recieverUserId)){
            throw new BadRequestException("Both sender and reciever are the same");
        }
        boolean alreadyConnected = personRepository.alreadyConnected(senderUserId,recieverUserId);
        if(alreadyConnected){
            throw new BadRequestException("Already Connected Users, Cannot Accept connection Request Again");
        }
        boolean alreadySentRequest = personRepository.connectionRequestExist(senderUserId,recieverUserId);
        if(!alreadySentRequest){
            throw new BadRequestException("No Connection Request Exists, Cannot Accept Without Request");
        }
        log.info("Sucessfully Accepted Connection Request with senderUserId :{},reciverUserId :{}",senderUserId,recieverUserId);

        personRepository.acceptConnectionRequest(senderUserId,recieverUserId);
        RequestAccepted requestAccepted = RequestAccepted
                .builder()
                .senderId(senderUserId)
                .recieverId(recieverUserId)
                .build();
        requestAcceptedKafkaTemplate.send("request_accepted_topic",requestAccepted);

    }

    public void rejectConnectionRequest(Long senderUserId){
        Long recieverUserId = AuthContextHolder.getCurrentUserId();
        log.info("Accept Connection Request with senderUserId :{},reciverUserId :{}",senderUserId,recieverUserId);
        if(senderUserId.equals(recieverUserId)){
            throw new BadRequestException("Both sender and reciever are the same");
        }
        boolean alreadySentRequest = personRepository.connectionRequestExist(senderUserId,recieverUserId);
        if(!alreadySentRequest){
            throw new BadRequestException("No Connection Request Exists, Cannot Reject Without Request");
        }

        personRepository.rejectConnectionRequest(senderUserId,recieverUserId);
        log.info("Sucessfully Rejected Connection Request with senderUserId :{},reciverUserId :{}",senderUserId,recieverUserId);

    }
}
