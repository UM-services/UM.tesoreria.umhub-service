package tesoreria.umhub.hexagonal.umhub.politicaarancelaria.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.model.ActualizacionPolitica;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.model.DetalleActualizacion;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.model.PreferenciaActualizada;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.infrastructure.web.dto.PoliticaArancelariaWrappedResponse;

@Component
public class PoliticaArancelariaDtoMapper {

    public PoliticaArancelariaWrappedResponse toResponse(ActualizacionPolitica domain, String mensaje) {
        return PoliticaArancelariaWrappedResponse.builder()
                .success(true)
                .data(toData(domain))
                .mensaje(mensaje)
                .build();
    }

    public PoliticaArancelariaWrappedResponse toInvalidDocument() {
        return error("numero_documento invalido: se requieren de 6 a 10 digitos");
    }

    public PoliticaArancelariaWrappedResponse toDryRunRequired() {
        return error("dryRun es obligatorio");
    }

    public PoliticaArancelariaWrappedResponse toInvalidDocumentoId() {
        return error("documento_id invalido");
    }

    public PoliticaArancelariaWrappedResponse toPersonaNotFound() {
        return error("Persona no encontrada");
    }

    public PoliticaArancelariaWrappedResponse toBusinessError(String mensaje) {
        return error(mensaje);
    }

    public PoliticaArancelariaWrappedResponse toBackendUnavailable() {
        return error("El servicio de actualizacion no esta disponible en este momento");
    }

    private PoliticaArancelariaWrappedResponse error(String mensaje) {
        return PoliticaArancelariaWrappedResponse.builder()
                .success(false)
                .mensaje(mensaje)
                .build();
    }

    private PoliticaArancelariaWrappedResponse.ActualizacionData toData(ActualizacionPolitica domain) {
        if (domain == null) {
            return null;
        }
        return PoliticaArancelariaWrappedResponse.ActualizacionData.builder()
                .numeroDocumento(domain.getNumeroDocumento())
                .documentoId(domain.getDocumentoId())
                .dryRun(domain.isDryRun())
                .cuotasEvaluadas(domain.getCuotasEvaluadas())
                .cuotasActualizadas(domain.getCuotasActualizadas())
                .cuotasOmitidas(domain.getCuotasOmitidas())
                .cuotasError(domain.getCuotasError())
                .seriesOmitidas(domain.getSeriesOmitidas())
                .importe3Incremento(domain.getImporte3Incremento())
                .detalles(domain.getDetalles() == null ? null
                        : domain.getDetalles().stream().map(this::toDetalle).toList())
                .preferenciasVerificadas(domain.getPreferenciasVerificadas())
                .preferenciasActualizadas(domain.getPreferenciasActualizadas())
                .preferenciasConsistentes(domain.getPreferenciasConsistentes())
                .preferenciasOmitidas(domain.getPreferenciasOmitidas())
                .preferenciasError(domain.getPreferenciasError())
                .preferencias(domain.getPreferencias() == null ? null
                        : domain.getPreferencias().stream().map(this::toPreferencia).toList())
                .build();
    }

    private PoliticaArancelariaWrappedResponse.Preferencia toPreferencia(PreferenciaActualizada domain) {
        if (domain == null) {
            return null;
        }
        return PoliticaArancelariaWrappedResponse.Preferencia.builder()
                .cuota(domain.getCuota())
                .estado(domain.getEstado())
                .preferenceId(domain.getPreferenceId())
                .initPoint(domain.getInitPoint())
                .importeAntes(domain.getImporteAntes())
                .importeDespues(domain.getImporteDespues())
                .vencimientoAntes(domain.getVencimientoAntes())
                .vencimientoDespues(domain.getVencimientoDespues())
                .error(domain.getError())
                .build();
    }

    private PoliticaArancelariaWrappedResponse.Detalle toDetalle(DetalleActualizacion domain) {
        if (domain == null) {
            return null;
        }
        return PoliticaArancelariaWrappedResponse.Detalle.builder()
                .cuota(domain.getCuota())
                .documentoId(domain.getDocumentoId())
                .estado(domain.getEstado())
                .motivo(domain.getMotivo())
                .importe3Antes(domain.getImporte3Antes())
                .importe3Despues(domain.getImporte3Despues())
                .vencimiento3Antes(domain.getVencimiento3Antes())
                .vencimiento3Despues(domain.getVencimiento3Despues())
                .manualAntes(domain.isManualAntes())
                .manualDespues(domain.isManualDespues())
                .referencia(domain.getReferencia())
                .regla(domain.getRegla())
                .valorReferencia(domain.getValorReferencia())
                .build();
    }
}
