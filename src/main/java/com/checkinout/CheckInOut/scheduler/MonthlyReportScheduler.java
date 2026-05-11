package com.checkinout.CheckInOut.scheduler;

import com.checkinout.CheckInOut.service.EmailService;
import com.checkinout.CheckInOut.service.ExcelReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

@Component
public class MonthlyReportScheduler {

    @Autowired
    private ExcelReportService excelReportService;

    @Autowired
    private EmailService emailService;

    @Value("${checkinout.app.report.monthly.recipient}")
    private String recipientEmail;

    // Run every day at 8:00 AM
    @Scheduled(cron = "0 0 8 * * ?")
    public void scheduleMonthlyReport() {
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        
        // Check if tomorrow is the last day of the current month
        if (tomorrow.equals(YearMonth.now().atEndOfMonth())) {
            generateAndSendReport();
        }
    }

    public void generateAndSendReport() {
        try {
            ByteArrayInputStream excelStream = excelReportService.generateExcelReport();
            String monthYear = LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM-yyyy"));
            String fileName = "Attendance_Report_" + monthYear + ".xlsx";
            String subject = "Monthly Attendance Report - " + monthYear;
            String body = "Please find attached the monthly attendance report for " + monthYear + ".";

            emailService.sendEmailWithAttachment(recipientEmail, subject, body, excelStream, fileName);
            System.out.println("Monthly report sent successfully to " + recipientEmail);
        } catch (Exception e) {
            System.err.println("Error generating or sending monthly report: " + e.getMessage());
        }
    }
}
