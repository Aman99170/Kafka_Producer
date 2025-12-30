package com.kafka.fileupload.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kafka.fileupload.dto.UserError;

public interface UserErrorRepo extends JpaRepository<UserError, String> {

	List<UserError> findByJobId(String jobId);
}
 