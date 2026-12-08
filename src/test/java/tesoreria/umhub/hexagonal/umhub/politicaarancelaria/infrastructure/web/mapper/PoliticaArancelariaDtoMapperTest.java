package tesoreria.umhub.hexagonal.umhub.politicaarancelaria.infrastructure.web.mapper;

import org.junit.jupiter.api.Test;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.model.ActualizacionPolitica;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.model.DetalleActualizacion;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.model.PreferenciaActualizada;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.infrastructure.web.dto.PoliticaArancelariaWrappedResponse;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PoliticaArancelariaDtoMapperTest {

    private final PoliticaArancelariaDtoMapper mapper = new PoliticaArancelariaDtoMapper();

    private ActualizacionPolitica domain() {
        return ActualizacionPolitica.builder()
                .numeroDocumento("50478688")
                .documentoId(1)
                .dryRun(false)
                .cuotasEvaluadas(8)
                .cuotasActualizadas(2)
                .cuotasOmitidas(0)
                .cuotasError(0)
                .seriesOmitidas(0)
                .importe3Incremento(new BigDecimal("37000.00"))
                .detalles(List.of(DetalleActualizacion.builder()
                        .cuota("15.400.1567.3.1.2")
                        .documentoId(1)
                        .estado("OK")
                        .importe3Antes(new BigDecimal("192500.00"))
                        .importe3Despues(new BigDecimal("211000.00"))
                        .vencimiento3Antes(OffsetDateTime.of(2026, 5, 31, 0, 0, 0, 0, ZoneOffset.ofHours(-3)))
                        .vencimiento3Despues(OffsetDateTime.of(2026, 12, 17, 0, 0, 0, 0, ZoneOffset.ofHours(-3)))
                        .manualAntes(false)
                        .manualDespues(true)
                        .referencia("15.400.1567.3.1.10")
                        .regla("MISMO_PRODUCTO")
                        .valorReferencia(new BigDecimal("211000.00"))
                        .build()))
                .preferenciasVerificadas(2)
                .preferenciasActualizadas(1)
                .preferenciasConsistentes(1)
                .preferenciasOmitidas(0)
                .preferenciasError(0)
                .preferencias(List.of(PreferenciaActualizada.builder()
                        .cuota("15.400.1567.3.1.2")
                        .estado("ACTUALIZADO")
                        .preferenceId("pref-1")
                        .initPoint("https://init/1")
                        .importeAntes(new BigDecimal("192500.00"))
                        .importeDespues(new BigDecimal("211000.00"))
                        .vencimientoAntes(OffsetDateTime.of(2026, 5, 31, 0, 0, 0, 0, ZoneOffset.ofHours(-3)))
                        .vencimientoDespues(OffsetDateTime.of(2026, 12, 17, 0, 0, 0, 0, ZoneOffset.ofHours(-3)))
                        .build()))
                .build();
    }

    @Test
    void mapeaResultadoARespuestaSnakeCase() {
        PoliticaArancelariaWrappedResponse response = mapper.toResponse(domain(), "Actualizacion aplicada");

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getMensaje()).isEqualTo("Actualizacion aplicada");
        assertThat(response.getData().getNumeroDocumento()).isEqualTo("50478688");
        assertThat(response.getData().getDocumentoId()).isEqualTo(1);
        assertThat(response.getData().isDryRun()).isFalse();
        assertThat(response.getData().getCuotasEvaluadas()).isEqualTo(8);
        assertThat(response.getData().getCuotasActualizadas()).isEqualTo(2);
        assertThat(response.getData().getImporte3Incremento()).isEqualByComparingTo("37000.00");
    }

    @Test
    void mapeaDetalleYManualesComoBooleanos() {
        PoliticaArancelariaWrappedResponse.Detalle detalle = mapper.toResponse(domain(), "ok")
                .getData().getDetalles().getFirst();

        assertThat(detalle.getCuota()).isEqualTo("15.400.1567.3.1.2");
        assertThat(detalle.getEstado()).isEqualTo("OK");
        assertThat(detalle.getImporte3Antes()).isEqualByComparingTo("192500.00");
        assertThat(detalle.getImporte3Despues()).isEqualByComparingTo("211000.00");
        assertThat(detalle.isManualAntes()).isFalse();
        assertThat(detalle.isManualDespues()).isTrue();
        assertThat(detalle.getReferencia()).isEqualTo("15.400.1567.3.1.10");
        assertThat(detalle.getRegla()).isEqualTo("MISMO_PRODUCTO");
    }

    @Test
    void mapeaPreferenciasSnakeCase() {
        PoliticaArancelariaWrappedResponse.ActualizacionData data = mapper
                .toResponse(domain(), "ok").getData();

        assertThat(data.getPreferenciasVerificadas()).isEqualTo(2);
        assertThat(data.getPreferenciasActualizadas()).isEqualTo(1);
        assertThat(data.getPreferenciasConsistentes()).isEqualTo(1);
        assertThat(data.getPreferencias()).singleElement().satisfies(preferencia -> {
            assertThat(preferencia.getCuota()).isEqualTo("15.400.1567.3.1.2");
            assertThat(preferencia.getEstado()).isEqualTo("ACTUALIZADO");
            assertThat(preferencia.getPreferenceId()).isEqualTo("pref-1");
            assertThat(preferencia.getInitPoint()).isEqualTo("https://init/1");
            assertThat(preferencia.getImporteDespues()).isEqualByComparingTo("211000.00");
            assertThat(preferencia.getVencimientoDespues()).isNotNull();
        });
    }

    @Test
    void erroresNoLlevanData() {
        PoliticaArancelariaWrappedResponse response = mapper.toDryRunRequired();

        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getData()).isNull();
        assertThat(response.getMensaje()).isEqualTo("dryRun es obligatorio");
    }
}
