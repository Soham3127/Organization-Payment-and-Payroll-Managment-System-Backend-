package com.aurionpro.test.service;

import com.aurionpro.test.dto.MonthlyWorkRecordRequest;
import com.aurionpro.test.dto.MonthlyWorkRecordResponse;

public interface WorkRecordService {

    MonthlyWorkRecordResponse markMonthlyHours(MonthlyWorkRecordRequest request);
}
