package murach.util;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;

public class MailUtilGmail {

    // Hàm chính để gọi từ bên ngoài
    public static void sendMail(String to, String from,
                                String subject, String body, boolean bodyIsHTML)
            throws MessagingException {

        // Kiểm tra xem có đang chạy trên Render (có API Key) không
        String resendKey = System.getenv("RESEND_API_KEY");

        if (resendKey != null && !resendKey.isEmpty()) {
            // CASE 1: Chạy trên Render -> Dùng API (Qua cổng 443 - Không bị chặn)
            System.out.println("Dang gui mail qua Resend API...");
            try {
                sendMailViaResendAPI(to, subject, body, resendKey);
            } catch (Exception e) {
                e.printStackTrace();
                throw new MessagingException("Lỗi khi gửi qua API: " + e.getMessage());
            }
        } else {
            // CASE 2: Chạy Localhost -> Dùng SMTP (Cổng 587)
            System.out.println("Dang gui mail qua SMTP (Gmail)...");
            sendMailViaSMTP(to, from, subject, body, bodyIsHTML);
        }
    }

    // --- CASE 1: Gửi qua API (Cho Render) ---
    private static void sendMailViaResendAPI(String to, String subject, String body, String apiKey) throws Exception {
        URL url = new URL("https://api.resend.com/emails");
        HttpURLConnection http = (HttpURLConnection) url.openConnection();
        http.setRequestMethod("POST");
        http.setDoOutput(true);
        http.setRequestProperty("Authorization", "Bearer " + apiKey);
        http.setRequestProperty("Content-Type", "application/json");

        // Lưu ý: Resend mặc định chỉ cho dùng "onboarding@resend.dev" nếu chưa verify domain.
        // Nếu đã verify domain riêng, hãy đổi "from" thành email của bạn.
        String fromEmail = "nguyenquockhoa18062005@gmail.com";

        // Tạo chuỗi JSON thủ công để không cần thư viện Gson/Jackson
        // Cẩn thận với các ký tự đặc biệt trong body (ví dụ dấu ngoặc kép ")
        String safeBody = body.replace("\"", "\\\"").replace("\n", ""); // Escape dấu ngoặc kép

        String jsonInputString = "{"
                + "\"from\": \"" + fromEmail + "\","
                + "\"to\": [\"" + to + "\"],"
                + "\"subject\": \"" + subject + "\","
                + "\"html\": \"" + safeBody + "\""
                + "}";

        try (OutputStream os = http.getOutputStream()) {
            byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        int responseCode = http.getResponseCode();
        if (responseCode == 200 || responseCode == 201) {
            System.out.println("Email sent via API successfully!");
        } else {
            throw new RuntimeException("Failed : HTTP error code : " + responseCode);
        }
    }

    // --- CASE 2: Gửi qua SMTP (Code cũ của bạn - Cho Local) ---
    private static void sendMailViaSMTP(String to, String from, String subject, String body, boolean bodyIsHTML)
            throws MessagingException {

        Properties props = new Properties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtps.quitwait", "false");

        Session session = Session.getInstance(props, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                // Lấy Pass từ biến môi trường local
                return new PasswordAuthentication(System.getenv("GMAIL"), System.getenv("PSW"));
            }
        });

        // session.setDebug(true); // Bỏ comment nếu muốn debug

        Message message = new MimeMessage(session);
        message.setSubject(subject);
        if (bodyIsHTML) {
            message.setContent(body, "text/html; charset=UTF-8"); // Thêm charset UTF-8 để không lỗi font
        } else {
            message.setText(body);
        }

        Address fromAddress = new InternetAddress(from);
        Address toAddress = new InternetAddress(to);
        message.setFrom(fromAddress);
        message.setRecipient(Message.RecipientType.TO, toAddress);

        Transport.send(message); // Cách viết gọn hơn transport.connect/sendMessage
    }
}