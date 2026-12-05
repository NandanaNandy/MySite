package dev.portfolio;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ContactController {

    private static final Logger log = LoggerFactory.getLogger(ContactController.class);

    private final ObjectProvider<JavaMailSender> mailSender;
    private final RateLimiter limiter;
    private final String recipient;

    public ContactController(ObjectProvider<JavaMailSender> mailSender, RateLimiter limiter,
                             @Value("${contact.recipient:}") String recipient) {
        this.mailSender = mailSender;
        this.limiter = limiter;
        this.recipient = recipient;
    }

    @PostMapping("/api/contact")
    public ResponseEntity<Void> send(@Valid @RequestBody ContactRequest request, HttpServletRequest http) {
        if (request.website() != null && !request.website().isBlank()) {
            return ResponseEntity.accepted().build();
        }
        if (!limiter.allow(http.getRemoteAddr())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null || recipient.isBlank()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(recipient);
        mail.setReplyTo(request.email());
        mail.setSubject("Portfolio message");
        mail.setText("From: " + request.name() + " <" + request.email() + ">\n\n" + request.message());
        try {
            sender.send(mail);
        } catch (MailException e) {
            log.error("Could not send contact message", e);
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).build();
        }
        return ResponseEntity.accepted().build();
    }
}
