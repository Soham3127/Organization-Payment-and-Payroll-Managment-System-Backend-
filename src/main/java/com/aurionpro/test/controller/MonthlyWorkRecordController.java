//package com.aurionpro.test.controller;
//
//import java.util.Map;
//
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import com.aurionpro.test.entity.Employee;
//import com.aurionpro.test.entity.MonthlyWorkRecord;
//import com.aurionpro.test.exception.ResourceNotFound;
//import com.aurionpro.test.repository.EmployeeRepository;
//import com.aurionpro.test.repository.MonthlyWorkRecordRepository;
//
//import lombok.RequiredArgsConstructor;
//
//@RestController
//@RequestMapping("/api/work-records")
//@RequiredArgsConstructor
//public class MonthlyWorkRecordController {
//
//    private final MonthlyWorkRecordRepository monthlyWorkRecordRepository;
//    private final EmployeeRepository employeeRepository;
//
//    @PostMapping("/mark")
//    public ResponseEntity<?> recordHours(@RequestParam Long empId,
//                                         @RequestParam int month,
//                                         @RequestParam int year,
//                                         @RequestParam double totalHoursWorked) {
//
//        Employee emp = employeeRepository.findById(empId)
//                .orElseThrow(() -> new ResourceNotFound("Employee not found"));
//
//        MonthlyWorkRecord record = monthlyWorkRecordRepository
//                .findByEmployee_EmpIdAndMonthAndYear(empId, month, year)
//                .orElse(MonthlyWorkRecord.builder()
//                        .employee(emp)
//                        .month(month)
//                        .year(year)
//                        .build());
//
//        record.setTotalHoursWorked(totalHoursWorked);
//        monthlyWorkRecordRepository.save(record);
//
//        return ResponseEntity.ok(Map.of(
//                "success", true,
//                "message", "Working hours recorded successfully",
//                "empId", empId,
//                "month", month,
//                "year", year,
//                "hours", totalHoursWorked
//        ));
//    }
//}
