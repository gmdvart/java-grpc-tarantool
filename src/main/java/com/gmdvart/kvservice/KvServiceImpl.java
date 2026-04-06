package com.gmdvart.kvservice;

import com.gmdvart.kvservice.grpc.*;
import com.google.protobuf.ByteString;
import io.grpc.stub.StreamObserver;

import java.util.Optional;

public class KvServiceImpl extends KVServiceGrpc.KVServiceImplBase {

    private final TarantoolClientWrapper tarantoolClientWrapper;

    public KvServiceImpl(TarantoolClientWrapper tarantoolClientWrapper) {
        this.tarantoolClientWrapper = tarantoolClientWrapper;
    }


    @Override
    public void put(PutRequest request, StreamObserver<PutResponse> responseObserver) {
        try {
            String key = request.getKey();
            byte[] value = request.toByteArray();

            tarantoolClientWrapper.put(key, value);

            responseObserver.onNext(PutResponse.newBuilder().build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    @Override
    public void get(GetRequest request, StreamObserver<GetResponse> responseObserver) {
        try {
            String key = request.getKey();
            Optional<byte[]> result = tarantoolClientWrapper.get(key);

            GetResponse.Builder response = GetResponse.newBuilder();
            result.ifPresent(ByteString::copyFrom);

            responseObserver.onNext(response.build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    @Override
    public void delete(DeleteRequest request, StreamObserver<DeleteResponse> responseObserver) {
        try {
            String key = request.getKey();
            tarantoolClientWrapper.delete(key);

            responseObserver.onNext(DeleteResponse.newBuilder().build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    @Override
    public void range(RangeRequest request, StreamObserver<KeyValue> responseObserver) {
        try {
            String fromKey = request.getKeySince();
            String toKey = request.getKeyTo();

            var result = tarantoolClientWrapper.range(fromKey, toKey);
            if (result.isPresent()) {
                var entries = result.get();

                for (var entry : entries) {
                    KeyValue keyValue = KeyValue.newBuilder()
                            .setKey(entry.getKey())
                            .setValue(com.google.protobuf.ByteString.copyFrom(entry.getValue()))
                            .build();
                    responseObserver.onNext(keyValue);
                    responseObserver.onCompleted();
                }
            }
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    @Override
    public void count(CountRequest request, StreamObserver<CountResponse> responseObserver) {
        try {
            long count = tarantoolClientWrapper.count();

            CountResponse response = CountResponse.newBuilder()
                    .setCount(count)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }
}
