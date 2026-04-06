# gRPC Сервис для Tarantool

[![Java](https://img.shields.io/badge/Java-17%2B-blue.svg)](https://adoptium.net/)
[![gRPC](https://img.shields.io/badge/gRPC-1.59.0-blue.svg)](https://grpc.io/)
[![Tarantool](https://img.shields.io/badge/Tarantool-3.2.x-green.svg)](https://www.tarantool.io/)
[![License](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)

## О проекте

gRPC сервис на Java для работы с базой данных Tarantool. Реализует CRUD операции для хранения пар ключ-значение с поддержкой null значений.

### Функциональность

- **PUT** - сохранение значения по ключу (перезаписывает существующие)
- **GET** - получение значения по ключу
- **DELETE** - удаление значения по ключу
- **RANGE** - получение диапазона ключей (streaming)
- **COUNT** - получение количества записей

### Технологии

- Java 17+
- gRPC + Netty
- Tarantool Java SDK 1.5.0
- Gradle (Groovy)
- JUnit 5

## Быстрый старт

### Предварительные требования

- Docker 20.10+
- Java 17+
- Gradle 7.0+ (или использовать Gradle Wrapper)

#### 1. Клонирование репозитория

```bash
git clone https://github.com/YOUR_USERNAME/java-grpc-tarantool.git
cd java-grpc-tarantool

# Запуск контейнера
docker run --name tarantool-kv -p 3301:3301 -d tarantool/tarantool

# Инициализация схемы данных
docker exec -i tarantool-kv tarantoolctl eval - << 'EOF'
box.schema.space.create('KV', { if_not_exists = true })
box.space.KV:format({
    { name = 'key', type = 'string' },
    { name = 'value', type = 'varbinary', is_nullable = true }
})
box.space.KV:create_index('primary', {
    type = 'TREE',
    parts = { 'key' },
    if_not_exists = true
})
print('Space KV created successfully')
EOF

# Сборка проекта
./gradlew clean build

# Запуск сервера
./gradlew run