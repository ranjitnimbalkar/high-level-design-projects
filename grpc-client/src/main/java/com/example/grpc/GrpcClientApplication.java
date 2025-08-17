package com.example.grpc;

import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GrpcClientApplication {



	public static void main(String[] args) {
		SpringApplication.run(GrpcClientApplication.class, args);
	}


}
