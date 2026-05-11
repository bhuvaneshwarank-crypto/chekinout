// package com.checkinout.CheckInOut.controller;

// import java.io.ByteArrayInputStream;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.core.io.InputStreamResource;
// import org.springframework.http.HttpHeaders;
// import org.springframework.http.MediaType;
// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;

// import com.checkinout.CheckInOut.scheduler.MonthlyReportScheduler;
// import com.checkinout.CheckInOut.service.ExcelReportService;

// @RestController
// @RequestMapping("/api/reports")
// public class ReportController {

//     @Autowired
//     private ExcelReportService excelReportService;

//     @Autowired
//     private MonthlyReportScheduler monthlyReportScheduler;

//     // Endpoint to manually download the formatted Excel file right now
//     @GetMapping("/download")
//     public ResponseEntity<InputStreamResource> downloadExcelReport() {
//         ByteArrayInputStream stream = excelReportService.generateExcelReport();
        
//         HttpHeaders headers = new HttpHeaders();
//         headers.add("Content-Disposition", "attachment; filename=Manual_Attendance_Report.xlsx");
        
//         return ResponseEntity
//                 .ok()
//                 .headers(headers)
//                 .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
//                 .body(new InputStreamResource(stream));
//     }

//     // Endpoint to manually trigger the background email job immediately
//     @GetMapping("/test-email")
//     public ResponseEntity<String> testEmailReport() {
//         // Manually triggering the scheduled method
//         monthlyReportScheduler.generateAndSendReport();
//         return ResponseEntity.ok("Email trigger requested. Check your backend console logs and inbox.");
//     }
// }
