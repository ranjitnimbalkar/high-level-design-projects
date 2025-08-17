package com.example.grpc.service;

import chat.ChatMessage;
import chat.ChatServiceGrpc;
import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Component;

@Component
public class ChatServiceImpl extends ChatServiceGrpc.ChatServiceImplBase {
    @Override
    public StreamObserver<ChatMessage> chat(StreamObserver<ChatMessage> responseObserver) {

        return new StreamObserver<>() {
            @Override
            public void onNext(ChatMessage message) {
                System.out.println("Received from " + message.getFrom() + ": " + message.getMessage());

                ChatMessage reply = ChatMessage.newBuilder()
                        .setFrom("Server")
                        .setMessage("Echo: " + message.getMessage())
                        .build();

                responseObserver.onNext(reply);
            }

            @Override
            public void onError(Throwable t) {
                System.err.println("Error in stream: " + t.getMessage());
            }

            @Override
            public void onCompleted() {
                responseObserver.onCompleted();
            }
        };
    }


}