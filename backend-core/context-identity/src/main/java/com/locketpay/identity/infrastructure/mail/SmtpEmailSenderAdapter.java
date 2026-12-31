package com.locketpay.identity.infrastructure.mail;

import com.locketpay.identity.application.port.out.EmailSenderPort;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

import java.nio.charset.StandardCharsets;

@Component
public class SmtpEmailSenderAdapter implements EmailSenderPort {

    private static final Logger log = LoggerFactory.getLogger(SmtpEmailSenderAdapter.class);

    private final JavaMailSender mailSender;
    private final String fromEmail;
    private final String verifyEmailUrl;
    private final String resetPasswordUrl;

    public SmtpEmailSenderAdapter(
            JavaMailSender mailSender,
            @Value("${locketpay.mail.from:no-reply@locketpay.local}") String fromEmail,
            @Value("${locketpay.auth.verify-email-url:locketpay://verify-email}") String verifyEmailUrl,
            @Value("${locketpay.auth.reset-password-url:locketpay://reset-password}") String resetPasswordUrl
    ) {
        this.mailSender = mailSender;
        this.fromEmail = fromEmail;
        this.verifyEmailUrl = verifyEmailUrl;
        this.resetPasswordUrl = resetPasswordUrl;
    }

    @Async
    @Override
    public void sendVerificationEmail(String toEmail, String displayName, String rawToken) {
        String actionUrl = verifyEmailUrl + "?token=" + rawToken;
        String subject = "[LocketPay] Xác minh địa chỉ email của bạn";
        String plainText = "Xin chào " + displayName + ",\n\n"
                + "Chào mừng bạn đến với LocketPay! Vui lòng xác minh email qua liên kết sau (hiệu lực 24 giờ):\n"
                + actionUrl + "\n\n"
                + "Mã xác minh: " + rawToken + "\n\n"
                + "Nếu bạn không thực hiện yêu cầu này, vui lòng bỏ qua email.";

        String html = buildEmailTemplate(
                "Xác minh địa chỉ email",
                "Xin chào <strong>" + HtmlUtils.htmlEscape(displayName) + "</strong>,",
                "Cảm ơn bạn đã đăng ký tài khoản <strong>LocketPay</strong>. Nhấn nút bên dưới để hoàn tất xác minh email của bạn.",
                "Xác minh email ngay",
                actionUrl,
                rawToken,
                "Liên kết có hiệu lực trong <strong>24 giờ</strong> và chỉ sử dụng được một lần."
        );

        sendHtmlEmail(toEmail, subject, plainText, html, "verification");
    }

    @Async
    @Override
    public void sendPasswordResetEmail(String toEmail, String displayName, String rawToken) {
        String actionUrl = resetPasswordUrl + "?token=" + rawToken;
        String subject = "[LocketPay] Đặt lại mật khẩu tài khoản";
        String plainText = "Xin chào " + displayName + ",\n\n"
                + "Chúng tôi nhận được yêu cầu đặt lại mật khẩu cho tài khoản LocketPay của bạn (hiệu lực 15 phút):\n"
                + actionUrl + "\n\n"
                + "Mã đặt lại mật khẩu: " + rawToken + "\n\n"
                + "Nếu bạn không yêu cầu đặt lại mật khẩu, hãy bỏ qua email này.";

        String html = buildEmailTemplate(
                "Đặt lại mật khẩu",
                "Xin chào <strong>" + HtmlUtils.htmlEscape(displayName) + "</strong>,",
                "Chúng tôi nhận được yêu cầu đặt lại mật khẩu cho tài khoản <strong>LocketPay</strong> của bạn. Nhấn nút bên dưới để tạo mật khẩu mới.",
                "Đặt lại mật khẩu",
                actionUrl,
                rawToken,
                "Liên kết có hiệu lực trong <strong>15 phút</strong>. Nếu bạn không yêu cầu thao tác này, hãy bỏ qua email."
        );

        sendHtmlEmail(toEmail, subject, plainText, html, "password reset");
    }

