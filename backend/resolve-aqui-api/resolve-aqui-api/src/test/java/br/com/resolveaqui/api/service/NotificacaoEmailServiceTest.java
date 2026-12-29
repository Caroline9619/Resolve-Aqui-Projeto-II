
package br.com.resolveaqui.api.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class NotificacaoEmailServiceTest {

    private JavaMailSender mailSender;
    private NotificacaoEmailService service;

    @BeforeEach
    void configurar() {
        mailSender = mock(JavaMailSender.class);
        service = new NotificacaoEmailService(mailSender);

        ReflectionTestUtils.setField(
                service,
                "remetente",
                "resolveaqui@gmail.com"
        );
    }

    @Test
    void deveEnviarEmailComSucesso() {

        service.enviarEmail(
                "maria@email.com",
                "Teste Resolve Aqui",
                "Mensagem de teste."
        );

        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    void naoDeveEnviarEmailComDestinatarioNulo() {

        service.enviarEmail(
                null,
                "Teste",
                "Mensagem"
        );

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void naoDeveEnviarEmailComDestinatarioVazio() {

        service.enviarEmail(
                "   ",
                "Teste",
                "Mensagem"
        );

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void naoDeveInterromperSistemaQuandoEnvioFalhar() {

        doThrow(new MailSendException("Falha simulada no envio"))
                .when(mailSender)
                .send(any(SimpleMailMessage.class));

        assertDoesNotThrow(() ->
                service.enviarEmail(
                        "maria@email.com",
                        "Teste",
                        "Mensagem"
                )
        );

        verify(mailSender).send(any(SimpleMailMessage.class));
    }
}
