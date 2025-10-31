package com.aurionpro.test.service;

import java.util.List;

import com.aurionpro.test.dto.InitiatePayrollRequest;
import com.aurionpro.test.dto.PayrollBatchResponse;
import com.aurionpro.test.entity.Organization;

public interface PayrollService {
	PayrollBatchResponse initiatePayroll(InitiatePayrollRequest request,Organization org);
    List<PayrollBatchResponse> getPayrollBatches(Long orgId);
    PayrollBatchResponse getBatchRecords(Long batchId);
    PayrollBatchResponse approveBatch(Long batchId);
    PayrollBatchResponse rejectBatch(Long batchId, String reason);
    PayrollBatchResponse getBatchByOrg(Long batchId, Long orgId);

}
