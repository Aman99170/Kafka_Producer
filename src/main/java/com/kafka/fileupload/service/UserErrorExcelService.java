package com.kafka.fileupload.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import com.kafka.fileupload.dto.UserError;
import com.kafka.fileupload.repo.UserErrorRepo;

@Service
public class UserErrorExcelService {

    private final UserErrorRepo repository;

    public UserErrorExcelService(UserErrorRepo repository) {
        this.repository = repository;
    }

    public ByteArrayInputStream generateExcel(String jobId) throws IOException {

        List<UserError> errors = repository.findByJobId(jobId);

        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            XSSFSheet sheet = workbook.createSheet("Error Report");

            // 🔹 Header Row
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("PAN");
            header.createCell(1).setCellValue("State");
            header.createCell(2).setCellValue("Region");
            header.createCell(3).setCellValue("Name");
            header.createCell(4).setCellValue("Error Msg");
            int rowIdx = 1;
            for (UserError error : errors) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(error.getPan());
                row.createCell(1).setCellValue(error.getState());
                row.createCell(2).setCellValue(error.getRegion());
                row.createCell(3).setCellValue(error.getName());
                row.createCell(4).setCellValue(error.getErrorMsg());
            }

            // 🔹 Auto-size columns
            for (int i = 0; i <= 4; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        }
    }
}

