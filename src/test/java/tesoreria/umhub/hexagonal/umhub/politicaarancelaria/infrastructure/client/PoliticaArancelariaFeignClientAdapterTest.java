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
        return BackendPoliticaResponse.builder()
                .personaId(new BigDecimal("50478688"))
                .documentoId(1)
                .dryRun(false)
                .cuotasEvaluadas(8)
                .cuotasActualizadas(2)
                .importe3Incremento(new BigDecimal("37000.00"))
                .detalles(List.of(BackendPoliticaResponse.BackendDetalle.builder()
                        .cuotaKey("15.400.1567.3.1.2")
                        .documentoId(1)
                        .estado("OK")
                        .importe3Antes(new BigDecimal("192500.00"))
                        .importe3Despues(new BigDecimal("211000.00"))
                        .vencimiento3Antes(OffsetDateTime.of(2026, 5, 31, 0, 0, 0, 0, ZoneOffset.ofHours(-3)))
                        .vencimiento3Despues(OffsetDateTime.of(2026, 12, 17, 0, 0, 0, 0, ZoneOffset.ofHours(-3)))
                        .manualAntes((byte) 0)
                        .manualDespues((byte) 1)
                        .referenciaKey("15.400.1567.3.1.10")
                        .regla("MISMO_PRODUCTO")
                        .valorReferencia(new BigDecimal("211000.00"))
                        .build()))
                .preferenciasVerificadas(2)
                .preferenciasActualizadas(1)
                .preferenciasConsistentes(1)
                .preferencias(List.of(BackendPoliticaResponse.BackendPreferencia.builder()
                        .chequeraCuotaId(12345L)
                        .cuotaKey("15.400.1567.3.1.2")
                        .estado("ACTUALIZADO")
                        .preferenceId("pref-1")
                        .initPoint("https://init/1")
                        .importeAntes(new BigDecimal("192500.00"))
                        .importeDespues(new BigDecimal("211000.00"))
                        .fechaVencimientoAntes(OffsetDateTime.of(2026, 5, 31, 0, 0, 0, 0, ZoneOffset.ofHours(-3)))
                        .fechaVencimientoDespues(OffsetDateTime.of(2026, 12, 17, 0, 0, 0, 0, ZoneOffset.ofHours(-3)))
                        .build()))
                .build();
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
        assertThat(resultado.getPreferenciasVerificadas()).isEqualTo(2);
        assertThat(resultado.getPreferenciasActualizadas()).isEqualTo(1);
        assertThat(resultado.getPreferenciasConsistentes()).isEqualTo(1);
        assertThat(resultado.getPreferencias()).singleElement().satisfies(preferencia -> {
            assertThat(preferencia.getCuota()).isEqualTo("15.400.1567.3.1.2");
            assertThat(preferencia.getEstado()).isEqualTo("ACTUALIZADO");
            assertThat(preferencia.getPreferenceId()).isEqualTo("pref-1");
            assertThat(preferencia.getInitPoint()).isEqualTo("https://init/1");
            assertThat(preferencia.getImporteDespues()).isEqualByComparingTo("211000.00");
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
                BackendPoliticaResponse.builder()
                        .personaId(new BigDecimal("50478688"))
                        .documentoId(1)
                        .dryRun(true)
                        .build());

        ActualizacionPolitica resultado = adapter.actualizar("50478688", null, true);

        assertThat(resultado.getImporte3Incremento()).isEqualByComparingTo("0");
        assertThat(resultado.getDetalles()).isEmpty();
        assertThat(resultado.getPreferencias()).isEmpty();
    }
}
