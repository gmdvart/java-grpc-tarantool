package com.gmdvart.kvservice;

import io.tarantool.client.box.TarantoolBoxClient;
import io.tarantool.client.crud.Condition;
import io.tarantool.client.crud.ConditionOperator;
import io.tarantool.client.factory.TarantoolFactory;
import io.tarantool.mapping.Tuple;

import java.util.*;

public class TarantoolClientWrapper implements AutoCloseable {

    private final TarantoolBoxClient tarantoolBoxClient;
    private static final String SPACE_NAME = "KV";

    public TarantoolClientWrapper(String host, int port) {
        this.tarantoolBoxClient = getTarantoolClient(host, port);
    }

    public void put(String key, byte[] value) {
        try {
            List<Object> tupleData = new ArrayList<>();
            tupleData.add(key);
            if (value == null) {
                tupleData.add(null);
            } else {
                tupleData.add(value);
            }

            tarantoolBoxClient.space(SPACE_NAME)
                    .insert(tupleData)
                    .join();


        } catch (Exception e) {
            throw new RuntimeException(String.format("Failed to INSERT value with key=%s with exception: %s", key, e.getMessage()));
        }
    }

    public Optional<byte[]> get(String key) {
        try {
            Condition condition = Condition.builder()
                    .withOperator(ConditionOperator.EQ)
                    .withValue(key)
                    .build();
            var result = tarantoolBoxClient.space(SPACE_NAME)
                    .select(condition)
                    .join();

            if (result.get().isEmpty())
                return Optional.empty();

            List<?> fields = result.get().getFirst().get();
            if (fields.size() < 2)
                return Optional.empty();

            Object rawValue = fields.get(1);
            if (rawValue instanceof byte[])
                return Optional.of((byte[]) rawValue);

            return Optional.empty();
        } catch (Exception e) {
            throw new RuntimeException(String.format("Failed to GET value with key=%s with exception: %s", key, e.getMessage()));
        }
    }

    public void delete(String key) {
        try {
            Condition condition = Condition.builder()
                    .withOperator(ConditionOperator.EQ)
                    .withValue(key)
                    .build();
            tarantoolBoxClient.space(SPACE_NAME)
                    .delete(condition)
                    .join();

        } catch (Exception e) {
            throw new RuntimeException(String.format("Failed to DELETE value with key=%s with exception: %s", key, e.getMessage()));
        }
    }

    public long count() {
        try {
            List<?> result = tarantoolBoxClient.eval("return box.space.KV:len()", Collections.emptyList())
                    .join()
                    .get();

            if (result != null && !result.isEmpty())
                return ((Number) result.getFirst()).longValue();

            return 0;
        } catch (Exception e) {
            throw new RuntimeException(String.format("Failed to COUNT values with exception: %s", e.getMessage()));
        }
    }

    public Optional<List<KeyValueEntry>> range(String fromKey, String toKey) {
        try {
            Condition condition = Condition.builder()
                    .withOperator(ConditionOperator.GREATER_EQ)
                    .withValue(fromKey)
                    .build();

            List<Tuple<List<?>>> result = tarantoolBoxClient.space(SPACE_NAME)
                    .select(condition)
                    .join()
                    .get();
            List<KeyValueEntry> entries = new ArrayList<>();

            for (Tuple<List<?>> tuple : result) {
                List<?> fields = tuple.get();

                if (fields.size() < 2)
                    continue;

                String key = (String) fields.get(0);

                if (key.compareTo(toKey) > 0)
                    break;

                Object rawValue = fields.get(1);
                byte[] value = (rawValue instanceof byte[]) ? (byte[]) rawValue : null;
                entries.add(new KeyValueEntry(key, value));
            }

            return Optional.of(entries);
        } catch (Exception e) {
            throw new RuntimeException(String.format("Failed to perform RANGE on values fromKey=%s to=%s with exception: %s", fromKey, toKey, e.getMessage()));
        }
    }

    @Override
    public void close() throws Exception {
        tarantoolBoxClient.close();
        System.out.println("Disconnected from Tarantool.");
    }

    public class KeyValueEntry {
        private final String key;
        private final byte[] value;

        public KeyValueEntry(String key, byte[] value) {
            this.key = key;
            this.value = value;
        }

        public String getKey() {
            return key;
        }

        public byte[] getValue() {
            return value;
        }
    }

    private TarantoolBoxClient getTarantoolClient(String host, int port) {
        try {
            return TarantoolFactory.box()
                    .withHost(host)
                    .withPort(port)
                    .build();
        } catch (Exception e) {
            System.out.printf("Unable to configure Tarantool Client: %s\n", e.getMessage());
        }
        return null;
    }
}
