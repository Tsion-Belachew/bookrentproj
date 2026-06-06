package bookrental.backend.service;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class MailServiceImpl implements MailService {

    @Autowired
    private JavaMailSender gmailMailSender;

    @Override
    public void sendSimpleEmail(String to, String subject, String text) {
        try {
            jakarta.mail.internet.MimeMessage message = gmailMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");     
            helper.setFrom("zionschildren4@gmail.com", "Book Rental System");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(text, true);  // true = HTML
            
            gmailMailSender.send(message);
            System.out.println("Email sent successfully to: " + to);
        }   catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to send email", e);
        }
    }
}

