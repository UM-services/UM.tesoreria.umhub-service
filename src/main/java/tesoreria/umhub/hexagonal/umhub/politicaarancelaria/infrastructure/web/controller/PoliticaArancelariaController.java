package tesoreria.umhub.hexagonal.umhub.politicaarancelaria.infrastructure.web.controller;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.application.service.PoliticaArancelariaService;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.model.ActualizacionPolitica;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.infrastructure.web.dto.PoliticaArancelariaRequest;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.infrastructure.web.dto.PoliticaArancelariaWrappedResponse;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.infrastructure.web.mapper.PoliticaArancelariaDtoMapper;

import java.util.regex.Pattern;

/**
 * Endpoint publico del hub para solicitar la actualizacion de P.A. de un documento.
 * Queda bajo /persona para heredar ApiKeyFilter y RateLimitFilter.
 */
@RestController
@RequestMapping("/api/tesoreria/umhub/persona")
@RequiredArgsConstructor
@Slf4j
public class PoliticaArancelariaController {

    private static final Pattern NUMERO_DOCUMENTO = Pattern.compile("\\d{6,10}");

    private final PoliticaArancelariaService politicaArancelariaService;
    private final PoliticaArancelariaDtoMapper dtoMapper;

    @PostMapping("/{numeroDocumento}/politicaArancelaria")
    public ResponseEntity<PoliticaArancelariaWrappedResponse> actualizar(
            @PathVariable String numeroDocumento,
            @RequestBody(required = false) PoliticaArancelariaRequest request) {

        if (!NUMERO_DOCUMENTO.matcher(numeroDocumento).matches()) {
            return ResponseEntity.badRequest().body(dtoMapper.toInvalidDocument());
        }
        if (request == null || request.getDryRun() == null) {
            return ResponseEntity.badRequest().body(dtoMapper.toDryRunRequired());
        }
        if (request.getDocumentoId() != null && request.getDocumentoId() <= 0) {
            return ResponseEntity.badRequest().body(dtoMapper.toInvalidDocumentoId());
        }

        try {
            ActualizacionPolitica resultado = politicaArancelariaService.actualizar(
                    numeroDocumento, request.getDocumentoId(), request.getDryRun());
            return ResponseEntity.ok(dtoMapper.toResponse(resultado, mensaje(resultado)));
        } catch (FeignException e) {
            return mapFeignException(numeroDocumento, e);
        }
    }

    private String mensaje(ActualizacionPolitica resultado) {
        if (resultado.isDryRun()) {
            return "Simulacion realizada";
        }
        if (resultado.getCuotasActualizadas() > 0) {
            return "Actualizacion aplicada";
        }
        return "Sin cuotas para actualizar";
    }

    private ResponseEntity<PoliticaArancelariaWrappedResponse> mapFeignException(
            String numeroDocumento, FeignException exception) {
        int status = exception.status();
        log.error("Fallo la actualizacion de P.A. para el documento {} (status {})", numeroDocumento, status);
        if (status == 404) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(dtoMapper.toPersonaNotFound());
        }
        if (status == 400 || status == 422) {
            return ResponseEntity.status(status).body(dtoMapper.toBusinessError(
                    "No se pudo aplicar la actualizacion"));
        }
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(dtoMapper.toBackendUnavailable());
    }
}
