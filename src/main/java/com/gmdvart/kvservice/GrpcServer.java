package com.gmdvart.kvservice;

import io.grpc.Server;
import io.grpc.ServerBuilder;

public class GrpcServer {
    public static void main(String[] args) {
        System.out.println("Starting gRPC server...");

        try (TarantoolClientWrapper tarantoolClientWrapper = new TarantoolClientWrapper("localhost", 3301)) {
            Server server = ServerBuilder
                    .forPort(8080)
                    .addService(new KvServiceImpl(tarantoolClientWrapper))
                    .build();

            server.start();

            System.out.println("Server started, listening on port " + server.getPort());
            System.out.println("Available methods: put, get, delete, range, count");

            server.awaitTermination();
        } catch (Exception e) {
            System.err.println("Failed to start gRPC server: " + e.getMessage());
        }
    }
}