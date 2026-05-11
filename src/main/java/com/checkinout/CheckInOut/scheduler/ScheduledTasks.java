package com.checkinout.CheckInOut.scheduler;

import com.checkinout.CheckInOut.model.Attendance;
import com.checkinout.CheckInOut.repository.AttendanceRepository;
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
import java.util.List;

@Component
public class ScheduledTasks {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private ExcelReportService excelReportService;

    @Autowired
    private EmailService emailService;

    @Value("${checkinout.app.report.daily.recipient}")
    private String reportRecipient;

    @Value("${checkinout.app.report.daily.cc:}")
    private String reportCc;

    // Runs every day at 23:59 (11:59 PM)
    @Scheduled(cron = "0 59 23 * * ?")
    public void autoCheckOutAndSendReport() {
        System.out.println("Running scheduled auto-checkout at 11:59 PM...");

        // 1. Auto-checkout anyone still checked in
        List<Attendance> activeAttendances = attendanceRepository.findByCheckOutTimeIsNull();
        LocalDateTime checkoutTime = LocalDateTime.of(LocalDate.now(), LocalTime.of(23, 59, 59));
        
        for (Attendance attendance : activeAttendances) {
            attendance.setCheckOutTime(checkoutTime);
            // Defaulting location or leaving it null/existing checkin location is up to business logic.
            // We leave location as null or empty string to denote auto-checkout.
            attendance.setCheckOutLat("AUTO");
            attendance.setCheckOutLon("AUTO");
            attendance.setStatus("CHECKED_OUT");
            attendanceRepository.save(attendance);
        }

        System.out.println("Auto-checkout completed for " + activeAttendances.size() + " users.");

        // 2. Generate Excel Report
        ByteArrayInputStream excelStream = excelReportService.generateExcelReport();

        // 3. Send Email
        String dateString = LocalDate.now().toString();
        String subject = "Daily Attendance Report - " + dateString;
        String text = "Please find attached the daily attendance report for " + dateString + ".";
        String attachmentName = "Attendance_Report_" + dateString + ".xlsx";

        emailService.sendEmailWithAttachment(reportRecipient, reportCc, subject, text, excelStream, attachmentName);
        System.out.println("Daily report emailed to " + reportRecipient + " and cc " + reportCc);
    }
}
