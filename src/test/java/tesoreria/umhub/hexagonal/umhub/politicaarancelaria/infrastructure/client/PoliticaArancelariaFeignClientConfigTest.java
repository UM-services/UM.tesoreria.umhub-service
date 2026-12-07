package tesoreria.umhub.hexagonal.umhub.politicaarancelaria.infrastructure.client;

import feign.RequestTemplate;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PoliticaArancelariaFeignClientConfigTest {

    private final PoliticaArancelariaFeignClientConfig config = new PoliticaArancelariaFeignClientConfig();

    @Test
    void configuraTimeoutsDelProceso() {
        var options = config.politicaArancelariaRequestOptions();

        assertThat(options.connectTimeoutMillis()).isEqualTo(5000);
        assertThat(options.readTimeoutMillis()).isEqualTo(30000);
    }

    @Test
    void soloAgregaRequestIdSinCredenciales() {
        RequestTemplate template = new RequestTemplate();

        config.politicaArancelariaRequestIdInterceptor().apply(template);

        assertThat(template.headers()).containsKey("X-Request-Id");
        assertThat(template.headers()).doesNotContainKeys("X-User-Id", "X-Usuario-Login", "Authorization");
    }
}
