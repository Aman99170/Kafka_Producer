package com.kafka.fileupload.dto;

import java.util.List;
import java.util.UUID;

import org.springframework.data.util.Pair;

import lombok.Data;


@Data
public class BatchMessage {
    private Pair<String,String> batchId;
    private List<ExcelRecord> rows;

    public BatchMessage() {}
    public BatchMessage(List<ExcelRecord> rows,String jobId) {
    	Pair<String,String> pair = Pair.of(UUID.randomUUID().toString(), jobId);
        this.batchId = pair;
        this.rows = rows;
    }
    // getters/setters
}
