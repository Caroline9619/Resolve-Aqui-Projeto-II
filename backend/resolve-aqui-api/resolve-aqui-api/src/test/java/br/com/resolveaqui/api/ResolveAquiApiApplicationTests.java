
package br.com.resolveaqui.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;

import static org.mockito.Mockito.*;

class ResolveAquiApiApplicationTest {

    @Test
    void deveExecutarMetodoMain() {

        try (var mocked = mockStatic(SpringApplication.class)) {

            ResolveAquiApiApplication.main(new String[]{});

            mocked.verify(() ->
                    SpringApplication.run(
                            ResolveAquiApiApplication.class,
                            new String[]{}
                    )
            );
        }
    }
}
