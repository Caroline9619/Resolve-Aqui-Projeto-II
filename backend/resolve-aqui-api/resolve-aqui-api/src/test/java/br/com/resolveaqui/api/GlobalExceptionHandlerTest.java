
package br.com.resolveaqui.api;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler =
            new GlobalExceptionHandler();

    @Test
    void deveTratarErrosDeValidacao() {

        MethodArgumentNotValidException excecao =
                mock(MethodArgumentNotValidException.class);

        BindingResult bindingResult = mock(BindingResult.class);

        when(excecao.getBindingResult()).thenReturn(bindingResult);

        when(bindingResult.getFieldErrors()).thenReturn(List.of(
                new FieldError("usuario", "nome", "O nome é obrigatório."),
                new FieldError("usuario", "email", "Informe um e-mail válido."),
                new FieldError("usuario", "nome", "O nome é obrigatório.")
        ));

        ResponseEntity<String> resposta =
                handler.tratarErrosDeValidacao(excecao);

        assertEquals(HttpStatus.BAD_REQUEST, resposta.getStatusCode());
        assertEquals(
                "O nome é obrigatório.; Informe um e-mail válido.",
                resposta.getBody()
        );
    }

    @Test
    void deveTratarErroDeRegra() {

        IllegalArgumentException excecao =
                new IllegalArgumentException("Usuário não encontrado.");

        ResponseEntity<String> resposta =
                handler.tratarErroDeRegra(excecao);

        assertEquals(HttpStatus.BAD_REQUEST, resposta.getStatusCode());
        assertEquals("Usuário não encontrado.", resposta.getBody());
    }
}
