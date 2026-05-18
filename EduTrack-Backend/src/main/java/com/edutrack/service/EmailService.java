package com.edutrack.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class EmailService {

    @Value("${brevo.api.key}")
    private String brevoApiKey;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    private void sendEmail(String toEmail, String subject, String text) {
        try {
            String body = String.format(
                "{\"sender\":{\"name\":\"EduTrack\",\"email\":\"Pujarnaveen094@gmail.com\"}," +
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
            System.out.println("[EMAIL] Failed to send email: " + e.getMessage());
        }
    }

    public void sendOtpEmail(String toEmail, String otp) {
        sendEmail(
            toEmail,
            "EduTrack – OTP Verification",
            "Hello!\n\nYour EduTrack verification OTP is: " + otp +
            "\n\nThis OTP is valid for 10 minutes.\nDo not share this OTP with anyone.\n\n– EduTrack Team"
        );
    }

    public void sendPasswordResetEmail(String toEmail, String otp) {
        sendEmail(
            toEmail,
            "EduTrack – Password Reset OTP",
            "Hello!\n\nYour password reset OTP is: " + otp +
            "\n\nThis OTP expires in 10 minutes.\nIf you did not request this, ignore this email.\n\n– EduTrack Team"
        );
    }
}
