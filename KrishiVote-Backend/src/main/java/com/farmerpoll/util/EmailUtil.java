package com.farmerpoll.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring5.SpringTemplateEngine;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.util.Map;
import java.util.regex.Pattern;

@Component
public class EmailUtil {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
    );

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private SpringTemplateEngine templateEngine;

    @Value("${app.mail.from:noreply@farmerpoll.com}")
    private String fromEmail;

    @Value("${app.mail.from-name:Farmer Poll}")
    private String fromName;

    /**
     * Validate email format
     */
    public boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Send simple text email
     */
    public boolean sendSimpleEmail(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);

            mailSender.send(message);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Send HTML email
     */
    public boolean sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, fromName);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            return true;
        } catch (MessagingException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Send templated email
     */
    public boolean sendTemplatedEmail(String to, String subject, String templateName, Map<String, Object> variables) {
        try {
            Context context = new Context();
            context.setVariables(variables);

            String htmlContent = templateEngine.process(templateName, context);

            return sendHtmlEmail(to, subject, htmlContent);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Send welcome email
     */
    public boolean sendWelcomeEmail(String to, String userName) {
        Map<String, Object> variables = Map.of(
                "userName", userName,
                "appName", "Farmer Poll",
                "supportEmail", fromEmail
        );

        return sendTemplatedEmail(to, "Welcome to Farmer Poll!", "welcome-email", variables);
    }

    /**
     * Send email verification email
     */
    public boolean sendEmailVerificationEmail(String to, String userName, String verificationToken) {
        String verificationLink = generateVerificationLink(verificationToken);

        Map<String, Object> variables = Map.of(
                "userName", userName,
                "verificationLink", verificationLink,
                "appName", "Farmer Poll"
        );

        return sendTemplatedEmail(to, "Verify Your Email Address", "verification-email", variables);
    }

    /**
     * Send password reset email
     */
    public boolean sendPasswordResetEmail(String to, String userName, String resetToken) {
        String resetLink = generatePasswordResetLink(resetToken);

        Map<String, Object> variables = Map.of(
                "userName", userName,
                "resetLink", resetLink,
                "appName", "Farmer Poll"
        );

        return sendTemplatedEmail(to, "Reset Your Password", "password-reset-email", variables);
    }

    /**
     * Send poll notification email
     */
    public boolean sendPollNotificationEmail(String to, String userName, String pollTitle, String pollDescription, Long pollId) {
        String pollLink = generatePollLink(pollId);

        Map<String, Object> variables = Map.of(
                "userName", userName,
                "pollTitle", pollTitle,
                "pollDescription", pollDescription,
                "pollLink", pollLink,
                "appName", "Farmer Poll"
        );

        return sendTemplatedEmail(to, "New Poll: " + pollTitle, "poll-notification-email", variables);
    }

    /**
     * Send account verification email
     */
    public boolean sendAccountVerificationEmail(String to, String userName, boolean isVerified) {
        String subject = isVerified ? "Account Verified Successfully" : "Account Verification Required";
        String message = isVerified ?
                "Congratulations! Your account has been verified and you can now access all features." :
                "Your account requires verification. Please contact support for assistance.";

        Map<String, Object> variables = Map.of(
                "userName", userName,
                "message", message,
                "isVerified", isVerified,
                "appName", "Farmer Poll",
                "supportEmail", fromEmail
        );

        return sendTemplatedEmail(to, subject, "account-verification-email", variables);
    }

    /**
     * Send farmer verification email
     */
    public boolean sendFarmerVerificationEmail(String to, String userName, boolean isVerified, String reason) {
        String subject = isVerified ? "Farmer Profile Verified" : "Farmer Profile Verification Failed";
        String message = isVerified ?
                "Your farmer profile has been verified! You can now participate in polls and access farmer-specific features." :
                "Your farmer profile verification was unsuccessful. Please review and resubmit your documents.";

        Map<String, Object> variables = Map.of(
                "userName", userName,
                "message", message,
                "isVerified", isVerified,
                "reason", reason != null ? reason : "",
                "appName", "Farmer Poll",
                "supportEmail", fromEmail
        );

        return sendTemplatedEmail(to, subject, "farmer-verification-email", variables);
    }

    /**
     * Send bulk emails
     */
    public int sendBulkEmails(java.util.List<String> recipients, String subject, String templateName, Map<String, Object> variables) {
        int successCount = 0;

        for (String recipient : recipients) {
            if (sendTemplatedEmail(recipient, subject, templateName, variables)) {
                successCount++;
            }
        }

        return successCount;
    }

    /**
     * Send system notification email
     */
    public boolean sendSystemNotificationEmail(String to, String subject, String message) {
        Map<String, Object> variables = Map.of(
                "subject", subject,
                "message", message,
                "appName", "Farmer Poll",
                "timestamp", DateUtil.format(java.time.LocalDateTime.now(), "dd MMM yyyy HH:mm")
        );

        return sendTemplatedEmail(to, "[System] " + subject, "system-notification-email", variables);
    }

    /**
     * Extract username from email
     */
    public String extractUsernameFromEmail(String email) {
        if (!isValidEmail(email)) return null;
        return email.substring(0, email.indexOf("@"));
    }

    /**
     * Extract domain from email
     */
    public String extractDomainFromEmail(String email) {
        if (!isValidEmail(email)) return null;
        return email.substring(email.indexOf("@") + 1);
    }

    /**
     * Mask email for privacy
     */
    public String maskEmail(String email) {
        if (!isValidEmail(email)) return email;

        String[] parts = email.split("@");
        String username = parts[0];
        String domain = parts[1];

        String maskedUsername = username.length() > 2 ?
                username.charAt(0) + "***" + username.charAt(username.length() - 1) :
                username;

        return maskedUsername + "@" + domain;
    }

    /**
     * Generate email verification link
     */
    private String generateVerificationLink(String token) {
        return "http://localhost:3000/verify-email?token=" + token;
    }

    /**
     * Generate password reset link
     */
    private String generatePasswordResetLink(String token) {
        return "http://localhost:3000/reset-password?token=" + token;
    }

    /**
     * Generate poll link
     */
    private String generatePollLink(Long pollId) {
        return "http://localhost:3000/polls/" + pollId;
    }

    /**
     * Check if email domain is valid
     */
    public boolean isValidEmailDomain(String email) {
        if (!isValidEmail(email)) return false;

        String domain = extractDomainFromEmail(email);

        // Add domain validation logic here
        // For now, just check if domain has at least one dot
        return domain != null && domain.contains(".");
    }

    /**
     * Get email provider from email address
     */
    public String getEmailProvider(String email) {
        if (!isValidEmail(email)) return null;

        String domain = extractDomainFromEmail(email).toLowerCase();

        if (domain.contains("gmail")) return "Gmail";
        if (domain.contains("yahoo")) return "Yahoo";
        if (domain.contains("outlook") || domain.contains("hotmail")) return "Outlook";
        if (domain.contains("apple") || domain.contains("icloud")) return "iCloud";

        return "Other";
    }

    /**
     * Test email configuration
     */
    public boolean testEmailConfiguration() {
        try {
            mailSender.createMimeMessage();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
