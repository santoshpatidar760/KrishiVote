package com.farmerpoll.service.impl;

import com.farmerpoll.entity.User;
import com.farmerpoll.entity.Farmer;
import com.farmerpoll.entity.Poll;
import com.farmerpoll.service.interfaces.EmailService;
import com.farmerpoll.service.interfaces.CacheService;
import com.farmerpoll.exception.EmailServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Async;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.StringUtils;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender javaMailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Autowired
    private CacheService cacheService;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.name:Farmer Poll}")
    private String appName;

    @Value("${app.url:http://localhost:3000}")
    private String appUrl;

    @Value("${app.support.email:support@farmerpoll.com}")
    private String supportEmail;

    @Value("${email.templates.enabled:true}")
    private boolean templatesEnabled;

    // Email rate limiting
    private static final String EMAIL_RATE_LIMIT_KEY = "email_rate_limit_";
    private static final int MAX_EMAILS_PER_HOUR = 50;

    // Email templates cache
    private static final String TEMPLATE_CACHE_KEY = "email_template_";

    @Override
    public boolean sendSimpleEmail(String to, String subject, String body) {
        try {
            // Rate limiting check
            if (!checkRateLimit(to)) {
                throw new EmailServiceException("Email rate limit exceeded for: " + to);
            }

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            message.setSentDate(new Date());

            javaMailSender.send(message);

            // Update rate limit counter
            updateRateLimit(to);

            return true;
        } catch (Exception e) {
            throw new EmailServiceException("Failed to send simple email to: " + to, e);
        }
    }

    @Override
    public boolean sendHtmlEmail(String to, String subject, String htmlBody) {
        try {
            if (!checkRateLimit(to)) {
                throw new EmailServiceException("Email rate limit exceeded for: " + to);
            }

            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            helper.setSentDate(new Date());

            javaMailSender.send(message);
            updateRateLimit(to);

            return true;
        } catch (MessagingException e) {
            throw new EmailServiceException("Failed to send HTML email to: " + to, e);
        }
    }

    @Override
    public boolean sendTemplatedEmail(String to, String subject, String templateName, Map<String, Object> variables) {
        try {
            if (!templatesEnabled) {
                return sendSimpleEmail(to, subject, variables.getOrDefault("message", "").toString());
            }

            // Get or build template
            String htmlContent = getEmailTemplate(templateName, variables);

            return sendHtmlEmail(to, subject, htmlContent);
        } catch (Exception e) {
            throw new EmailServiceException("Failed to send templated email to: " + to, e);
        }
    }

    @Override
    @Async("emailTaskExecutor")
    public CompletableFuture<Boolean> sendEmailAsync(String to, String subject, String body) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return sendSimpleEmail(to, subject, body);
            } catch (Exception e) {
                return false;
            }
        });
    }

    @Override
    @Async("emailTaskExecutor")
    public CompletableFuture<Boolean> sendBulkEmailAsync(List<String> recipients, String subject, String body) {
        return CompletableFuture.supplyAsync(() -> {
            int successCount = 0;
            for (String recipient : recipients) {
                try {
                    if (sendSimpleEmail(recipient, subject, body)) {
                        successCount++;
                    }
                    // Small delay to avoid overwhelming the mail server
                    Thread.sleep(100);
                } catch (Exception e) {
                    // Log error but continue with other recipients
                }
            }
            return successCount > 0;
        });
    }

    @Override
    public boolean sendWelcomeEmail(User user) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userName", user.getFullName());
        variables.put("userEmail", user.getEmail());
        variables.put("appName", appName);
        variables.put("appUrl", appUrl);
        variables.put("loginUrl", appUrl + "/login");
        variables.put("supportEmail", supportEmail);

        String subject = "Welcome to " + appName + "!";

        return sendTemplatedEmail(user.getEmail(), subject, "welcome", variables);
    }

    @Override
    public boolean sendEmailVerification(User user, String verificationToken) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userName", user.getFullName());
        variables.put("appName", appName);
        variables.put("verificationUrl", appUrl + "/verify-email?token=" + verificationToken);
        variables.put("supportEmail", supportEmail);
        variables.put("expiryHours", 24);

        String subject = "Verify Your Email Address - " + appName;

        return sendTemplatedEmail(user.getEmail(), subject, "email-verification", variables);
    }

    @Override
    public boolean sendPasswordResetEmail(User user, String resetToken) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userName", user.getFullName());
        variables.put("appName", appName);
        variables.put("resetUrl", appUrl + "/reset-password?token=" + resetToken);
        variables.put("supportEmail", supportEmail);
        variables.put("expiryHours", 2);

        String subject = "Reset Your Password - " + appName;

        return sendTemplatedEmail(user.getEmail(), subject, "password-reset", variables);
    }

    @Override
    public boolean sendPasswordChangeConfirmation(User user) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userName", user.getFullName());
        variables.put("appName", appName);
        variables.put("changeTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' HH:mm")));
        variables.put("supportEmail", supportEmail);
        variables.put("securityUrl", appUrl + "/security");

        String subject = "Password Changed Successfully - " + appName;

        return sendTemplatedEmail(user.getEmail(), subject, "password-changed", variables);
    }

    @Override
    public boolean sendFarmerVerificationEmail(User user, boolean isApproved, String reason) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userName", user.getFullName());
        variables.put("appName", appName);
        variables.put("isApproved", isApproved);
        variables.put("reason", reason);
        variables.put("appUrl", appUrl);
        variables.put("supportEmail", supportEmail);

        if (isApproved) {
            variables.put("dashboardUrl", appUrl + "/dashboard");
            variables.put("pollsUrl", appUrl + "/polls");
        } else {
            variables.put("reapplyUrl", appUrl + "/farmer/register");
        }

        String subject = isApproved ?
                "Farmer Verification Approved - " + appName :
                "Farmer Verification Status - " + appName;

        String template = isApproved ? "farmer-verification-approved" : "farmer-verification-rejected";

        return sendTemplatedEmail(user.getEmail(), subject, template, variables);
    }

    @Override
    public boolean sendPollNotificationEmail(User user, Poll poll, String notificationType) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userName", user.getFullName());
        variables.put("appName", appName);
        variables.put("pollTitle", poll.getTitle());
        variables.put("pollDescription", poll.getDescription());
        variables.put("pollQuestion", poll.getQuestion());
        variables.put("pollUrl", appUrl + "/polls/" + poll.getId());
        variables.put("notificationType", notificationType);

        String subject;
        String template;

        switch (notificationType.toLowerCase()) {
            case "poll_started":
                subject = "New Poll: " + poll.getTitle();
                template = "poll-started";
                variables.put("endDate", poll.getEndDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' HH:mm")));
                break;
            case "poll_ending":
                subject = "Poll Ending Soon: " + poll.getTitle();
                template = "poll-ending";
                variables.put("endDate", poll.getEndDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' HH:mm")));
                break;
            case "poll_ended":
                subject = "Poll Results: " + poll.getTitle();
                template = "poll-ended";
                variables.put("resultsUrl", appUrl + "/polls/" + poll.getId() + "/results");
                break;
            default:
                subject = "Poll Update: " + poll.getTitle();
                template = "poll-notification";
        }

        return sendTemplatedEmail(user.getEmail(), subject, template, variables);
    }

    @Override
    public boolean sendVoteConfirmationEmail(User user, Poll poll, String optionText) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userName", user.getFullName());
        variables.put("appName", appName);
        variables.put("pollTitle", poll.getTitle());
        variables.put("optionText", optionText);
        variables.put("pollUrl", appUrl + "/polls/" + poll.getId());
        variables.put("voteTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' HH:mm")));
        variables.put("supportEmail", supportEmail);

        String subject = "Vote Confirmation - " + poll.getTitle();

        return sendTemplatedEmail(user.getEmail(), subject, "vote-confirmation", variables);
    }

    @Override
    public boolean sendWeeklyDigestEmail(User user, Map<String, Object> digestData) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userName", user.getFullName());
        variables.put("appName", appName);
        variables.put("appUrl", appUrl);
        variables.put("weekStartDate", LocalDateTime.now().minusWeeks(1).format(DateTimeFormatter.ofPattern("MMM dd")));
        variables.put("weekEndDate", LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));

        // Add digest data
        variables.put("newPolls", digestData.getOrDefault("newPolls", new ArrayList<>()));
        variables.put("popularPolls", digestData.getOrDefault("popularPolls", new ArrayList<>()));
        variables.put("trendingCrops", digestData.getOrDefault("trendingCrops", new ArrayList<>()));
        variables.put("userStats", digestData.getOrDefault("userStats", new HashMap<>()));
        variables.put("recommendations", digestData.getOrDefault("recommendations", new ArrayList<>()));

        variables.put("unsubscribeUrl", appUrl + "/unsubscribe?email=" + user.getEmail());

        String subject = "Your Weekly Farming Digest - " + appName;

        return sendTemplatedEmail(user.getEmail(), subject, "weekly-digest", variables);
    }

    @Override
    public boolean sendAccountSuspensionEmail(User user, String reason) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userName", user.getFullName());
        variables.put("appName", appName);
        variables.put("suspensionReason", reason);
        variables.put("supportEmail", supportEmail);
        variables.put("appealUrl", appUrl + "/appeal");
        variables.put("suspensionDate", LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));

        String subject = "Account Suspended - " + appName;

        return sendTemplatedEmail(user.getEmail(), subject, "account-suspended", variables);
    }

    @Override
    public boolean sendAccountReactivationEmail(User user) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userName", user.getFullName());
        variables.put("appName", appName);
        variables.put("loginUrl", appUrl + "/login");
        variables.put("dashboardUrl", appUrl + "/dashboard");
        variables.put("supportEmail", supportEmail);
        variables.put("reactivationDate", LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));

        String subject = "Account Reactivated - " + appName;

        return sendTemplatedEmail(user.getEmail(), subject, "account-reactivated", variables);
    }

    @Override
    public boolean sendCustomEmail(String to, String subject, String templateName, Map<String, Object> data) {
        Map<String, Object> variables = new HashMap<>(data);
        variables.put("appName", appName);
        variables.put("appUrl", appUrl);
        variables.put("supportEmail", supportEmail);

        return sendTemplatedEmail(to, subject, templateName, variables);
    }

    @Override
    public boolean sendSystemNotificationEmail(List<String> recipients, String subject, String message, String priority) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("appName", appName);
        variables.put("message", message);
        variables.put("priority", priority);
        variables.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' HH:mm")));
        variables.put("supportEmail", supportEmail);

        boolean allSent = true;
        for (String recipient : recipients) {
            try {
                boolean sent = sendTemplatedEmail(recipient, subject, "system-notification", variables);
                if (!sent) {
                    allSent = false;
                }
                // Small delay between sends
                Thread.sleep(50);
            } catch (Exception e) {
                allSent = false;
            }
        }

        return allSent;
    }

    @Override
    public boolean sendPollReminderEmail(User user, Poll poll) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userName", user.getFullName());
        variables.put("appName", appName);
        variables.put("pollTitle", poll.getTitle());
        variables.put("pollDescription", poll.getDescription());
        variables.put("pollQuestion", poll.getQuestion());
        variables.put("pollUrl", appUrl + "/polls/" + poll.getId());
        variables.put("endDate", poll.getEndDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' HH:mm")));
        variables.put("timeRemaining", calculateTimeRemaining(poll.getEndDate()));

        String subject = "Reminder: Vote on " + poll.getTitle();

        return sendTemplatedEmail(user.getEmail(), subject, "poll-reminder", variables);
    }

    @Override
    public boolean sendSecurityAlertEmail(User user, String alertType, String details) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userName", user.getFullName());
        variables.put("appName", appName);
        variables.put("alertType", alertType);
        variables.put("alertDetails", details);
        variables.put("alertTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' HH:mm z")));
        variables.put("securityUrl", appUrl + "/security");
        variables.put("supportEmail", supportEmail);

        String subject = "Security Alert - " + appName;

        return sendTemplatedEmail(user.getEmail(), subject, "security-alert", variables);
    }

    @Override
    public boolean sendNewsletterEmail(List<String> recipients, String subject, String content, Map<String, Object> data) {
        Map<String, Object> variables = new HashMap<>(data);
        variables.put("appName", appName);
        variables.put("content", content);
        variables.put("appUrl", appUrl);
        variables.put("newsletterDate", LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));

        boolean allSent = true;
        for (String recipient : recipients) {
            try {
                variables.put("unsubscribeUrl", appUrl + "/unsubscribe?email=" + recipient);
                boolean sent = sendTemplatedEmail(recipient, subject, "newsletter", variables);
                if (!sent) {
                    allSent = false;
                }
                Thread.sleep(100); // Rate limiting
            } catch (Exception e) {
                allSent = false;
            }
        }

        return allSent;
    }

    @Override
    public CompletableFuture<Boolean> sendEmailWithAttachmentAsync(String to, String subject, String body,
                                                                   String attachmentPath, String attachmentName) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (!checkRateLimit(to)) {
                    return false;
                }

                MimeMessage message = javaMailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());

                helper.setFrom(fromEmail);
                helper.setTo(to);
                helper.setSubject(subject);
                helper.setText(body, true);
                helper.setSentDate(new Date());

                // Add attachment
                if (StringUtils.hasText(attachmentPath)) {
                    ClassPathResource attachment = new ClassPathResource(attachmentPath);
                    if (attachment.exists()) {
                        helper.addAttachment(attachmentName, attachment);
                    }
                }

                javaMailSender.send(message);
                updateRateLimit(to);

                return true;
            } catch (Exception e) {
                return false;
            }
        });
    }

    @Override
    public boolean validateEmailAddress(String email) {
        if (!StringUtils.hasText(email)) {
            return false;
        }

        // Basic email validation regex
        String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        return email.matches(emailRegex);
    }

    @Override
    public Map<String, Object> getEmailStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // Get cached statistics or calculate new ones
        String cacheKey = "email_statistics";
        Map<String, Object> cachedStats = cacheService.get(cacheKey, Map.class);

        if (cachedStats != null) {
            return cachedStats;
        }

        // Calculate email statistics
        LocalDateTime today = LocalDateTime.now().truncatedTo(java.time.temporal.ChronoUnit.DAYS);
        LocalDateTime thisWeek = today.minusWeeks(1);
        LocalDateTime thisMonth = today.minusMonths(1);

        // These would be stored in database in real implementation
        stats.put("emailsSentToday", 0);
        stats.put("emailsSentThisWeek", 0);
        stats.put("emailsSentThisMonth", 0);
        stats.put("emailsSentTotal", 0);
        stats.put("deliveryRate", 98.5);
        stats.put("openRate", 72.3);
        stats.put("clickRate", 15.8);
        stats.put("bounceRate", 1.2);
        stats.put("unsubscribeRate", 0.3);

        // Email types distribution
        Map<String, Integer> emailTypes = new HashMap<>();
        emailTypes.put("welcome", 45);
        emailTypes.put("verification", 123);
        emailTypes.put("password-reset", 67);
        emailTypes.put("poll-notification", 234);
        emailTypes.put("weekly-digest", 89);
        emailTypes.put("system-notification", 12);
        stats.put("emailTypes", emailTypes);

        // Cache for 1 hour
        cacheService.put(cacheKey, stats, 3600);

        return stats;
    }

    @Override
    public List<String> getEmailTemplates() {
        List<String> templates = Arrays.asList(
                "welcome",
                "email-verification",
                "password-reset",
                "password-changed",
                "farmer-verification-approved",
                "farmer-verification-rejected",
                "poll-started",
                "poll-ending",
                "poll-ended",
                "poll-notification",
                "poll-reminder",
                "vote-confirmation",
                "weekly-digest",
                "account-suspended",
                "account-reactivated",
                "security-alert",
                "system-notification",
                "newsletter"
        );

        return templates;
    }

    @Override
    public boolean testEmailConfiguration() {
        try {
            // Send test email to support email
            String testSubject = "Email Configuration Test - " + appName;
            String testBody = "This is a test email to verify email configuration.\n\n" +
                    "Sent at: " + LocalDateTime.now() + "\n" +
                    "From: " + fromEmail + "\n" +
                    "App: " + appName;

            return sendSimpleEmail(supportEmail, testSubject, testBody);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public Object getDeliveryStatus(String messageId) {
        // In real implementation, this would track message delivery status
        Map<String, Object> status = new HashMap<>();
        status.put("messageId", messageId);
        status.put("status", "DELIVERED");
        status.put("deliveredAt", LocalDateTime.now());
        status.put("attempts", 1);
        status.put("lastAttempt", LocalDateTime.now());

        return status;
    }

    @Override
    public boolean updateEmailPreferences(String email, Map<String, Boolean> preferences) {
        // Store email preferences in database
        String cacheKey = "email_preferences_" + email;
        cacheService.put(cacheKey, preferences, 86400); // Cache for 24 hours

        return true;
    }

    @Override
    public Map<String, Boolean> getEmailPreferences(String email) {
        String cacheKey = "email_preferences_" + email;
        Map<String, Boolean> preferences = cacheService.get(cacheKey, Map.class);

        if (preferences == null) {
            // Default preferences
            preferences = new HashMap<>();
            preferences.put("welcome", true);
            preferences.put("verification", true);
            preferences.put("password-reset", true);
            preferences.put("poll-notifications", true);
            preferences.put("vote-confirmations", true);
            preferences.put("weekly-digest", true);
            preferences.put("system-notifications", true);
            preferences.put("security-alerts", true);
            preferences.put("newsletter", false);
        }

        return preferences;
    }

    @Override
    public CompletableFuture<Map<String, Object>> sendBulkTemplatedEmailAsync(List<String> recipients,
                                                                              String subject,
                                                                              String templateName,
                                                                              Map<String, Object> commonData) {
        return CompletableFuture.supplyAsync(() -> {
            Map<String, Object> result = new HashMap<>();
            int successCount = 0;
            int failureCount = 0;
            List<String> failedRecipients = new ArrayList<>();

            for (String recipient : recipients) {
                try {
                    // Check email preferences
                    Map<String, Boolean> preferences = getEmailPreferences(recipient);
                    if (preferences.getOrDefault(templateName, true)) {
                        Map<String, Object> variables = new HashMap<>(commonData);
                        variables.put("recipientEmail", recipient);
                        variables.put("unsubscribeUrl", appUrl + "/unsubscribe?email=" + recipient);

                        if (sendTemplatedEmail(recipient, subject, templateName, variables)) {
                            successCount++;
                        } else {
                            failureCount++;
                            failedRecipients.add(recipient);
                        }
                    }

                    // Rate limiting delay
                    Thread.sleep(150);
                } catch (Exception e) {
                    failureCount++;
                    failedRecipients.add(recipient);
                }
            }

            result.put("totalRecipients", recipients.size());
            result.put("successCount", successCount);
            result.put("failureCount", failureCount);
            result.put("failedRecipients", failedRecipients);
            result.put("completedAt", LocalDateTime.now());

            return result;
        });
    }

    // Private helper methods
    private boolean checkRateLimit(String email) {
        String cacheKey = EMAIL_RATE_LIMIT_KEY + email;
        Integer currentCount = cacheService.get(cacheKey, Integer.class);

        if (currentCount == null) {
            currentCount = 0;
        }

        return currentCount < MAX_EMAILS_PER_HOUR;
    }

    private void updateRateLimit(String email) {
        String cacheKey = EMAIL_RATE_LIMIT_KEY + email;
        Integer currentCount = cacheService.get(cacheKey, Integer.class);

        if (currentCount == null) {
            currentCount = 0;
        }

        // Cache for 1 hour
        cacheService.put(cacheKey, currentCount + 1, 3600);
    }

    private String getEmailTemplate(String templateName, Map<String, Object> variables) {
        try {
            String cacheKey = TEMPLATE_CACHE_KEY + templateName;
            String cachedTemplate = cacheService.get(cacheKey, String.class);

            if (cachedTemplate != null && !variables.isEmpty()) {
                // Process cached template with variables
                Context context = new Context();
                context.setVariables(variables);
                return templateEngine.process("email/" + templateName, context);
            }

            // Load and process template
            Context context = new Context();
            context.setVariables(variables);

            String processedTemplate = templateEngine.process("email/" + templateName, context);

            // Cache the template structure (without variables) for future use
            cacheService.put(cacheKey, templateName, 3600);

            return processedTemplate;

        } catch (Exception e) {
            // Fallback to simple text template
            return generateFallbackTemplate(templateName, variables);
        }
    }

    private String generateFallbackTemplate(String templateName, Map<String, Object> variables) {
        StringBuilder template = new StringBuilder();

        // Common header
        template.append("<!DOCTYPE html>");
        template.append("<html><head><meta charset='UTF-8'>");
        template.append("<title>").append(variables.getOrDefault("appName", appName)).append("</title>");
        template.append("<style>");
        template.append("body { font-family: Arial, sans-serif; margin: 0; padding: 20px; background-color: #f5f5f5; }");
        template.append(".container { max-width: 600px; margin: 0 auto; background-color: white; padding: 30px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }");
        template.append(".header { text-align: center; margin-bottom: 30px; }");
        template.append(".content { line-height: 1.6; color: #333; }");
        template.append(".button { display: inline-block; padding: 12px 24px; background-color: #007bff; color: white; text-decoration: none; border-radius: 4px; margin: 10px 0; }");
        template.append(".footer { margin-top: 30px; padding-top: 20px; border-top: 1px solid #eee; font-size: 12px; color: #666; text-align: center; }");
        template.append("</style></head><body>");
        template.append("<div class='container'>");
        template.append("<div class='header'><h1>").append(variables.getOrDefault("appName", appName)).append("</h1></div>");
        template.append("<div class='content'>");

        // Template-specific content
        switch (templateName) {
            case "welcome":
                template.append("<h2>Welcome, ").append(variables.get("userName")).append("!</h2>");
                template.append("<p>Thank you for joining our farming community. We're excited to have you on board!</p>");
                template.append("<p><a href='").append(variables.get("loginUrl")).append("' class='button'>Get Started</a></p>");
                break;

            case "email-verification":
                template.append("<h2>Verify Your Email</h2>");
                template.append("<p>Hi ").append(variables.get("userName")).append(",</p>");
                template.append("<p>Please click the button below to verify your email address:</p>");
                template.append("<p><a href='").append(variables.get("verificationUrl")).append("' class='button'>Verify Email</a></p>");
                template.append("<p>This link will expire in ").append(variables.get("expiryHours")).append(" hours.</p>");
                break;

            case "password-reset":
                template.append("<h2>Reset Your Password</h2>");
                template.append("<p>Hi ").append(variables.get("userName")).append(",</p>");
                template.append("<p>Click the button below to reset your password:</p>");
                template.append("<p><a href='").append(variables.get("resetUrl")).append("' class='button'>Reset Password</a></p>");
                template.append("<p>This link will expire in ").append(variables.get("expiryHours")).append(" hours.</p>");
                break;

            case "poll-started":
                template.append("<h2>New Poll Available</h2>");
                template.append("<p>Hi ").append(variables.get("userName")).append(",</p>");
                template.append("<p>A new poll has been created: <strong>").append(variables.get("pollTitle")).append("</strong></p>");
                template.append("<p>").append(variables.get("pollDescription")).append("</p>");
                template.append("<p><a href='").append(variables.get("pollUrl")).append("' class='button'>Vote Now</a></p>");
                break;

            case "vote-confirmation":
                template.append("<h2>Vote Confirmed</h2>");
                template.append("<p>Hi ").append(variables.get("userName")).append(",</p>");
                template.append("<p>Your vote has been recorded successfully for: <strong>").append(variables.get("pollTitle")).append("</strong></p>");
                template.append("<p>Your selection: ").append(variables.get("optionText")).append("</p>");
                template.append("<p>Thank you for participating!</p>");
                break;

            default:
                template.append("<h2>Notification</h2>");
                template.append("<p>Hi ").append(variables.getOrDefault("userName", "User")).append(",</p>");
                template.append("<p>").append(variables.getOrDefault("message", "You have a new notification.")).append("</p>");
        }

        // Common footer
        template.append("</div>");
        template.append("<div class='footer'>");
        template.append("<p>Best regards,<br>The ").append(variables.getOrDefault("appName", appName)).append(" Team</p>");
        template.append("<p>If you have any questions, contact us at <a href='mailto:").append(variables.get("supportEmail")).append("'>").append(variables.get("supportEmail")).append("</a></p>");
        template.append("</div>");
        template.append("</div></body></html>");

        return template.toString();
    }

    private String calculateTimeRemaining(LocalDateTime endDate) {
        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(endDate)) {
            return "Poll has ended";
        }

        long hours = java.time.Duration.between(now, endDate).toHours();
        if (hours < 24) {
            return hours + " hours remaining";
        } else {
            long days = hours / 24;
            return days + " days remaining";
        }
    }
}
