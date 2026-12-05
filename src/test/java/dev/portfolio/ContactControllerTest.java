package dev.portfolio;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "contact.recipient=owner@example.com")
@AutoConfigureMockMvc
class ContactControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    JavaMailSender sender;

    private void submit(String body, String address, int expected) throws Exception {
        mvc.perform(post("/api/contact").contentType(MediaType.APPLICATION_JSON).content(body)
                        .with(r -> { r.setRemoteAddr(address); return r; }))
                .andExpect(status().is(expected));
    }

    private static final String VALID =
            "{\"name\":\"A\",\"email\":\"a@example.com\",\"message\":\"Hello\",\"website\":\"\"}";

    @Test
    void sendsValidMessage() throws Exception {
        submit(VALID, "10.0.0.1", 202);
        verify(sender).send(any(SimpleMailMessage.class));
    }

    @Test
    void rejectsInvalidEmail() throws Exception {
        submit("{\"name\":\"A\",\"email\":\"nope\",\"message\":\"Hello\"}", "10.0.0.2", 400);
        verify(sender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void dropsHoneypotSubmissions() throws Exception {
        submit(VALID.replace("\"website\":\"\"", "\"website\":\"spam\""), "10.0.0.3", 202);
        verify(sender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void limitsRepeatedSubmissions() throws Exception {
        for (int i = 0; i < 5; i++) {
            submit(VALID, "10.0.0.4", 202);
        }
        submit(VALID, "10.0.0.4", 429);
    }

    @Test
    void servesTheSite() throws Exception {
        mvc.perform(get("/index.html")).andExpect(status().isOk());
    }
}
