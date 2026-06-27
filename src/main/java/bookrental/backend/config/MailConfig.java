package bookrental.backend.config;

import bookrental.backend.entity.User;
import bookrental.backend.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

@Configuration
public class MailConfig {

 @Value("${spring.mail.host}")
    private String host;

    @Bean(name = "gmailMailSender")
   
    public JavaMailSender gmailMailSender() {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost("smtp.gmail.com");//For awashabank: use webmail.awashbank.com & Port:25
        mailSender.setPort(587);//Secure port for TLS, But 25 
        mailSender.setUsername("zionschildren4@gmail.com");    
        mailSender.setPassword("kggt kffw pbbe gjag");         

        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
        props.put("mail.debug", "true");  

        return mailSender;
    }
}
