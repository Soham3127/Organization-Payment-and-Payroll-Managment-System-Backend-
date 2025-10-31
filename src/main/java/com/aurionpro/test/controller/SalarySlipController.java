package com.aurionpro.test.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.aurionpro.test.dto.SalarySlipResponse;
import com.aurionpro.test.service.SalarySlipService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/slips")
@RequiredArgsConstructor
public class SalarySlipController {


private final SalarySlipService salarySlipService;

@GetMapping("/employee/{empId}")
public ResponseEntity<List<SalarySlipResponse>> getSalarySlipsByEmployee(@PathVariable Long empId) {
    return ResponseEntity.ok(salarySlipService.getSalarySlips(empId));
}

@GetMapping("/my")
@PreAuthorize("hasRole('EMPLOYEE')")
public ResponseEntity<List<SalarySlipResponse>> getMySalarySlips(Authentication auth) {
    return ResponseEntity.ok(salarySlipService.getMySalarySlips(auth));
}

}
