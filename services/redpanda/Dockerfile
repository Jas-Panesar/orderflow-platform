FROM docker.redpanda.com/redpandadata/redpanda:v25.3.9

CMD ["redpanda", "start", "--overprovisioned", "--smp=1", "--memory=1G", "--reserve-memory=0M", "--node-id=0", "--check=false", "--kafka-addr=internal://0.0.0.0:9092", "--advertise-kafka-addr=internal://redpanda.railway.internal:9092"]
