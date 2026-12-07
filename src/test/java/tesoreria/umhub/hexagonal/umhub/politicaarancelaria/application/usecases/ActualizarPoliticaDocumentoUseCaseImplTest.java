package tesoreria.umhub.hexagonal.umhub.politicaarancelaria.application.usecases;

import org.junit.jupiter.api.Test;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.model.ActualizacionPolitica;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.ports.out.PoliticaArancelariaExternalService;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ActualizarPoliticaDocumentoUseCaseImplTest {

    private final PoliticaArancelariaExternalService externalService =
            mock(PoliticaArancelariaExternalService.class);
    private final ActualizarPoliticaDocumentoUseCaseImpl useCase =
            new ActualizarPoliticaDocumentoUseCaseImpl(externalService);

    @Test
    void delegaEnElPuertoConLosParametrosRecibidos() {
        ActualizacionPolitica esperado = ActualizacionPolitica.builder()
                .numeroDocumento("50478688").dryRun(true)
                .importe3Incremento(BigDecimal.ZERO).build();
        when(externalService.actualizar("50478688", 1, true)).thenReturn(esperado);

        ActualizacionPolitica resultado = useCase.actualizar("50478688", 1, true);

        assertThat(resultado).isSameAs(esperado);
        verify(externalService).actualizar("50478688", 1, true);
    }
}
