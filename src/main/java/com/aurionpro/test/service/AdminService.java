package com.aurionpro.test.service;

import java.util.List;

import com.aurionpro.test.dto.ApprovalResponse;
import com.aurionpro.test.dto.PayrollBatchResponse;
import com.aurionpro.test.dto.PendingEmployeeResponse;
import com.aurionpro.test.dto.PendingOrganizationResponse;

public interface AdminService {
List<PendingOrganizationResponse> getPendingOrganizations();
ApprovalResponse apporveOrganization(Long orgId);
ApprovalResponse rejectOrganization(Long orgId);


List<PendingEmployeeResponse> getPendingEmployees(Long orgId);
ApprovalResponse approveEmployee(Long empId);
ApprovalResponse rejectEmployee(Long empId,String reason);
PayrollBatchResponse approveBatch(Long batchId);
PayrollBatchResponse rejectBatch(Long batchId,String reason);
}
