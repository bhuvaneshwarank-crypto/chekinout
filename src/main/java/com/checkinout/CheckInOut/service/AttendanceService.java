package com.checkinout.CheckInOut.service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.checkinout.CheckInOut.model.Attendance;
import com.checkinout.CheckInOut.model.User;
import com.checkinout.CheckInOut.repository.AttendanceRepository;
import com.checkinout.CheckInOut.repository.UserRepository;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private UserRepository userRepository;

    public String handleAttendanceToggle(String emailId, String lat, String lon, String type) {
        Optional<User> userOpt = userRepository.findByEmailId(emailId);
        if (userOpt.isEmpty()) {
            return "User not found.";
        }
        User user = userOpt.get();
        String currentStatus = getCurrentStatus(emailId);
        
        // If frontend didn't pass type, keep legacy toggle behavior
        if (type == null || type.trim().isEmpty()) {
            if ("CHECKED_IN".equals(currentStatus)) {
                type = "checkout";
            } else {
                type = "checkin";
            }
        } else {
            // Remove any extra spaces the frontend might have sent (e.g. "check in" -> "checkin")
            type = type.replace(" ", "").trim();
        }

        if ("checkin".equalsIgnoreCase(type)) {
            if ("CHECKED_IN".equals(currentStatus)) {
                return "Already checked in.";
            }
            // Perform check-in
            Attendance attendance = new Attendance();
            attendance.setUser(user);
            attendance.setCheckInTime(LocalDateTime.now());
            attendance.setCheckInLat(lat);
            attendance.setCheckInLon(lon);
            attendance.setStatus("CHECKED_IN");
            attendance.setUserEmail(emailId);
            attendanceRepository.save(attendance);
            return "Check-in successful.";
        } else if ("checkout".equalsIgnoreCase(type)) {
            if ("CHECKED_OUT".equals(currentStatus)) {
                return "Already checked out.";
            }
            // Perform check-out
            Optional<Attendance> activeOpt = attendanceRepository.findTopByUserAndCheckOutTimeIsNullOrderByCheckInTimeDesc(user);
            if (activeOpt.isPresent()) {
                Attendance attendance = activeOpt.get();
                attendance.setCheckOutTime(LocalDateTime.now());
                attendance.setCheckOutLat(lat);
                attendance.setCheckOutLon(lon);
                attendance.setStatus("CHECKED_OUT");
                attendance.setUserEmail(emailId);
                attendanceRepository.save(attendance);
                return "Check-out successful.";
            } else {
                return "Error: No active check-in record found to check out.";
            }
        }
        
        return "Invalid action type.";
    }

    public String getCurrentStatus(String emailId) {
        Optional<User> userOpt = userRepository.findByEmailId(emailId);
        if (userOpt.isEmpty()) {
            return "User not found.";
        }
        
        // Fetch the absolute latest record for the user, regardless of whether it is closed or open
        Optional<Attendance> latestOpt = attendanceRepository.findTopByUserOrderByCheckInTimeDesc(userOpt.get());
        
        if (latestOpt.isPresent()) {
            Attendance latest = latestOpt.get();
            // A user is only CHECKED_IN if the latest record exists AND has no check-out time
            if (latest.getCheckOutTime() == null && "CHECKED_IN".equals(latest.getStatus())) {
                return "CHECKED_IN";
            }
        }
        return "CHECKED_OUT";
    }

    public Object getHistory(String emailId) {
        Optional<User> userOpt = userRepository.findByEmailId(emailId);
        if (userOpt.isEmpty()) {
            return "User not found.";
        }
        return attendanceRepository.findByUserOrderByCheckInTimeDesc(userOpt.get());
    }
}