    private void sendHtmlEmail(String toEmail, String subject, String plainText, String htmlBody, String emailType) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setFrom(fromEmail, "LocketPay");
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(plainText, htmlBody);
            mailSender.send(message);
        } catch (Exception ex) {
            log.warn("Failed to send {} email", emailType, ex);
        }
    }

    private static String buildEmailTemplate(
            String title,
            String greetingHtml,
            String introHtml,
            String ctaLabel,
            String actionUrl,
            String rawToken,
            String expiryNoteHtml
    ) {
        String safeTitle = HtmlUtils.htmlEscape(title);
        String safeCta = HtmlUtils.htmlEscape(ctaLabel);
        String safeUrl = HtmlUtils.htmlEscape(actionUrl);
        String safeToken = HtmlUtils.htmlEscape(rawToken);

        return """
                <!DOCTYPE html>
                <html lang="vi">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1.0">
                  <meta http-equiv="X-UA-Compatible" content="IE=edge">
                  <title>%s</title>
                  <style>
                    @media only screen and (max-width: 600px) {
                      .email-wrapper { padding: 16px 10px !important; }
                      .email-card { border-radius: 12px !important; }
                      .email-header { padding: 20px 20px !important; }
                      .email-body { padding: 24px 20px !important; }
                      .email-footer { padding: 16px 20px !important; }
                      .email-title { font-size: 20px !important; }
                      .email-cta-wrap { width: 100%% !important; }
                      .email-cta { display: block !important; width: 100%% !important; text-align: center !important; box-sizing: border-box !important; }
                    }
                  </style>
                </head>
                <body style="margin:0;padding:0;background-color:#f4f5f7;font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,Helvetica,Arial,sans-serif;color:#18181b;-webkit-text-size-adjust:100%%;-ms-text-size-adjust:100%%;">
                  <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" class="email-wrapper" style="background-color:#f4f5f7;padding:32px 16px;">
                    <tr>
                      <td align="center">
                        <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" class="email-card" style="width:100%%;max-width:560px;table-layout:fixed;background-color:#ffffff;border-radius:16px;overflow:hidden;box-shadow:0 4px 20px rgba(0,0,0,0.06);">
                          <tr>
                            <td class="email-header" style="background:linear-gradient(135deg,#111827 0%%,#1f2937 100%%);padding:24px 32px;text-align:left;">
                              <span style="display:inline-block;font-size:20px;font-weight:700;color:#ffffff;letter-spacing:-0.3px;">LocketPay</span>
                              <span style="display:inline-block;margin-left:8px;padding:2px 8px;font-size:11px;font-weight:600;color:#fbbf24;background-color:rgba(251,191,36,0.14);border-radius:999px;vertical-align:middle;">SECURITY</span>
                            </td>
                          </tr>
                          <tr>
                            <td class="email-body" style="padding:32px;">
                              <h1 class="email-title" style="margin:0 0 16px 0;font-size:22px;line-height:1.3;color:#111827;">%s</h1>
                              <p style="margin:0 0 12px 0;font-size:15px;line-height:1.6;color:#374151;">%s</p>
                              <p style="margin:0 0 24px 0;font-size:15px;line-height:1.6;color:#374151;">%s</p>
                              <table role="presentation" cellspacing="0" cellpadding="0" class="email-cta-wrap" style="margin:0 0 24px 0;">
                                <tr>
                                  <td style="border-radius:10px;background-color:#f59e0b;">
                                    <a href="%s" target="_blank" class="email-cta" style="display:inline-block;padding:13px 26px;font-size:15px;font-weight:600;color:#111827;text-decoration:none;">%s</a>
                                  </td>
                                </tr>
                              </table>
                              <div style="background-color:#f9fafb;border:1px solid #e5e7eb;border-radius:10px;padding:14px 16px;margin:0 0 20px 0;">
                                <div style="font-size:12px;font-weight:600;color:#6b7280;text-transform:uppercase;letter-spacing:0.4px;margin-bottom:6px;">Hoặc sao chép mã xác nhận</div>
                                <div style="font-family:ui-monospace,SFMono-Regular,Menlo,Monaco,Consolas,monospace;font-size:13px;color:#111827;word-break:break-all;overflow-wrap:anywhere;">%s</div>
                              </div>
                              <p style="margin:0;font-size:13px;line-height:1.6;color:#6b7280;">%s</p>
                            </td>
                          </tr>
                          <tr>
                            <td class="email-footer" style="padding:18px 32px;background-color:#f9fafb;border-top:1px solid #f3f4f6;font-size:12px;color:#9ca3af;text-align:center;">
                              Email được gửi tự động từ hệ thống LocketPay. Vui lòng không trả lời email này.
                            </td>
                          </tr>
                        </table>
                      </td>
                    </tr>
                  </table>
                </body>
                </html>
                """.formatted(safeTitle, safeTitle, greetingHtml, introHtml, safeUrl, safeCta, safeToken, expiryNoteHtml);
    }
}
