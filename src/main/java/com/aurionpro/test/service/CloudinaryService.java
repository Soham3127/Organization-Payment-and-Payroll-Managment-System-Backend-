package com.aurionpro.test.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Map;

@Service
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public CloudinaryService(
            @Value("${cloudinary.cloud_name}") String cloudName,
            @Value("${cloudinary.api_key}") String apiKey,
            @Value("${cloudinary.api_secret}") String apiSecret) {

        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true
        ));
    }

    // Upload MultipartFile (existing method)
    public String uploadFile(MultipartFile file, String folderName) {
        try {
            Map<String, Object> uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", folderName,
                            "resource_type", "raw",        // ✅ Critical for PDFs
                            "use_filename", true,
                            "unique_filename", false,
                            "access_mode", "public"
                    )
            );
            return uploadResult.get("secure_url").toString();  // ✅ return URL that opens in browser
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file to Cloudinary: " + e.getMessage(), e);
        }
    }

    // Upload File (existing method)
    public String uploadFile(File file) {
        try {
            Map<String, Object> uploadResult = cloudinary.uploader().upload(
                    file,
                    ObjectUtils.asMap(
                            "folder", "salary_slips",
                            "resource_type", "raw",        // ✅ Critical for PDFs
                            "use_filename", true,
                            "unique_filename", false,
                            "access_mode", "public"
                    )
            );
            return uploadResult.get("secure_url").toString();  // ✅ return URL that opens in browser
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file to Cloudinary: " + e.getMessage(), e);
        }
    }
    
//    public String uploadFile(byte[] fileBytes, String originalFilename, String folderName) {
//        try {
//            Map<String, Object> uploadResult = cloudinary.uploader().upload(
//                    fileBytes,
//                    ObjectUtils.asMap(
//                            "folder", folderName,
//                            "resource_type", "raw",
//                            "public_id", originalFilename, // Use the original filename as the public ID
//                            "overwrite", true, // Overwrite if a file with the same name exists
//                            "access_mode", "public"
//                    )
//            );
//            return uploadResult.get("secure_url").toString();
//        } catch (IOException e) {
//            throw new RuntimeException("Failed to upload file bytes to Cloudinary: " + e.getMessage(), e);
//        }
//    }
    
//    public String uploadFile(byte[] fileBytes, String originalFilename, String folderName) {
//        try {
//            // --- FIX 1: Remove the file extension from the public_id ---
//            // This prevents Cloudinary from sanitizing the '.' character.
//            // "peter_jones_license.pdf" becomes "peter_jones_license"
//            String publicIdWithoutExtension = originalFilename.contains(".")
//                    ? originalFilename.substring(0, originalFilename.lastIndexOf('.'))
//                    : originalFilename;
//
//            Map<String, Object> uploadResult = cloudinary.uploader().upload(
//                    fileBytes,
//                    ObjectUtils.asMap(
//                            "folder", folderName,
//                            "resource_type", "raw",
//                            "public_id", publicIdWithoutExtension, // Use the sanitized public_id
//                            "overwrite", true,
//                            "access_mode", "public"
//                    )
//            );
//
//            // Get the standard URL from Cloudinary. It will NOT have the .pdf extension.
//            // e.g., .../upload/v12345/employee_kyc_docs/peter_jones_license
//            String secureUrl = uploadResult.get("secure_url").toString();
//
//            // --- FIX 2: Manually append the original filename to the download URL ---
//            final String uploadMarker = "/upload/";
//            int uploadIndex = secureUrl.indexOf(uploadMarker);
//
//            if (uploadIndex != -1) {
//                String baseUrl = secureUrl.substring(0, uploadIndex + uploadMarker.length());
//                String versionAndFolder = secureUrl.substring(uploadIndex + uploadMarker.length());
//
//                // Find the last part of the URL (the public_id we just uploaded)
//                String uploadedPublicId = versionAndFolder.substring(versionAndFolder.lastIndexOf('/') + 1);
//
//                // Construct the final URL with the download flag and the ORIGINAL filename
//                String downloadUrl = baseUrl + "fl_attachment/" + versionAndFolder.replace(uploadedPublicId, originalFilename);
//                
//                System.out.println("Generated Definitive Download URL: " + downloadUrl); // For debugging
//                return downloadUrl;
//            }
//
//            // Fallback just in case
//            return secureUrl + "/" + originalFilename;
//
//        } catch (IOException e) {
//            throw new RuntimeException("Failed to upload file bytes to Cloudinary: " + e.getMessage(), e);
//        }
//    }
    
    public String uploadFile(byte[] fileBytes, String originalFilename, String folderName) {
        try {
            String publicIdWithoutExtension = originalFilename.contains(".")
                    ? originalFilename.substring(0, originalFilename.lastIndexOf('.'))
                    : originalFilename;

            Map<String, Object> uploadResult = cloudinary.uploader().upload(
                    fileBytes,
                    ObjectUtils.asMap(
                            "folder", folderName,
                            "resource_type", "raw",
                            "public_id", publicIdWithoutExtension,
                            "overwrite", true
                    )
            );

            String secureUrl = uploadResult.get("secure_url").toString();
            // ✅ Safe, correct download URL
            return secureUrl.replace("/upload/", "/upload/fl_attachment/");

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file to Cloudinary: " + e.getMessage(), e);
        }
    }

}

