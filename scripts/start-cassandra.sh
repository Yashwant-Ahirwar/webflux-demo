#!/bin/bash

# Step 1: Start Cassandra in Docker
echo "🚀 Starting Cassandra container..."
docker run --name cassandra \
  -p 9042:9042 \
  -d cassandra:4.1

# Step 2: Wait for Cassandra to be ready
echo "⏳ Waiting for Cassandra to start (CQL port 9042)..."
until docker exec cassandra cqlsh -e "DESCRIBE KEYSPACES" >/dev/null 2>&1; do
    sleep 2
done
echo "✅ Cassandra is fully ready!"
sleep 30

# Step 3: Create keyspace & table using cqlsh inside container
echo "📦 Creating keyspace and table..."
docker exec -i cassandra cqlsh <<EOF
-- Create keyspace
CREATE KEYSPACE IF NOT EXISTS my_keyspace
WITH replication = {'class': 'SimpleStrategy', 'replication_factor': '1'};

-- Use the keyspace
USE my_keyspace;

-- Create table
CREATE TABLE IF NOT EXISTS users (
    id TEXT PRIMARY KEY,
    username TEXT,
    password TEXT,
    name TEXT,
    email TEXT,
    dob DATE
    roles SET<TEXT>
);
EOF

# Step 4: Done
echo "✅ Cassandra is ready! Connect with: docker exec -it cassandra cqlsh"
