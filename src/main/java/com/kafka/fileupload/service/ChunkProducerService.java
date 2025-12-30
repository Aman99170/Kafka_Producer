package com.kafka.fileupload.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.google.gson.Gson;
import com.kafka.fileupload.dto.BatchMessage;
import com.kafka.fileupload.dto.ExcelRecord;
import com.kafka.fileupload.dto.Jobstatus;
import com.kafka.fileupload.repo.JobStatusRepo;

@Service
public class ChunkProducerService {

    @Value("${app.chunk.size:100}")
    private int chunkSize;

    @Value("${app.topic.name}")
    private String topic;
    
    @Autowired
    private JobStatusRepo jobstatusrepo;

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final Gson gson = new Gson();

    public ChunkProducerService(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }
    
    

    public String sendChunks(List<ExcelRecord> allRows) {
        List<ExcelRecord> buffer = new ArrayList<>(chunkSize);
        String jobId = UUID.randomUUID().toString();
        Jobstatus jobstatus = new Jobstatus();
        jobstatus.setJobId(jobId);
        jobstatus.setStatus("PENDING");
        jobstatus.setTotalRecords(allRows.size());
        jobstatus.setSuccessCount(0);
        jobstatus.setFailureCount(0);
        jobstatus.setStatusFilePath(null);

        jobstatusrepo.save(jobstatus);
        
        for (ExcelRecord r : allRows) {
            buffer.add(r);
            if (buffer.size() >= chunkSize) {
                sendBatch(new ArrayList<>(buffer),jobId);
                buffer.clear();
            }
        }
        if (!buffer.isEmpty()) sendBatch(buffer,jobId);
        
        return jobId;
    }

    private void sendBatch(List<ExcelRecord> batchRows,String jobId) {
        BatchMessage batch = new BatchMessage(batchRows,jobId);
        String payload = gson.toJson(batch);
        kafkaTemplate.send(topic, payload);
    }
}
