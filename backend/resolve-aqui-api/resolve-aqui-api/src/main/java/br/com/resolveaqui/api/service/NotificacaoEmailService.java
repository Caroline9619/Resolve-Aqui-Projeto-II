
package br.com.resolveaqui.api.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificacaoEmailService {

    private static final Logger logger =
            LoggerFactory.getLogger(NotificacaoEmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String remetente;

    public NotificacaoEmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarEmail(
            String destinatario,
            String assunto,
            String mensagem) {

        if (destinatario == null || destinatario.isBlank()) {
            return;
        }

        try {
            SimpleMailMessage email = new SimpleMailMessage();
            email.setFrom(remetente);
            email.setTo(destinatario);
            email.setSubject(assunto);
            email.setText(mensagem);

            mailSender.send(email);

        } catch (MailException e) {
            logger.error(
                    "Não foi possível enviar o e-mail para {}: {}",
                    destinatario,
                    e.getMessage()
            );
        }
    }
}
