package com.aurionpro.test.service;

import java.util.List;

import org.springframework.security.core.Authentication;

import com.aurionpro.test.dto.SalarySlipResponse;
import com.aurionpro.test.entity.SalarySlipGrievance;

public interface SalarySlipService {
	  List<SalarySlipResponse> getSalarySlips(Long empId);
	  List<SalarySlipResponse> getMySalarySlips(Authentication authentication);
	 

	 // SalarySlipResponse createSalarySlip(Long empId, int month, int year, MultipartFile pdfFile);
}
