package com.kafka.fileupload.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kafka.fileupload.dto.Jobstatus;

public interface JobStatusRepo extends JpaRepository<Jobstatus, String> {
}

