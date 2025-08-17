package com.example.grpc.service;

import chat.ChatMessage;
import com.example.grpc.UserRequest;
import com.example.grpc.UserResponse;
import com.example.grpc.UserServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ChatClientRunner implements CommandLineRunner {

    @GrpcClient("userService") //defined from application.yml
    private UserServiceGrpc.UserServiceBlockingStub blockingStub;

    @Override
    public void run(String... args) throws Exception {
        UserRequest request = UserRequest.newBuilder().setId("123").build();
//        UserServiceGrpc.UserServiceBlockingStub blockingStub = UserServiceGrpc.newBlockingStub(
//                ManagedChannelBuilder.forAddress("localhost", 9090)
//                        .usePlaintext()
//                        .build()
//        );
        UserResponse response = blockingStub.getUser(request);
        System.out.println("User: " + response);

        // 1. Create gRPC channel
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 9090) // gRPC Server Address
                .usePlaintext()
                .build();

        // 2. Create async stub
        chat.ChatServiceGrpc.ChatServiceStub stub = chat.ChatServiceGrpc.newStub(channel);

        // 3. Response observer (server -> client)
        StreamObserver<ChatMessage> responseObserver = new StreamObserver<>() {
            @Override
            public void onNext(ChatMessage message) {
                System.out.println("Server says: " + message.getMessage());
            }

            @Override
            public void onError(Throwable t) {
                System.err.println("Error: " + t.getMessage());
            }

            @Override
            public void onCompleted() {
                System.out.println("Chat ended by server.");
            }
        };

        // 4. Request observer (client -> server)
        StreamObserver<ChatMessage> requestObserver = stub.chat(responseObserver);

        // 5. Send some messages
        requestObserver.onNext(ChatMessage.newBuilder()
                .setFrom("Client")
                .setMessage("Hello from Spring Boot client!")
                .build());

        Thread.sleep(500);

        requestObserver.onNext(ChatMessage.newBuilder()
                .setFrom("Client")
                .setMessage("How are you?")
                .build());

        Thread.sleep(500);

        requestObserver.onNext(ChatMessage.newBuilder()
                .setFrom("Client")
                .setMessage("Bye!")
                .build());

        // 6. Complete the stream
        requestObserver.onCompleted();

        Thread.sleep(1000); // wait for server responses
        channel.shutdown();
    }
}
