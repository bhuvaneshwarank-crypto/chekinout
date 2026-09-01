package com.checkinout.CheckInOut.repository;

import com.checkinout.CheckInOut.model.Attendance;
import com.checkinout.CheckInOut.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    
    // Find an active check-in for a given user
    Optional<Attendance> findTopByUserAndCheckOutTimeIsNullOrderByCheckInTimeDesc(User user);

    // Find the absolute latest attendance record for a user
    Optional<Attendance> findTopByUserOrderByCheckInTimeDesc(User user);

    // Find all active check-ins (for the scheduler)
    List<Attendance> findByCheckOutTimeIsNull();

    // Find all attendances (for excel export)
    List<Attendance> findAllByOrderByCheckInTimeDesc();

    // Find all attendances in a specific date range (for monthly excel export)
    List<Attendance> findByCheckInTimeBetweenOrderByCheckInTimeDesc(LocalDateTime start, LocalDateTime end);

    // Find all attendances for a specific user
    List<Attendance> findByUserOrderByCheckInTimeDesc(User user);
}
