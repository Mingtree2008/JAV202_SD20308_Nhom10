package utils;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Properties;
import java.util.Random;

public class EmailUtil {
    
    public static String generateRandomPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#";
        StringBuilder sb = new StringBuilder();
        Random rnd = new Random();
        for (int i = 0; i < 8; i++) { // Random 8 ký tự
            sb.append(chars.charAt(rnd.nextInt(chars.length())));
        }
        return sb.toString();
    }

    public static void sendEmail(String toEmail, String newPassword) {
        final String fromEmail = "email-cua-ban@gmail.com"; // Thay bằng email của bạn
        final String password = "mat-khau-ung-dung-gmail"; // Thay bằng App Password của Gmail

        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true"); // TLS

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, password);
            }
        });

        try {
            // SỬA Ở ĐÂY: Khai báo rõ MimeMessage thay vì Message
            MimeMessage message = new MimeMessage(session); 
            
            message.setFrom(new InternetAddress(fromEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Cấp lại mật khẩu hệ thống", "UTF-8");
            message.setText("Xin chào,\n\nMật khẩu mới của bạn là: " + newPassword + "\n\nVui lòng đăng nhập và đổi lại mật khẩu.", "UTF-8");

            Transport.send(message);
        } catch (MessagingException e) {
            e.printStackTrace();
            System.out.println("Lỗi gửi mail: " + e.getMessage());
        }
    }
}