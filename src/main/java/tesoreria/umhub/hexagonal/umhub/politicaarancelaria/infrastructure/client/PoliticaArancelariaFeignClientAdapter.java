package tesoreria.umhub.hexagonal.umhub.politicaarancelaria.infrastructure.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.model.ActualizacionPolitica;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.model.DetalleActualizacion;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.model.PreferenciaActualizada;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.ports.out.PoliticaArancelariaExternalService;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class PoliticaArancelariaFeignClientAdapter implements PoliticaArancelariaExternalService {

    private final PoliticaArancelariaFeignClient feignClient;

    @Override
    public ActualizacionPolitica actualizar(String numeroDocumento, Integer documentoId, boolean dryRun) {
        BackendPoliticaResponse response = feignClient.actualizar(numeroDocumento,
                new BackendPoliticaRequest(documentoId, dryRun));
        return toDomain(numeroDocumento, response);
    }

    private ActualizacionPolitica toDomain(String numeroDocumento, BackendPoliticaResponse response) {
        if (response == null) {
            return ActualizacionPolitica.builder()
                    .numeroDocumento(numeroDocumento)
                    .detalles(List.of())
                    .build();
        }
        return ActualizacionPolitica.builder()
                .numeroDocumento(numeroDocumento)
                .documentoId(response.getDocumentoId())
                .dryRun(response.isDryRun())
                .cuotasEvaluadas(response.getCuotasEvaluadas())
                .cuotasActualizadas(response.getCuotasActualizadas())
                .cuotasOmitidas(response.getCuotasOmitidas())
                .cuotasError(response.getCuotasError())
                .seriesOmitidas(response.getSeriesOmitidas())
                .importe3Incremento(response.getImporte3Incremento() == null
                        ? BigDecimal.ZERO : response.getImporte3Incremento())
                .detalles(response.getDetalles() == null ? List.of()
                        : response.getDetalles().stream().map(this::toDetalle).toList())
                .preferenciasVerificadas(response.getPreferenciasVerificadas())
                .preferenciasActualizadas(response.getPreferenciasActualizadas())
                .preferenciasConsistentes(response.getPreferenciasConsistentes())
                .preferenciasOmitidas(response.getPreferenciasOmitidas())
                .preferenciasError(response.getPreferenciasError())
                .preferencias(response.getPreferencias() == null ? List.of()
                        : response.getPreferencias().stream().map(this::toPreferencia).toList())
                .build();
    }

    private PreferenciaActualizada toPreferencia(BackendPoliticaResponse.BackendPreferencia preferencia) {
        if (preferencia == null) {
            return null;
        }
        return PreferenciaActualizada.builder()
                .cuota(preferencia.getCuotaKey())
                .estado(preferencia.getEstado())
                .preferenceId(preferencia.getPreferenceId())
                .initPoint(preferencia.getInitPoint())
                .importeAntes(preferencia.getImporteAntes())
                .importeDespues(preferencia.getImporteDespues())
                .vencimientoAntes(preferencia.getFechaVencimientoAntes())
                .vencimientoDespues(preferencia.getFechaVencimientoDespues())
                .error(preferencia.getError())
                .build();
    }

    private DetalleActualizacion toDetalle(BackendPoliticaResponse.BackendDetalle detalle) {
        if (detalle == null) {
            return null;
        }
        return DetalleActualizacion.builder()
                .cuota(detalle.getCuotaKey())
                .documentoId(detalle.getDocumentoId())
                .estado(detalle.getEstado())
                .motivo(detalle.getMotivo())
                .importe3Antes(detalle.getImporte3Antes())
                .importe3Despues(detalle.getImporte3Despues())
                .vencimiento3Antes(detalle.getVencimiento3Antes())
                .vencimiento3Despues(detalle.getVencimiento3Despues())
                .manualAntes(esManual(detalle.getManualAntes()))
                .manualDespues(esManual(detalle.getManualDespues()))
                .referencia(detalle.getReferenciaKey())
                .regla(detalle.getRegla())
                .valorReferencia(detalle.getValorReferencia())
                .build();
    }

    private boolean esManual(Byte valor) {
        return valor != null && valor == 1;
    }
}
