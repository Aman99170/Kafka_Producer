📌 Project Name

Excel Upload Producer Service

📖 Overview

This service acts as the entry point for Excel uploads.
It is responsible for:

Receiving Excel files

Creating job metadata

Splitting Excel into chunks

Publishing chunks to Kafka

Updating job status

🏗️ Tech Stack

Spring Boot

Apache Kafka

Spring Data JPA

MySQL

Apache POI

Docker

🧩 Responsibilities

Accept Excel upload

Validate file format

Create Job ID

Split large Excel into batches

Publish batch messages to Kafka

Persist job status


▶️ How to Run
mvn clean install
mvn spring-boot:run


🚀 Future Enhancements

Retry mechanism

Rate limiting

Authentication

File size validation improvements

👨‍💻 Author

Aman Singh
