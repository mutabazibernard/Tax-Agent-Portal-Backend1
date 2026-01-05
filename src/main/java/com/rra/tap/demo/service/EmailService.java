package com.rra.tap.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendWelcomeEmail(String to, String fullName, String username, String temporaryPassword, String licenseId) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("Welcome to RRA Tax Agent Portal - Your Account is Ready!");

            String htmlContent = buildWelcomeEmailHtml(fullName, username, temporaryPassword, licenseId);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            System.out.println("Welcome email sent successfully to: " + to);
        } catch (MessagingException e) {
            System.err.println("Failed to send welcome email to: " + to);
            e.printStackTrace();
            throw new RuntimeException("Failed to send welcome email", e);
        }
    }

    public void sendApplicationStatusEmail(String to, String fullName, String status, String reason) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("License Application Status Update - RRA Tax Agent Portal");

            String htmlContent = buildStatusEmailHtml(fullName, status, reason);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            System.out.println("Status email sent successfully to: " + to);
        } catch (MessagingException e) {
            System.err.println("Failed to send status email to: " + to);
            e.printStackTrace();
        }
    }

    private String buildWelcomeEmailHtml(String fullName, String username, String temporaryPassword, String licenseId) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background-color: #007A4D; color: white; padding: 20px; text-align: center; }
                    .content { background-color: #f9f9f9; padding: 30px; border: 1px solid #ddd; }
                    .credentials { background-color: #fff; padding: 15px; border-left: 4px solid #007A4D; margin: 20px 0; }
                    .button { display: inline-block; padding: 12px 30px; background-color: #007A4D; color: white; text-decoration: none; border-radius: 5px; margin: 20px 0; }
                    .warning { background-color: #fff3cd; border-left: 4px solid #ffc107; padding: 15px; margin: 20px 0; }
                    .footer { text-align: center; padding: 20px; color: #666; font-size: 12px; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>Welcome to RRA Tax Agent Portal</h1>
                    </div>
                    <div class="content">
                        <h2>Dear %s,</h2>
                        <p>Congratulations! Your tax agent license application has been <strong>approved</strong>.</p>
                        
                        <div class="credentials">
                            <h3>Your License Details:</h3>
                            <ul>
                                <li><strong>License ID:</strong> %s</li>
                                <li><strong>Status:</strong> Active</li>
                                <li><strong>Valid From:</strong> Today</li>
                            </ul>
                        </div>

                        <div class="credentials">
                            <h3>Login Credentials:</h3>
                            <ul>
                                <li><strong>Portal URL:</strong> <a href="http://localhost:3000">http://localhost:3000</a></li>
                                <li><strong>Username:</strong> %s</li>
                                <li><strong>Temporary Password:</strong> <code style="background: #f0f0f0; padding: 5px 10px; border-radius: 3px;">%s</code></li>
                            </ul>
                        </div>

                        <div class="warning">
                            <strong>⚠️ IMPORTANT:</strong> Please change your password immediately after your first login for security purposes.
                        </div>

                        <h3>Next Steps:</h3>
                        <ol>
                            <li>Visit the portal and login with your credentials</li>
                            <li>Change your temporary password</li>
                            <li>Complete your profile setup</li>
                            <li>Start managing your clients</li>
                        </ol>

                        <center>
                            <a href="http://localhost:3000" class="button">Login to Portal</a>
                        </center>

                        <p>If you have any questions or need assistance, please contact RRA support.</p>
                        
                        <p>Best regards,<br>
                        <strong>Rwanda Revenue Authority</strong><br>
                        Tax Agent Licensing Department</p>
                    </div>
                    <div class="footer">
                        <p>This is an automated email. Please do not reply to this message.</p>
                        <p>&copy; 2025 Rwanda Revenue Authority. All rights reserved.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(fullName, licenseId, username, temporaryPassword);
    }

    private String buildStatusEmailHtml(String fullName, String status, String reason) {
        String statusColor = status.equalsIgnoreCase("APPROVED") ? "#007A4D" : "#D32F2F";
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background-color: %s; color: white; padding: 20px; text-align: center; }
                    .content { background-color: #f9f9f9; padding: 30px; border: 1px solid #ddd; }
                    .footer { text-align: center; padding: 20px; color: #666; font-size: 12px; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>License Application Status Update</h1>
                    </div>
                    <div class="content">
                        <h2>Dear %s,</h2>
                        <p>Your tax agent license application has been <strong>%s</strong>.</p>
                        <p>%s</p>
                        <p>If you have any questions, please contact RRA support.</p>
                        <p>Best regards,<br><strong>Rwanda Revenue Authority</strong></p>
                    </div>
                    <div class="footer">
                        <p>&copy; 2025 Rwanda Revenue Authority. All rights reserved.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(statusColor, fullName, status, reason);
    }
}
