package com.aurionpro.test.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.aurionpro.test.dto.BulkEmployeeResponse;
import com.aurionpro.test.dto.EmployeeResponse;
import com.aurionpro.test.entity.Organization;

public interface EmployeeService {

    EmployeeResponse createEmployee(String name, String email, String password,
                                     String deptName, String roleName, MultipartFile kycDoc,Organization org);

    
    // List<BulkEmployeeResponse> bulkUpload(MultipartFile csvFile, MultipartFile zipFile, Long orgId);
    List<EmployeeResponse> getEmployeesByOrg(Long orgId);
    void deleteEmployee(Long empId, Organization org); 
    
    List<BulkEmployeeResponse> bulkUpload(MultipartFile csvFile, MultipartFile zipFile, Organization org);
 
}
    
    
    
    
    
  

    
