package tesoreria.umhub.hexagonal.umhub.politicaarancelaria.infrastructure.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "tesoreria-core-service", contextId = "politicaArancelariaClient",
        configuration = PoliticaArancelariaFeignClientConfig.class)
public interface PoliticaArancelariaFeignClient {

    @PostMapping("/api/tesoreria/core/politicaArancelaria/persona/{personaId}")
    BackendPoliticaResponse actualizar(@PathVariable("personaId") String personaId,
                                       @RequestBody BackendPoliticaRequest request);
}
