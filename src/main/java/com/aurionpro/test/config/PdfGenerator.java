package com.aurionpro.test.config;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import com.aurionpro.test.entity.Employee;
import com.aurionpro.test.entity.JobRole;
import com.aurionpro.test.entity.PaymentRecord;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

public class PdfGenerator {

    public static String generateSalarySlipPdf(Employee employee, PaymentRecord payment, String outputDir) {
        File dir = new File(outputDir);
        if (!dir.exists()) dir.mkdirs();

        String fileName = outputDir + "/salary_slip_emp_" + employee.getEmpId() +
                "_payment_" + payment.getPaymentId() + ".pdf";

        try (FileOutputStream fos = new FileOutputStream(new File(fileName))) {
            Document document = new Document();
            PdfWriter.getInstance(document, fos);
            document.open();

            JobRole jobRole = employee.getJobRole();

            document.add(new Paragraph("===================================="));
            document.add(new Paragraph("           SALARY SLIP              "));
            document.add(new Paragraph("===================================="));
            document.add(new Paragraph("Employee Name   : " + employee.getName()));
            document.add(new Paragraph("Employee ID     : " + employee.getEmpId()));
            document.add(new Paragraph("Department      : " + (jobRole != null && jobRole.getDepartment() != null 
                                        ? jobRole.getDepartment().getName() : "N/A")));
            document.add(new Paragraph("Job Role        : " + (jobRole != null ? jobRole.getRoleName() : "N/A")));
            document.add(new Paragraph("Month/Year      : " + payment.getMonth() + "/" + payment.getYear()));
            document.add(new Paragraph("--------------------------------------------------"));

            if (jobRole != null) {
                document.add(new Paragraph("Basic Salary    : ₹" + jobRole.getBasicSalary()));
                document.add(new Paragraph("HRA             : ₹" + jobRole.getHra()));
                document.add(new Paragraph("DA              : ₹" + jobRole.getDa()));
                document.add(new Paragraph("PF Deduction    : ₹" + jobRole.getPf()));
                document.add(new Paragraph("Allowances      : ₹" + jobRole.getAllowances()));
                document.add(new Paragraph("--------------------------------------------------"));
                double gross = safe(jobRole.getBasicSalary()) + safe(jobRole.getHra()) +
                               safe(jobRole.getDa()) + safe(jobRole.getAllowances());
                double net = gross - safe(jobRole.getPf());
                document.add(new Paragraph("Gross Salary    : ₹" + gross));
                document.add(new Paragraph("Net Salary      : ₹" + net));
            }

            document.add(new Paragraph("Amount Paid     : ₹" + payment.getAmount()));
            document.add(new Paragraph("Status          : " + payment.getStatus()));
            document.add(new Paragraph("===================================="));
            document.add(new Paragraph("This is a system-generated salary slip."));
            document.add(new Paragraph("===================================="));

            document.close();
        } catch (DocumentException | IOException e) {
            e.printStackTrace();
        }

        return fileName;
    }

    private static double safe(Double val) {
        return val == null ? 0.0 : val;
    }
}
