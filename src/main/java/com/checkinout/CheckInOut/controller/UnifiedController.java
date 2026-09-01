package com.checkinout.CheckInOut.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.checkinout.CheckInOut.dto.JwtResponse;
import com.checkinout.CheckInOut.dto.UnifiedActionRequest;
import com.checkinout.CheckInOut.security.JwtUtils;
import com.checkinout.CheckInOut.security.UserDetailsImpl;
import com.checkinout.CheckInOut.service.AttendanceService;

@RestController
@RequestMapping("/api")
public class UnifiedController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private AttendanceService attendanceService;

    @PostMapping("/action")
    public ResponseEntity<?> handleAction(@RequestBody UnifiedActionRequest request) {
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            // If password is provided, it's a login attempt
            return handleLogin(request);
        } else if (isAttendanceRequest(request)) {
            // If any attendance field is provided but no password, it's an attendance toggle
            return handleAttendance(request);
        } else {
            // If neither, treat as logout
            return handleLogout(request);
        }
    }

    private boolean isAttendanceRequest(UnifiedActionRequest request) {
        return (request.getLat() != null && !request.getLat().trim().isEmpty()) ||
               (request.getLon() != null && !request.getLon().trim().isEmpty()) ||
               (request.getType() != null && !request.getType().trim().isEmpty()) ||
               (request.getClientTime() != null && !request.getClientTime().trim().isEmpty());
    }

    private ResponseEntity<?> handleLogin(UnifiedActionRequest request) {
        if (request.getEmailId() == null || request.getPassword() == null) {
            return ResponseEntity.badRequest().body("Email and password required for login");
        }

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmailId(), request.getPassword()));
        } catch (org.springframework.security.core.AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("invalid credential");
        }

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        return ResponseEntity.ok(new JwtResponse(jwt,
                userDetails.getId(),
                userDetails.getUsername()));
    }

    private ResponseEntity<?> handleAttendance(UnifiedActionRequest request) {
        if (!isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Unauthorized. Please provide a valid Bearer token.");
        }

        if (request.getLat() == null || request.getLat().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Error: 'lat' is required.");
        }
        if (request.getLon() == null || request.getLon().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Error: 'lon' is required.");
        }
        if (request.getType() == null || request.getType().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Error: 'type' is required.");
        }
        if (request.getClientTime() == null || request.getClientTime().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Error: 'clientTime' is required.");
        }

        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication()
                .getPrincipal();
        String emailId = userDetails.getUsername();

        String result = attendanceService.handleAttendanceToggle(
                emailId,
                request.getLat(),
                request.getLon(),
                request.getType(),
                request.getClientTime());

        return ResponseEntity.ok(result);
    }

    // @GetMapping("/status")
    // public ResponseEntity<?> getStatus() {
    // if (!isAuthenticated()) {
    // return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized.
    // Please provide a valid Bearer token.");
    // }

    // UserDetailsImpl userDetails = (UserDetailsImpl)
    // SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    // String emailId = userDetails.getUsername();

    // return ResponseEntity.ok(attendanceService.getCurrentStatus(emailId));
    // }

    private ResponseEntity<?> handleHistory(UnifiedActionRequest request) {
        if (!isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Unauthorized. Please provide a valid Bearer token.");
        }

        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication()
                .getPrincipal();
        String emailId = userDetails.getUsername();

        return ResponseEntity.ok(attendanceService.getHistory(emailId));
    }

    private ResponseEntity<?> handleLogout(UnifiedActionRequest request) {
        if (!isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Unauthorized. Please provide a valid Bearer token.");
        }
        // Since JWT is stateless, the client should discard the token.
        return ResponseEntity.ok("Logout successful. Please remove your token on the client side.");
    }

    private boolean isAuthenticated() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() && !auth.getPrincipal().equals("anonymousUser");
    }
}
