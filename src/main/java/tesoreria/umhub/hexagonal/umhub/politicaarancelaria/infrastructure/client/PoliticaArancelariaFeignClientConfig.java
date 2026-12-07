package tesoreria.umhub.hexagonal.umhub.politicaarancelaria.infrastructure.client;

import feign.Request;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Configuracion Feign exclusiva del contexto "politicaArancelariaClient".
 * No agrega credenciales: el llamado hub -> core usa la red interna y la
 * seguridad ya existente. Solo propaga un request id para correlacion.
 */
public class PoliticaArancelariaFeignClientConfig {

    @Bean
    public Request.Options politicaArancelariaRequestOptions() {
        return new Request.Options(5, TimeUnit.SECONDS, 30, TimeUnit.SECONDS, true);
    }

    @Bean
    public RequestInterceptor politicaArancelariaRequestIdInterceptor() {
        return template -> template.header("X-Request-Id", UUID.randomUUID().toString());
    }
}
