package tesoreria.umhub.hexagonal.umhub.reservavacante.infrastructure.web.controller;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tesoreria.umhub.hexagonal.umhub.reservavacante.application.service.ReservaVacanteService;
import tesoreria.umhub.hexagonal.umhub.reservavacante.domain.model.ReservaVacante;
import tesoreria.umhub.hexagonal.umhub.reservavacante.infrastructure.web.dto.ReservaVacanteRequest;
import tesoreria.umhub.hexagonal.umhub.reservavacante.infrastructure.web.dto.ReservaVacanteWrappedResponse;
import tesoreria.umhub.hexagonal.umhub.reservavacante.infrastructure.web.mapper.ReservaVacanteDtoMapper;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/tesoreria/umhub/reservaVacante")
@RequiredArgsConstructor
@Slf4j
public class ReservaVacanteController {

    private static final Pattern DIGITOS = Pattern.compile("\\d");
    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    private final ReservaVacanteService reservaVacanteService;
    private final ReservaVacanteDtoMapper dtoMapper;

    @PostMapping("/vacante/add")
    public ResponseEntity<ReservaVacanteWrappedResponse> create(@RequestBody ReservaVacanteRequest request) {
        if (request == null) {
            return ResponseEntity.badRequest().body(dtoMapper.toMissingRequest());
        }
        if (request.getTipoDocumento() == null) {
            return ResponseEntity.badRequest().body(dtoMapper.toMissingTipoDocumento());
        }
        if (request.getCampanhaId() == null) {
            return ResponseEntity.badRequest().body(dtoMapper.toMissingCampanhaId());
        }
        if (request.getNumeroDocumento() == null || request.getNumeroDocumento().isBlank()) {
            return ResponseEntity.badRequest().body(dtoMapper.toMissingNumeroDocumento());
        }
        if (!DIGITOS.matcher(request.getNumeroDocumento()).find()) {
            return ResponseEntity.badRequest().body(dtoMapper.toInvalidNumeroDocumento());
        }

        try {
            ReservaVacante domain = dtoMapper.toDomain(request);
            ReservaVacante created = reservaVacanteService.createReservaVacante(domain);
            ReservaVacanteWrappedResponse response = dtoMapper.toWrappedResponse(created, "Reserva creada exitosamente");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (FeignException e) {
            return mapCreateFeignException(e);
        }
    }

    @GetMapping("/reserva/status/{id}")
    public ResponseEntity<ReservaVacanteWrappedResponse> getStatus(@PathVariable UUID id) {
        try {
            ReservaVacante domain = reservaVacanteService.getStatus(id);
            if (domain == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(dtoMapper.toReservaNotFound());
            }
            ReservaVacanteWrappedResponse response = dtoMapper.toWrappedResponse(domain, "Estado consultado exitosamente");
            return ResponseEntity.ok(response);
        } catch (FeignException e) {
            return mapStatusFeignException(e);
        }
    }

    private ResponseEntity<ReservaVacanteWrappedResponse> mapCreateFeignException(FeignException exception) {
        int status = exception.status();
        log.error("Fallo la creacion de reserva vacante en tesoreria-core (status {})", status);
        if (status >= 400 && status < 500) {
            String mensaje = backendDetail(exception)
                    .map(detail -> "No se pudo crear la reserva vacante: " + detail)
                    .orElse("No se pudo crear la reserva vacante: solicitud invalida");
            return ResponseEntity.badRequest().body(dtoMapper.toErrorResponse(mensaje));
        }
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(dtoMapper.toBackendUnavailable());
    }

    private ResponseEntity<ReservaVacanteWrappedResponse> mapStatusFeignException(FeignException exception) {
        int status = exception.status();
        log.error("Fallo la consulta de reserva vacante en tesoreria-core (status {})", status);
        if (status == 404) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(dtoMapper.toReservaNotFound());
        }
        if (status >= 400 && status < 500) {
            String mensaje = backendDetail(exception)
                    .map(detail -> "No se pudo consultar la reserva vacante: " + detail)
                    .orElse("No se pudo consultar la reserva vacante: solicitud invalida");
            return ResponseEntity.badRequest().body(dtoMapper.toErrorResponse(mensaje));
        }
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(dtoMapper.toBackendUnavailable());
    }

    private Optional<String> backendDetail(FeignException exception) {
        String body = exception.contentUTF8();
        if (body == null || body.isBlank()) {
            return Optional.empty();
        }
        try {
            JsonNode root = JSON_MAPPER.readTree(body);
            JsonNode message = root == null ? null : root.get("message");
            if (message == null || message.isNull()) {
                return Optional.empty();
            }
            String detail = message.asString();
            return detail == null || detail.isBlank() ? Optional.empty() : Optional.of(detail);
        } catch (RuntimeException e) {
            log.debug("No se pudo leer el detalle del error de tesoreria-core", e);
            return Optional.empty();
        }
    }
}
