package tesoreria.umhub.hexagonal.umhub.politicaarancelaria.infrastructure.client;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.model.ActualizacionPolitica;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PoliticaArancelariaFeignClientAdapterTest {

    private final PoliticaArancelariaFeignClient feignClient =
            mock(PoliticaArancelariaFeignClient.class);
    private final PoliticaArancelariaFeignClientAdapter adapter =
            new PoliticaArancelariaFeignClientAdapter(feignClient);

    private BackendPoliticaResponse backend() {
        return new BackendPoliticaResponse(
                new BigDecimal("50478688"), 1, false, 8, 2, 0, 0, 0,
                new BigDecimal("37000.00"),
                List.of(new BackendPoliticaResponse.BackendDetalle(
                        "15.400.1567.3.1.2", 1, "OK", null,
                        new BigDecimal("192500.00"), new BigDecimal("211000.00"),
                        OffsetDateTime.of(2026, 5, 31, 0, 0, 0, 0, ZoneOffset.ofHours(-3)),
                        OffsetDateTime.of(2026, 12, 17, 0, 0, 0, 0, ZoneOffset.ofHours(-3)),
                        (byte) 0, (byte) 1,
                        "15.400.1567.3.1.10", "MISMO_PRODUCTO", new BigDecimal("211000.00"))));
    }

    @Test
    void mapeaRespuestaDelBackendAlDominio() {
        when(feignClient.actualizar(eq("50478688"), any())).thenReturn(backend());

        ActualizacionPolitica resultado = adapter.actualizar("50478688", 1, false);

        assertThat(resultado.getNumeroDocumento()).isEqualTo("50478688");
        assertThat(resultado.getDocumentoId()).isEqualTo(1);
        assertThat(resultado.isDryRun()).isFalse();
        assertThat(resultado.getCuotasEvaluadas()).isEqualTo(8);
        assertThat(resultado.getCuotasActualizadas()).isEqualTo(2);
        assertThat(resultado.getImporte3Incremento()).isEqualByComparingTo("37000.00");
        assertThat(resultado.getDetalles()).singleElement().satisfies(detalle -> {
            assertThat(detalle.getCuota()).isEqualTo("15.400.1567.3.1.2");
            assertThat(detalle.getEstado()).isEqualTo("OK");
            assertThat(detalle.getImporte3Antes()).isEqualByComparingTo("192500.00");
            assertThat(detalle.getImporte3Despues()).isEqualByComparingTo("211000.00");
            assertThat(detalle.isManualAntes()).isFalse();
            assertThat(detalle.isManualDespues()).isTrue();
            assertThat(detalle.getReferencia()).isEqualTo("15.400.1567.3.1.10");
            assertThat(detalle.getRegla()).isEqualTo("MISMO_PRODUCTO");
        });
    }

    @Test
    void enviaElDocumentoYElDryRunAlBackend() {
        when(feignClient.actualizar(eq("50478688"), any())).thenReturn(backend());

        adapter.actualizar("50478688", 1, true);

        ArgumentCaptor<BackendPoliticaRequest> captor = ArgumentCaptor.forClass(BackendPoliticaRequest.class);
        verify(feignClient).actualizar(eq("50478688"), captor.capture());
        assertThat(captor.getValue().documentoId()).isEqualTo(1);
        assertThat(captor.getValue().dryRun()).isTrue();
    }

    @Test
    void noCacheaLaMutacion() {
        when(feignClient.actualizar(eq("50478688"), any())).thenReturn(backend());

        adapter.actualizar("50478688", 1, false);
        adapter.actualizar("50478688", 1, false);

        verify(feignClient, times(2)).actualizar(eq("50478688"), any());
    }

    @Test
    void importeIncrementoNuloSeNormalizaACero() {
        when(feignClient.actualizar(eq("50478688"), any())).thenReturn(
                new BackendPoliticaResponse(new BigDecimal("50478688"), 1, true,
                        0, 0, 0, 0, 0, null, null));

        ActualizacionPolitica resultado = adapter.actualizar("50478688", null, true);

        assertThat(resultado.getImporte3Incremento()).isEqualByComparingTo("0");
        assertThat(resultado.getDetalles()).isEmpty();
    }
}
