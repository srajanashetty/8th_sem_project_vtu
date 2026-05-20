package com.edutrack.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class EmailService {

    @Value("${brevo.api.key:}")
    private String brevoApiKey;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    private void sendEmailViaBrevo(String toEmail, String subject, String text) {
        try {
            String body = String.format(
                "{\"sender\":{\"name\":\"EduTrack\",\"email\":\"pujarnaveen094@gmail.com\"}," +
                "\"to\":[{\"email\":\"%s\"}]," +
                "\"subject\":\"%s\"," +
                "\"textContent\":\"%s\"}",
                toEmail, subject, text.replace("\n", "\\n").replace("\"", "\\\"")
            );

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.brevo.com/v3/smtp/email"))
                .header("accept", "application/json")
                .header("api-key", brevoApiKey)
                .header("content-type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("[EMAIL] Brevo response: " + response.statusCode() + " " + response.body());
        } catch (Exception e) {
            System.out.println("[EMAIL] Failed to send email via Brevo: " + e.getMessage());
        }
    }

    private void sendEmailViaSmtp(String toEmail, String subject, String text) {
        if (mailSender == null) {
            System.out.println("[EMAIL] JavaMailSender not configured, cannot send SMTP email.");
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
            System.out.println("[EMAIL] SMTP email sent successfully to " + toEmail);
        } catch (Exception e) {
            System.out.println("[EMAIL] Failed to send SMTP email: " + e.getMessage());
        }
    }

    public void sendOtpEmail(String toEmail, String otp) {
        String subject = "EduTrack – OTP Verification";
        String text = "Hello!\n\nYour EduTrack verification OTP is: " + otp +
                "\n\nThis OTP is valid for 10 minutes.\nDo not share this OTP with anyone.\n\n– EduTrack Team";
        
        if (brevoApiKey != null && !brevoApiKey.trim().isEmpty()) {
            System.out.println("[EMAIL] Sending OTP via Brevo API...");
            sendEmailViaBrevo(toEmail, subject, text);
        } else {
            System.out.println("[EMAIL] Sending OTP via SMTP...");
            sendEmailViaSmtp(toEmail, subject, text);
        }
    }

    public void sendPasswordResetEmail(String toEmail, String otp) {
        String subject = "EduTrack – Password Reset OTP";
        String text = "Hello!\n\nYour password reset OTP is: " + otp +
                "\n\nThis OTP expires in 10 minutes.\nIf you did not request this, ignore this email.\n\n– EduTrack Team";
        
        if (brevoApiKey != null && !brevoApiKey.trim().isEmpty()) {
            System.out.println("[EMAIL] Sending Password Reset via Brevo API...");
            sendEmailViaBrevo(toEmail, subject, text);
        } else {
            System.out.println("[EMAIL] Sending Password Reset via SMTP...");
            sendEmailViaSmtp(toEmail, subject, text);
        }
    }
}
