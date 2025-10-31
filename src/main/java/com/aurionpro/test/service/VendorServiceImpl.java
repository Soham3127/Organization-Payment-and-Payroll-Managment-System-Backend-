package com.aurionpro.test.service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.aurionpro.test.dto.VendorRequestDto;
import com.aurionpro.test.dto.VendorResponseDto;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.PStatus;
import com.aurionpro.test.entity.Role;
import com.aurionpro.test.entity.User;
import com.aurionpro.test.entity.Vendor;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.mapper.VendorMapper;
import com.aurionpro.test.repository.OrganizationRepository;
import com.aurionpro.test.repository.RoleRepository;
import com.aurionpro.test.repository.UserRepository;
import com.aurionpro.test.repository.VendorRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class VendorServiceImpl implements VendorService {

    private final VendorRepository vendorRepo;
    private final OrganizationRepository organizationRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final VendorMapper vendorMapper;

//    @Override
//    public VendorResponseDto registerVendor(VendorRequestDto requestDto) {
//        // Fetch organization
//        Organization organization = organizationRepository.findById(requestDto.getOrganizationId())
//                .orElseThrow(() -> new ResourceNotFound("Organization not found"));
//
//        // Fetch role
//        Role role = roleRepository.findByRoleName("VENDOR")
//                .orElseThrow(() -> new ResourceNotFound("Role not exists"));
//
//        // Create user with hashed password
//        User user = User.builder()
//                .email(requestDto.getVendorEmail())
//                .password(passwordEncoder.encode(requestDto.getPassword())) // store hashed
//                .status(PStatus.ACTIVE.name())
//                .build();
//        user.setRoles(Collections.singleton(role));
//        userRepository.save(user);
//
//        // Map DTO to entity
//        Vendor vendor = vendorMapper.toEntity(requestDto);
//        vendor.setUser(user);
//        vendor.setOrganization(organization);
//        vendor.setStatus(PStatus.ACTIVE);
//
//        Vendor savedVendor = vendorRepo.save(vendor);
//
//        // Map entity to DTO
//        VendorResponseDto responseDto = vendorMapper.toDto(savedVendor);
//
//        // Include the **plain password provided by user** in response
//        responseDto.setPassword(requestDto.getPassword());
//
//        return responseDto;
//    }
    
    @Override
    @Transactional // Make the method transactional
    public VendorResponseDto registerVendor(VendorRequestDto requestDto) {
        Organization organization = organizationRepository.findById(requestDto.getOrganizationId())
                .orElseThrow(() -> new ResourceNotFound("Organization not found"));

        Role role = roleRepository.findByRoleName("VENDOR")
                .orElseThrow(() -> new ResourceNotFound("Role 'VENDOR' not exists"));

        if (userRepository.existsByEmail(requestDto.getVendorEmail())) {
            throw new RuntimeException("Email already exists.");
        }

        // 1. Create the User, do not save yet.
        User user = User.builder()
                .email(requestDto.getVendorEmail())
                .password(passwordEncoder.encode(requestDto.getPassword()))
                .status(PStatus.ACTIVE.name())
                .build();
        user.setRoles(Collections.singleton(role));

        // 2. Create the Vendor from the mapper, do not save yet.
        Vendor vendor = vendorMapper.toEntity(requestDto);
        vendor.setOrganization(organization);
        vendor.setStatus(PStatus.ACTIVE);

        // 3. --- THE CRITICAL FIX: Establish the Bidirectional Link ---
        vendor.setUser(user); // Set the User on the Vendor
        user.setVendor(vendor); // Set the Vendor on the User

        // 4. Save the parent entity (User). Cascade should save the vendor.
        userRepository.save(user);

        VendorResponseDto responseDto = vendorMapper.toDto(vendor);
        responseDto.setPassword(requestDto.getPassword()); // For the email

        return responseDto;
    }

    @Override
    public List<VendorResponseDto> getAllVendorsByOrganization(Long organizationId) {
        return vendorRepo.findAll().stream()
                .filter(v -> v.getOrganization() != null && v.getOrganization().getOrgId().equals(organizationId))
                .map(vendorMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public VendorResponseDto getVendorById(Long vendorId) {
        Vendor vendor = vendorRepo.findById(vendorId)
                .orElseThrow(() -> new ResourceNotFound("Vendor not found with id " + vendorId));
        return vendorMapper.toDto(vendor);
    }
}
