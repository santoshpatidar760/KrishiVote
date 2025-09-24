package com.farmerpoll.service.interfaces;

import com.farmerpoll.entity.User;
import java.util.List;
import java.util.Map;

public interface EmailService {

    /**
     * Send simple text email
     */
    boolean sendSimpleEmail(String to, String subject, String text);

    /**
     * Send HTML email
     */
    boolean sendHtmlEmail(String to, String subject, String htmlContent);

    /**
     * Send email with template
     */
    boolean sendTemplateEmail(String to, String subject, String templateName, Map<String, Object> templateData);

    /**
     * Send email to multiple recipients
     */
    boolean sendBulkEmail(List<String> recipients, String subject, String content);

    /**
     * Send welcome email
     */
    boolean sendWelcomeEmail(User user);

    /**
     * Send email verification
     */
    boolean sendEmailVerification(User user, String verificationToken);

    /**
     * Send password reset email
     */
    boolean sendPasswordResetEmail(User user, String resetToken);

    /**
     * Send password change confirmation
     */
    boolean sendPasswordChangeConfirmation(User user);

    /**
     * Send farmer verification email
     */
    boolean sendFarmerVerificationEmail(User user, boolean isApproved, String reason);

    /**
     * Send poll notification email
     */
    boolean sendPollNotificationEmail(User user, Object pollData);

    /**
     * Send vote confirmation email
     */
    boolean sendVoteConfirmationEmail(User user, Object voteData);

    /**
     * Send poll results email
     */
    boolean sendPollResultsEmail(User user, Object pollResults);

    /**
     * Send weekly digest email
     */
    boolean sendWeeklyDigestEmail(User user, Object digestData);

    /**
     * Send newsletter email
     */
    boolean sendNewsletterEmail(User user, Object newsletterData);

    /**
     * Send system maintenance email
     */
    boolean sendMaintenanceNotificationEmail(List<String> recipients, java.time.LocalDateTime maintenanceTime);

    /**
     * Send account suspension email
     */
    boolean sendAccountSuspensionEmail(User user, String reason);

    /**
     * Send account reactivation email
     */
    boolean sendAccountReactivationEmail(User user);

    /**
     * Send custom notification email
     */
    boolean sendCustomNotificationEmail(User user, String title, String message);

    /**
     * Send email with attachment
     */
    boolean sendEmailWithAttachment(String to, String subject, String content, String attachmentPath, String attachmentName);

    /**
     * Send bulk email with template
     */
    boolean sendBulkTemplateEmail(List<String> recipients, String subject, String templateName, Map<String, Object> templateData);

    /**
     * Queue email for later sending
     */
    void queueEmail(String to, String subject, String content, String templateName, Map<String, Object> templateData);

    /**
     * Process email queue
     */
    void processEmailQueue();

    /**
     * Get email queue status
     */
    Object getEmailQueueStatus();

    /**
     * Retry failed emails
     */
    void retryFailedEmails();

    /**
     * Get email delivery status
     */
    Object getEmailDeliveryStatus(String emailId);

    /**
     * Get email statistics
     */
    Object getEmailStatistics(java.time.LocalDate startDate, java.time.LocalDate endDate);

    /**
     * Validate email address
     */
    boolean validateEmailAddress(String email);

    /**
     * Check if email is deliverable
     */
    boolean isEmailDeliverable(String email);

    /**
     * Add email to blacklist
     */
    void addToBlacklist(String email, String reason);

    /**
     * Remove email from blacklist
     */
    void removeFromBlacklist(String email);

    /**
     * Check if email is blacklisted
     */
    boolean isEmailBlacklisted(String email);

    /**
     * Subscribe user to mailing list
     */
    boolean subscribeToMailingList(String email, String listName);

    /**
     * Unsubscribe user from mailing list
     */
    boolean unsubscribeFromMailingList(String email, String listName);

    /**
     * Handle email bounce
     */
    void handleEmailBounce(String email, String bounceReason);

    /**
     * Handle email complaint
     */
    void handleEmailComplaint(String email, String complaintReason);

    /**
     * Get email templates
     */
    List<Object> getEmailTemplates();

    /**
     * Create email template
     */
    boolean createEmailTemplate(String templateName, String subject, String htmlContent, String textContent);

    /**
     * Update email template
     */
    boolean updateEmailTemplate(String templateName, String subject, String htmlContent, String textContent);

    /**
     * Delete email template
     */
    boolean deleteEmailTemplate(String templateName);

    /**
     * Test email configuration
     */
    boolean testEmailConfiguration();

    /**
     * Get email configuration
     */
    Object getEmailConfiguration();

    /**
     * Update email configuration
     */
    void updateEmailConfiguration(Map<String, Object> config);
}
