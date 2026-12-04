package com.ew.medicalcentre.notification.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.Address;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mail.javamail.JavaMailSender;

import com.ew.medicalcentre.shared.event.PatientRegisteredEvent;

class SmtpEmailServiceTest {

    @Mock
    private JavaMailSender javaMailSender;

    private SmtpEmailService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(javaMailSender.createMimeMessage()).thenReturn(mimeMessage);
        service = new SmtpEmailService(javaMailSender);
    }

    @Test
    void sendWelcomeEmail_invokesMailSender() {
        PatientRegisteredEvent event = new PatientRegisteredEvent(
                "patient-123",
                "jane@example.com",
                "Jane",
                "Doe",
                "1990-01-01",
                "+15559876543");

        service.sendWelcomeEmail(event);

        verify(javaMailSender).send(any(MimeMessage.class));
    }

    @Test
    void sendWelcomeEmail_throwsRuntimeException_whenMessagingExceptionOccurs()
            throws MessagingException {
        PatientRegisteredEvent event = new PatientRegisteredEvent(
                "patient-123",
                "jane@example.com",
                "Jane",
                "Doe",
                "1990-01-01",
                "+15559876543");

        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(javaMailSender.createMimeMessage()).thenReturn(mimeMessage);
        doThrow(new MessagingException("SMTP server down"))
            .when(mimeMessage).setFrom(any(Address.class));

        assertThrows(RuntimeException.class,
            () -> service.sendWelcomeEmail(event));
        verify(javaMailSender, never()).send(any(MimeMessage.class));
    }
}