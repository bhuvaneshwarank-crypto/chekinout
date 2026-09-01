package com.checkinout.CheckInOut.service;

import com.checkinout.CheckInOut.model.Attendance;
import com.checkinout.CheckInOut.repository.AttendanceRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExcelReportService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Transactional(readOnly = true)
    public ByteArrayInputStream generateExcelReport() {
        List<Attendance> attendances = attendanceRepository.findAllByOrderByCheckInTimeDesc();
        return buildExcelReport(attendances);
    }

    @Transactional(readOnly = true)
    public ByteArrayInputStream generateExcelReport(LocalDateTime start, LocalDateTime end) {
        List<Attendance> attendances = attendanceRepository.findByCheckInTimeBetweenOrderByCheckInTimeDesc(start, end);
        return buildExcelReport(attendances);
    }

    private ByteArrayInputStream buildExcelReport(List<Attendance> attendances) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Attendances");

            // Header
            Row headerRow = sheet.createRow(0);
            String[] columns = {"Name", "Emp ID", "Check in Date", "Check in Time", "Check out Date", "Check out Time", "Worked Hours", "Email Id"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
            }

            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

            // Data
            int rowIdx = 1;
            for (Attendance attendance : attendances) {
                Row row = sheet.createRow(rowIdx++);

                String name = attendance.getUser().getName() != null ? attendance.getUser().getName() : "";
                String empId = attendance.getUser().getEmpId() != null ? attendance.getUser().getEmpId() : "";
                
                String checkInDate = attendance.getCheckInTime() != null ? attendance.getCheckInTime().format(dateFormatter) : "";
                String checkInTime = attendance.getCheckInTime() != null ? attendance.getCheckInTime().format(timeFormatter) : "";
                
                String checkOutDate = attendance.getCheckOutTime() != null ? attendance.getCheckOutTime().format(dateFormatter) : "";
                String checkOutTime = attendance.getCheckOutTime() != null ? attendance.getCheckOutTime().format(timeFormatter) : "";

                String workedHours = "";
                if (attendance.getCheckInTime() != null && attendance.getCheckOutTime() != null) {
                    Duration duration = Duration.between(attendance.getCheckInTime(), attendance.getCheckOutTime());
                    long hours = duration.toHours();
                    long minutes = duration.toMinutesPart();
                    workedHours = String.format("%02d:%02d", hours, minutes);
                }

                String emailId = attendance.getUser().getEmailId() != null ? attendance.getUser().getEmailId() : "";

                row.createCell(0).setCellValue(name);
                row.createCell(1).setCellValue(empId);
                row.createCell(2).setCellValue(checkInDate);
                row.createCell(3).setCellValue(checkInTime);
                row.createCell(4).setCellValue(checkOutDate);
                row.createCell(5).setCellValue(checkOutTime);
                row.createCell(6).setCellValue(workedHours);
                row.createCell(7).setCellValue(emailId);
            }

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate Excel file: " + e.getMessage());
        }
    }
}
