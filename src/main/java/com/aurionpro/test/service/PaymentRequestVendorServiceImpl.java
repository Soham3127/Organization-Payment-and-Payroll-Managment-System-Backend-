package com.aurionpro.test.service;

import com.aurionpro.test.dto.PaymentRequestVendorDto;
import com.aurionpro.test.dto.PaymentResponseVendorDto;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.PStatus;
import com.aurionpro.test.entity.PaymentRequestVendor;
import com.aurionpro.test.entity.User;
import com.aurionpro.test.entity.Vendor;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.mapper.PaymentRequestVendorMapper;
import com.aurionpro.test.repository.OrganizationRepository;
import com.aurionpro.test.repository.PaymentRequestVendorRepository;
import com.aurionpro.test.repository.UserRepository;
import com.aurionpro.test.repository.VendorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentRequestVendorServiceImpl implements PaymentRequestVendorService {

    private final PaymentRequestVendorRepository paymentRepo;
    private final OrganizationRepository orgRepo;
    private final VendorRepository vendorRepo;
    private final UserRepository userRepo;

//    @Override
//    public PaymentResponseVendorDto createPaymentRequest(PaymentRequestVendorDto dto, String userEmail) {
//        User user = userRepo.findByEmail(userEmail)
//                .orElseThrow(() -> new ResourceNotFound("User not found"));
//
//        Vendor vendor = user.getVendor();
//        if (vendor == null) throw new RuntimeException("Only vendors can create payment requests");
//
//        Organization org = vendor.getOrganization();
//        if (org == null) throw new RuntimeException("Vendor not associated with any organization");
//
//        PaymentRequestVendor request = PaymentRequestVendorMapper.toEntity(dto, org, vendor);
//        PaymentRequestVendor saved = paymentRepo.save(request);
//
//        return PaymentRequestVendorMapper.toDto(saved);
//    }
    @Override
    public PaymentResponseVendorDto createPaymentRequest(PaymentRequestVendorDto dto, String userEmail) {
        User user = userRepo.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFound("User not found for payment creation"));

        Vendor vendor = user.getVendor();
        if (vendor == null) {
            throw new RuntimeException("CRITICAL: Logged-in user is not a vendor and cannot create payment requests.");
        }

        Organization org = vendor.getOrganization();
        if (org == null) {
            throw new RuntimeException("Vendor is not associated with any organization.");
        }

        PaymentRequestVendor request = PaymentRequestVendorMapper.toEntity(dto, org, vendor);
        request.setStatus(PStatus.PENDING); // Ensure status is PENDING
        PaymentRequestVendor saved = paymentRepo.save(request);

        return PaymentRequestVendorMapper.toDto(saved);
    }
//    @Override
//    public List<PaymentResponseVendorDto> getPaymentsForVendor(Long vendorId) {
//        return paymentRepo.findByVendor_VendorId(vendorId)
//                .stream().map(PaymentRequestVendorMapper::toDto)
//                .collect(Collectors.toList());
//    }
    @Override
    public List<PaymentResponseVendorDto> getPaymentsForVendor(String userEmail) {
        // Find the vendor associated with the logged-in user's email
        User user = userRepo.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFound("User not found for payment history"));
        Vendor vendor = user.getVendor();
        if (vendor == null) {
            throw new RuntimeException("User is not a vendor.");
        }

        // CRITICAL: Fetch ALL payment requests for this vendor's ID from the repository
        List<PaymentRequestVendor> payments = paymentRepo.findByVendor_VendorId(vendor.getVendorId());
        
        // Map the full list to DTOs and return it
        return payments.stream()
                .map(PaymentRequestVendorMapper::toDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<PaymentResponseVendorDto> getPaymentsForOrganization(Long organizationId) {
        return paymentRepo.findByOrganization_OrgId(organizationId)
                .stream().map(PaymentRequestVendorMapper::toDto)
                .collect(Collectors.toList());
    }

//    @Override
//    public List<PaymentResponseVendorDto> getPendingPaymentsForOrganization(Long organizationId) {
//        return paymentRepo.findByOrganization_OrgIdAndStatus(organizationId, PStatus.PENDING)
//                .stream().map(PaymentRequestVendorMapper::toDto)
//                .collect(Collectors.toList());
//    }
    @Override
    public List<PaymentResponseVendorDto> getPendingPaymentsForOrganization(Long organizationId) {
        // CORRECTED LOGIC: Find all payments for the org that have the status PENDING.
        List<PaymentRequestVendor> payments = paymentRepo.findByOrganization_OrgIdAndStatus(organizationId, PStatus.PENDING);
        
        return payments.stream()
                .map(PaymentRequestVendorMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public PaymentResponseVendorDto approvePaymentOrg(Long paymentId) {
        PaymentRequestVendor payment = paymentRepo.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFound("Payment not found"));
        payment.setStatus(PStatus.ORG_APPROVED);
        return PaymentRequestVendorMapper.toDto(paymentRepo.save(payment));
    }

//    @Override
//    public PaymentResponseVendorDto rejectPaymentOrg(Long paymentId, String reason) {
//        PaymentRequestVendor payment = paymentRepo.findById(paymentId)
//                .orElseThrow(() -> new ResourceNotFound("Payment not found"));
//        payment.setStatus(PStatus.REJECTED);
//       // payment.setReason(reason);
//        PaymentResponseVendorDto res= PaymentRequestVendorMapper.toDto(paymentRepo.save(payment));
//        res.setReason(reason);
//        return res;
//    }
    @Override
    public PaymentResponseVendorDto rejectPaymentOrg(Long paymentId, String reason) {
        PaymentRequestVendor payment = paymentRepo.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFound("Payment not found"));
        
        payment.setStatus(PStatus.REJECTED);
        
        
        paymentRepo.save(payment);
        
        PaymentResponseVendorDto responseDto = PaymentRequestVendorMapper.toDto(payment);
   
        payment.setReason(reason);
        
        return responseDto;
    }

    @Override
    public List<PaymentResponseVendorDto> getPendingPaymentsForBank() {
    	System.out.println("working");
        return paymentRepo.findByStatus(PStatus.ORG_APPROVED) 
                .stream().map(PaymentRequestVendorMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public PaymentResponseVendorDto approvePaymentBank(Long paymentId) {
    	
        PaymentRequestVendor payment = paymentRepo.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFound("Payment not found"));
        payment.setStatus(PStatus.PAID);
        return PaymentRequestVendorMapper.toDto(paymentRepo.save(payment));
    }

//    @Override
//    public PaymentResponseVendorDto rejectPaymentBank(Long paymentId, String reason) {
//        PaymentRequestVendor payment = paymentRepo.findById(paymentId)
//                .orElseThrow(() -> new ResourceNotFound("Payment not found"));
//        payment.setStatus(PStatus.BANK_REJECTED);
//        PaymentResponseVendorDto res= PaymentRequestVendorMapper.toDto(paymentRepo.save(payment));
//        res.setReason(reason);
//        return res;
//    }
    @Override
    public PaymentResponseVendorDto rejectPaymentBank(Long paymentId, String reason) {
        PaymentRequestVendor payment = paymentRepo.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFound("Payment not found"));
        
        payment.setStatus(PStatus.BANK_REJECTED);
        
       
        paymentRepo.save(payment);

      
        PaymentResponseVendorDto responseDto = PaymentRequestVendorMapper.toDto(payment);
   
        payment.setReason(reason);
        
        return responseDto;
    }
//	@Override
//	public List<PaymentResponseVendorDto> getPaymentsForVendor(Long vendorId) {
//		// TODO Auto-generated method stub
//		return null;
//	}

	
}
