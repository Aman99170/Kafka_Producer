package com.kafka.fileupload.controller;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.kafka.fileupload.dto.ExcelRecord;
import com.kafka.fileupload.dto.Jobstatus;
import com.kafka.fileupload.dto.UserError;
import com.kafka.fileupload.repo.JobStatusRepo;
import com.kafka.fileupload.repo.UserErrorRepo;
import com.kafka.fileupload.service.ChunkProducerService;
import com.kafka.fileupload.service.UserErrorExcelService;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/api")
public class UploadController {

    private final ChunkProducerService producerService;
    private final JobStatusRepo jobStatusRepo;
    private final UserErrorExcelService userErrorExcelService;

    public UploadController(ChunkProducerService producerService,JobStatusRepo jobStatusRepo,UserErrorExcelService userErrorExcelService) {
        this.producerService = producerService;
        this.jobStatusRepo = jobStatusRepo;
        this.userErrorExcelService = userErrorExcelService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadExcel(@RequestParam("file") MultipartFile file) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(file.getInputStream())) {
            XSSFSheet sheet = workbook.getSheetAt(0);
            List<ExcelRecord> rows = new ArrayList<>();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                XSSFRow row = sheet.getRow(i);
                if (row == null) continue;
                String pan = getCellString(row.getCell(0));
                if (pan == null || pan.isBlank()) continue; // skip invalid rows
                ExcelRecord r = new ExcelRecord(pan,
                        getCellString(row.getCell(1)),
                        getCellString(row.getCell(2)),
                        getCellString(row.getCell(3)));
                rows.add(r);
            }
            String jobId = producerService.sendChunks(rows);

            return ResponseEntity.accepted().body(Map.of("message", "File accepted and being processed", "jobId", jobId));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to process file: " + ex.getMessage());
        }
    }
    
    @GetMapping("/jobs")
    public List<Jobstatus> getAllJobStatus() {
        return jobStatusRepo.findAll();
    }
    
    @GetMapping("/{jobId}/errors")
    public ResponseEntity<InputStreamResource> getJobErrors(@PathVariable String jobId) {

        ByteArrayInputStream excelStream =null;
		try {
			excelStream = userErrorExcelService.generateExcel(jobId);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

        HttpHeaders headers = new HttpHeaders();
        headers.add(
                "Content-Disposition",
                "attachment; filename=job-error-report-" + jobId + ".xlsx"
        );

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(
                        MediaType.parseMediaType(
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                        )
                )
                .body(new InputStreamResource(excelStream));
    }

    private String getCellString(Cell cell) {
        if (cell == null) return null;
        System.out.println(cell.getRichStringCellValue());
        return cell.getStringCellValue().trim();
    }
}

