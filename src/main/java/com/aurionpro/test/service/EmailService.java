package com.aurionpro.test.service;

import java.io.File;

import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendSimpleEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        message.setFrom("dishapatil720@gmail.com"); // ✅ optional, but good practice
        mailSender.send(message);
        System.out.println("simple mail working");
    }

    public void sendEmailWithAttachment(String to, String subject, String body, String attachmentPath) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom("dishapatil720@gmail.com");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true); // HTML enabled

            // ✅ Only attach file if the path is valid
            if (attachmentPath != null && !attachmentPath.isBlank()) {
                File file = new File(attachmentPath);
                if (file.exists() && file.isFile()) {
                    FileSystemResource resource = new FileSystemResource(file);
                    helper.addAttachment(resource.getFilename(), resource);
                } else {
                    System.err.println("⚠️ Attachment file not found or invalid: " + attachmentPath);
                }
            }

            mailSender.send(message);
            System.out.println("✅ Email sent successfully to: " + to);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to send email with attachment: " + e.getMessage(), e);
        }
    }
}
