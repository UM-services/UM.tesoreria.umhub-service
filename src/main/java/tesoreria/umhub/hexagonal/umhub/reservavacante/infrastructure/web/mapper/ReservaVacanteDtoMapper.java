package tesoreria.umhub.hexagonal.umhub.reservavacante.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import tesoreria.umhub.hexagonal.umhub.reservavacante.domain.model.ReservaVacante;
import tesoreria.umhub.hexagonal.umhub.reservavacante.infrastructure.web.dto.ReservaVacanteRequest;
import tesoreria.umhub.hexagonal.umhub.reservavacante.infrastructure.web.dto.ReservaVacanteWrappedResponse;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class ReservaVacanteDtoMapper {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'");

    public ReservaVacante toDomain(ReservaVacanteRequest request) {
        if (request == null) return null;
        return ReservaVacante.builder()
                .tipoDocumento(request.getTipoDocumento())
                .numeroDocumento(request.getNumeroDocumento())
                .nombre(request.getNombre())
                .apellido(request.getApellido())
                .email(request.getEmail())
                .campanhaId(request.getCampanhaId())
                .importe(request.getImporte())
                .build();
    }

    public ReservaVacanteWrappedResponse toWrappedResponse(ReservaVacante domain, String message) {
        if (domain == null) return null;

        String creadoEnStr = domain.getCreadoEn() != null ? domain.getCreadoEn().format(FORMATTER) : null;
        String actualizadoEnStr = domain.getActualizadoEn() != null ? domain.getActualizadoEn().format(FORMATTER) : null;

        ReservaVacanteWrappedResponse.ReservaVacanteData data = ReservaVacanteWrappedResponse.ReservaVacanteData.builder()
                .id(domain.getId())
                .tipoDocumento(domain.getTipoDocumento())
                .numeroDocumento(domain.getNumeroDocumento())
                .nombre(domain.getNombre())
                .apellido(domain.getApellido())
                .email(domain.getEmail())
                .campanhaId(domain.getCampanhaId())
                .status(domain.getStatus() != null ? domain.getStatus() : "pendiente")
                .initPoint(domain.getInitPoint() != null ? domain.getInitPoint() : "")
                .importe(domain.getImporte())
                .creadoEn(creadoEnStr)
                .actualizadoEn(actualizadoEnStr)
                .build();

        return ReservaVacanteWrappedResponse.builder()
                .success(true)
                .data(data)
                .mensaje(message)
                .build();
    }

    public ReservaVacanteWrappedResponse toMissingRequest() {
        return error("Solicitud de reserva vacante requerida");
    }

    public ReservaVacanteWrappedResponse toMissingTipoDocumento() {
        return error("Falta tipo_documento");
    }

    public ReservaVacanteWrappedResponse toMissingCampanhaId() {
        return error("Falta campanha_id");
    }

    public ReservaVacanteWrappedResponse toMissingNumeroDocumento() {
        return error("Falta numero_documento");
    }

    public ReservaVacanteWrappedResponse toInvalidNumeroDocumento() {
        return error("numero_documento debe contener al menos un digito");
    }

    public ReservaVacanteWrappedResponse toErrorResponse(String mensaje) {
        return error(mensaje);
    }

    public ReservaVacanteWrappedResponse toReservaNotFound() {
        return error("Reserva vacante no encontrada");
    }

    public ReservaVacanteWrappedResponse toBackendUnavailable() {
        return error("El servicio de tesoreria no esta disponible en este momento");
    }

    private ReservaVacanteWrappedResponse error(String mensaje) {
        return ReservaVacanteWrappedResponse.builder()
                .success(false)
                .mensaje(mensaje)
                .build();
    }
}
