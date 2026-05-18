package com.gamestore.service;

import com.gamestore.util.ConfigManager;
import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EmailService {

    private static EmailService instance;
    private final ExecutorService executor = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r);
        t.setDaemon(true);
        return t;
    });

    private EmailService() {}

    public static EmailService getInstance() {
        if (instance == null) {
            instance = new EmailService();
        }
        return instance;
    }

    public void sendOtp(String toEmail, String otp) {
        executor.submit(() -> {
            String from = ConfigManager.getSmtpEmail();
            String pass = ConfigManager.getSmtpPassword();

            if (from == null || pass == null) {
                System.err.println("SMTP Credentials not configured! Please set SMTP_EMAIL and SMTP_PASSWORD environment variables.");
                return;
            }

            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "587");

            Session session = Session.getInstance(props, new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(from, pass);
                }
            });

            try {
                Message message = new MimeMessage(session);
                message.setFrom(new InternetAddress(from, "Game Store Support"));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
                message.setSubject("Game Store - Verification Code");

                String content = "<h1>Account Verification</h1>"
                        + "<p>Welcome to Game Store!</p>"
                        + "<p>Your One-Time Password (OTP) is: <b style='font-size: 20px; color: #2e7d32;'>" + otp + "</b></p>"
                        + "<p>This code will expire in 5 minutes. Please do not share this code with anyone.</p>"
                        + "<br><p>Best regards,<br>The Game Store Team</p>";

                MimeBodyPart mimeBodyPart = new MimeBodyPart();
                mimeBodyPart.setContent(content, "text/html; charset=utf-8");

                Multipart multipart = new MimeMultipart();
                multipart.addBodyPart(mimeBodyPart);

                message.setContent(multipart);

                Transport.send(message);
                // SUCCESS: Log without revealing OTP
                System.out.println("Verification email successfully sent to: " + toEmail);

            } catch (Exception e) {
                System.err.println("Failed to send verification email: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    // Moved OTP generation to OTPService for better separation of concerns
    @Deprecated
    public String generateOtp() {
        return OTPService.getInstance().generateOTP("temp");
    }
}
