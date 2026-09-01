package com.checkinout.CheckInOut.scheduler;

import com.checkinout.CheckInOut.model.Attendance;
import com.checkinout.CheckInOut.repository.AttendanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

@Component
public class ScheduledTasks {

    @Autowired
    private AttendanceRepository attendanceRepository;

    // Runs every day at 23:59 (11:59 PM) IST
    @Scheduled(cron = "0 59 23 * * ?", zone = "Asia/Kolkata")
    public void autoCheckOut() {
        System.out.println("Running scheduled auto-checkout at 11:59 PM IST...");

        // Auto-checkout anyone still checked in
        List<Attendance> activeAttendances = attendanceRepository.findByCheckOutTimeIsNull();
        LocalDateTime checkoutTime = LocalDateTime.now(ZoneId.of("Asia/Kolkata"));

        for (Attendance attendance : activeAttendances) {
            attendance.setCheckOutTime(checkoutTime);
            // Defaulting location or leaving it null/existing checkin location is up to
            // business logic.
            // We leave location as null or empty string to denote auto-checkout.
            attendance.setCheckOutLat("AUTO");
            attendance.setCheckOutLon("AUTO");
            attendance.setStatus("CHECKED_OUT");
            attendanceRepository.save(attendance);
        }

        System.out.println("Auto-checkout completed for " + activeAttendances.size() + " users.");
    }
}
