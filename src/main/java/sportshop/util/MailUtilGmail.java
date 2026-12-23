package sportshop.util;

import java.util.Properties;
import jakarta.mail.*;
import jakarta.mail.internet.*;

public class MailUtilGmail {
    public static void sendMail(String to, String from,
                                String subject, String body, boolean bodyIsHTML)
            throws MessagingException {
        sendMail(to, from, subject, body, bodyIsHTML,
                System.getenv("BREVO_SMTP_USER"), System.getenv("BREVO_SMTP_KEY"));
    }

    static void sendMail(String to, String from, String subject, String body,
                         boolean bodyIsHTML, String smtpUser, String smtpKey)
            throws MessagingException {

        if (smtpUser == null || smtpUser.isBlank() || smtpKey == null || smtpKey.isBlank()
                || from == null || from.isBlank()) {
            throw new MessagingException("Thiếu cấu hình SMTP hoặc MAIL_FROM");
        }
        Properties props = new Properties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.host", "smtp-relay.brevo.com");
        props.put("mail.smtp.port", 2525);
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");
        props.put("mail.smtp.ssl.checkserveridentity", "true");
        props.put("mail.smtp.connectiontimeout", "5000");
        props.put("mail.smtp.timeout", "10000");
        props.put("mail.smtp.writetimeout", "10000");
        props.put("mail.smtp.quitwait", "false");
        Session session = Session.getInstance(props);
        session.setDebug(false);

        MimeMessage message = new MimeMessage(session);
        message.setSubject(subject, "UTF-8");
        if (bodyIsHTML) {
            message.setContent(body, "text/html; charset=UTF-8");
        } else {
            message.setText(body, "UTF-8");
        }

        Address fromAddress = new InternetAddress(from);
        Address toAddress = new InternetAddress(to);
        message.setFrom(fromAddress);
        message.setRecipient(Message.RecipientType.TO, toAddress);

        try (Transport transport = session.getTransport()) {
            transport.connect("smtp-relay.brevo.com", smtpUser, smtpKey);
            transport.sendMessage(message, message.getAllRecipients());
        }
    }
}
