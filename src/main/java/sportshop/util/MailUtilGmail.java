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

        Properties props = new Properties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.host", "smtp-relay.brevo.com");
        props.put("mail.smtp.port", 2525);
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.quitwait", "false");
        Session session = Session.getInstance(props);
        session.setDebug(true);

        Message message = new MimeMessage(session);
        message.setSubject(subject);
        if (bodyIsHTML) {
            message.setContent(body, "text/html; charset=UTF-8");
        } else {
            message.setText(body);
        }

        Address fromAddress = new InternetAddress(from);
        Address toAddress = new InternetAddress(to);
        message.setFrom(fromAddress);
        message.setRecipient(Message.RecipientType.TO, toAddress);

        Transport transport = session.getTransport();
        transport.connect("smtp-relay.brevo.com", smtpUser, smtpKey);
        transport.sendMessage(message, message.getAllRecipients());
        transport.close();
    }
}
