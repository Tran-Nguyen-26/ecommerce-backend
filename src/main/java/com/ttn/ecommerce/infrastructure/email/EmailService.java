package com.ttn.ecommerce.infrastructure.email;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

  private final JavaMailSender mailSender;

  @Value("${spring.mail.from:noreply@ecommerce.com}")
  private String from;

  @Value("${app.frontend-url:http://localhost:3000}")
  private String frontendUrl;

  public void sendResetPassword(String toEmail, String toName, String token) {
    try {
      MimeMessage message = mailSender.createMimeMessage();
      MimeMessageHelper helper =
        new MimeMessageHelper(message, true, "UTF-8");

      String resetLink = frontendUrl + "/reset-password?token=" + token;

      helper.setFrom(from);
      helper.setTo(toEmail);
      helper.setSubject("[Ecommerce] Đặt lại mật khẩu");
      helper.setText(buildHtml(toName, resetLink), true);

      mailSender.send(message);
      log.info("Reset password email sent to {}", toEmail);

    } catch (Exception e) {
      log.error("Failed to send reset email: {}",
          e.getMessage());
    }
  }

  private String buildHtml(String name, String resetLink) {
    return """
      <div style="font-family: Arial, sans-serif;
                  max-width: 600px; margin: 0 auto;">
          <h2 style="color: #333;">Xin chào %s,</h2>
          <p>Bạn đã yêu cầu đặt lại mật khẩu.</p>
          <p>Click vào link bên dưới để đặt lại mật khẩu
              (có hiệu lực trong 15 phút):</p>
          <a href="%s"
              style="display: inline-block;
                    padding: 12px 24px;
                    background: #007bff;
                    color: white;
                    text-decoration: none;
                    border-radius: 4px;">
              Đặt lại mật khẩu
          </a>
          <p>Nếu bạn không yêu cầu, hãy bỏ qua email này.</p>
          <p style="color: #888; font-size: 12px;">
              Email này được gửi tự động,
              vui lòng không reply.</p>
      </div>
      """.formatted(name, resetLink);
  }
}