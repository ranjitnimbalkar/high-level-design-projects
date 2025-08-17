# create main topic with partitions (partitions ~ parallelism)
kafka-topics --create --bootstrap-server localhost:9092 --replication-factor 1 --partitions 6 --topic task-execute-v1

kafka-topics --create --bootstrap-server localhost:9092 --replication-factor 1 --partitions 6 --topic task-execute-dlq-v1
