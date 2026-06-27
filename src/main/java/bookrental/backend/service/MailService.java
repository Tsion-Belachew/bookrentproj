package bookrental.backend.service;

import org.springframework.stereotype.Service;

@Service
public interface MailService {
     public void sendSimpleEmail(String to, String subject, String text);

}
