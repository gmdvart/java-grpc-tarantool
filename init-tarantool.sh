docker run --name tarantool-kv -p 3301:3301 -d tarantool/tarantool

docker exec -it tarantool-kv console eval - << 'EOF'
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
print("Space KV created successfully!")
EOF

docker exec tarantool-kv tarantoolctl eval "box.space.KV:len()"