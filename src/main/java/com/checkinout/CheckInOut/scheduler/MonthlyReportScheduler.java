package com.checkinout.CheckInOut.scheduler;

import com.checkinout.CheckInOut.service.EmailService;
import com.checkinout.CheckInOut.service.ExcelReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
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

    // Run every day at 11:59 PM (IST)
    @Scheduled(cron = "0 59 23 * * ?", zone = "Asia/Kolkata")
    public void scheduleMonthlyReport() {
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        
        // Check if tomorrow is the last day of the current month
        if (tomorrow.equals(YearMonth.now().atEndOfMonth())) {
            // End date is yesterday
            LocalDate endDate = today.minusDays(1);
            
            // Start date is the day the previous month's report was sent (day before the last day of the previous month)
            YearMonth previousMonth = YearMonth.from(today.minusMonths(1));
            LocalDate startDate = previousMonth.atEndOfMonth().minusDays(1);
            
            LocalDateTime start = startDate.atStartOfDay();
            LocalDateTime end = endDate.atTime(LocalTime.MAX);
            
            YearMonth targetMonth = YearMonth.from(today);
            generateAndSendReport(start, end, targetMonth);
        }
    }

    public String generateAndSendReport() {
        // Fallback or manual trigger: calculate dates based on the current date
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.minusDays(1);
        
        YearMonth previousMonth = YearMonth.from(today.minusMonths(1));
        LocalDate startDate = previousMonth.atEndOfMonth().minusDays(1);
        
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);
        
        YearMonth targetMonth = YearMonth.from(today);
        return generateAndSendReport(start, end, targetMonth);
    }

    public String generateAndSendReport(LocalDateTime start, LocalDateTime end, YearMonth targetMonth) {
        try {
            ByteArrayInputStream excelStream = excelReportService.generateExcelReport(start, end);
            String monthYear = targetMonth.format(DateTimeFormatter.ofPattern("MMMM-yyyy"));
            String fileName = "Attendance_Report_" + monthYear + ".xlsx";
            String subject = "Monthly Attendance Report - " + monthYear;
            String body = "Please find attached the monthly attendance report for " + monthYear + ".";

            emailService.sendEmailWithAttachment(recipientEmail, subject, body, excelStream, fileName);
            String successMessage = "Monthly report sent successfully to " + recipientEmail + " for period " + start + " to " + end;
            System.out.println(successMessage);
            return successMessage;
        } catch (Exception e) {
            String errorMessage = "Error generating or sending monthly report: " + e.getMessage();
            System.err.println(errorMessage);
            return errorMessage;
        }
    }
}
