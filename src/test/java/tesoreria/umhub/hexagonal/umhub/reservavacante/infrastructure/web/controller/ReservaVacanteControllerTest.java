package tesoreria.umhub.hexagonal.umhub.reservavacante.infrastructure.web.controller;

import feign.FeignException;
import feign.Request;
import feign.Response;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import tesoreria.umhub.hexagonal.umhub.reservavacante.application.service.ReservaVacanteService;
import tesoreria.umhub.hexagonal.umhub.reservavacante.domain.model.ReservaVacante;
import tesoreria.umhub.hexagonal.umhub.reservavacante.infrastructure.web.mapper.ReservaVacanteDtoMapper;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@WebMvcTest(ReservaVacanteController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(ReservaVacanteDtoMapper.class)
class ReservaVacanteControllerTest {

    private static final String CREATE_URL = "/api/tesoreria/umhub/reservaVacante/vacante/add";
    private static final String STATUS_URL = "/api/tesoreria/umhub/reservaVacante/reserva/status/";
    private static final UUID RESERVA_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private static final UUID CAMPANHA_ID = UUID.fromString("660e8400-e29b-41d4-a716-446655440001");

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private ReservaVacanteService reservaVacanteService;

    private String bodyValido() {
        return """
                {
                  "tipo_documento": 1,
                  "numero_documento": "30123456",
                  "nombre": "Maria",
                  "apellido": "Garcia",
                  "email": "maria@example.com",
                  "campanha_id": "%s"
                }
                """.formatted(CAMPANHA_ID);
    }

    private ReservaVacante reserva() {
        return ReservaVacante.builder()
                .id(RESERVA_ID)
                .tipoDocumento(1)
                .numeroDocumento("30123456")
                .nombre("Maria")
                .apellido("Garcia")
                .email("maria@example.com")
                .campanhaId(CAMPANHA_ID)
                .status("pendiente")
                .importe(new BigDecimal("20000.00"))
                .initPoint("https://mp/init")
                .creadoEn(LocalDateTime.of(2026, 12, 22, 12, 0))
                .actualizadoEn(LocalDateTime.of(2026, 12, 22, 12, 0))
                .build();
    }

    @Test
    void creaReservaYDevuelveContratoSnakeCase() {
        when(reservaVacanteService.createReservaVacante(any())).thenReturn(reserva());

        var response = mockMvc.post().uri(CREATE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(bodyValido())
                .assertThat().hasStatus(201);

        response.bodyJson().extractingPath("$.success").isEqualTo(true);
        response.bodyJson().extractingPath("$.data.id").isEqualTo(RESERVA_ID.toString());
        response.bodyJson().extractingPath("$.data.numero_documento").isEqualTo("30123456");
        response.bodyJson().extractingPath("$.data.campanha_id").isEqualTo(CAMPANHA_ID.toString());
        response.bodyJson().extractingPath("$.data.init_point").isEqualTo("https://mp/init");
        response.bodyJson().extractingPath("$.mensaje").isEqualTo("Reserva creada exitosamente");

        ArgumentCaptor<ReservaVacante> captor = ArgumentCaptor.forClass(ReservaVacante.class);
        verify(reservaVacanteService).createReservaVacante(captor.capture());
        assertThat(captor.getValue().getTipoDocumento()).isEqualTo(1);
        assertThat(captor.getValue().getCampanhaId()).isEqualTo(CAMPANHA_ID);
    }

    @Test
    void rechazaTipoDocumentoFaltanteSinLlamarAlBackend() {
        var response = mockMvc.post().uri(CREATE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"numero_documento\":\"30123456\",\"campanha_id\":\"" + CAMPANHA_ID + "\"}")
                .assertThat().hasStatus(400);

        response.bodyJson().extractingPath("$.success").isEqualTo(false);
        response.bodyJson().extractingPath("$.mensaje").isEqualTo("Falta tipo_documento");
        verifyNoInteractions(reservaVacanteService);
    }

    @Test
    void rechazaCampanhaFaltanteSinLlamarAlBackend() {
        var response = mockMvc.post().uri(CREATE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"tipo_documento\":1,\"numero_documento\":\"30123456\"}")
                .assertThat().hasStatus(400);

        response.bodyJson().extractingPath("$.mensaje").isEqualTo("Falta campanha_id");
        verifyNoInteractions(reservaVacanteService);
    }

    @Test
    void rechazaNumeroDocumentoSinDigitos() {
        var response = mockMvc.post().uri(CREATE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"tipo_documento\":1,\"numero_documento\":\"abc\",\"campanha_id\":\"" + CAMPANHA_ID + "\"}")
                .assertThat().hasStatus(400);

        response.bodyJson().extractingPath("$.mensaje")
                .isEqualTo("numero_documento debe contener al menos un digito");
        verifyNoInteractions(reservaVacanteService);
    }

    @Test
    void traduce400DeCoreA400ConElDetalleDelBackend() {
        when(reservaVacanteService.createReservaVacante(any()))
                .thenThrow(feignException(400, "{\"status\":400,\"error\":\"Bad Request\",\"message\":\"Falta campanhaId\"}"));

        var response = mockMvc.post().uri(CREATE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(bodyValido())
                .assertThat().hasStatus(400);

        response.bodyJson().extractingPath("$.success").isEqualTo(false);
        response.bodyJson().extractingPath("$.mensaje")
                .isEqualTo("No se pudo crear la reserva vacante: Falta campanhaId");
    }

    @Test
    void traduce422DeCoreA400ConMensajeSeguro() {
        when(reservaVacanteService.createReservaVacante(any()))
                .thenThrow(feignException(422, "{\"status\":422,\"error\":\"Unprocessable Entity\"}"));

        var response = mockMvc.post().uri(CREATE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(bodyValido())
                .assertThat().hasStatus(400);

        response.bodyJson().extractingPath("$.success").isEqualTo(false);
        response.bodyJson().extractingPath("$.mensaje")
                .isEqualTo("No se pudo crear la reserva vacante: solicitud invalida");
    }

    @Test
    void responde502CuandoCoreNoEstaDisponible() {
        when(reservaVacanteService.createReservaVacante(any()))
                .thenThrow(feignException(503, "{\"status\":503}"));

        var response = mockMvc.post().uri(CREATE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(bodyValido())
                .assertThat().hasStatus(502);

        response.bodyJson().extractingPath("$.success").isEqualTo(false);
        response.bodyJson().extractingPath("$.mensaje")
                .isEqualTo("El servicio de tesoreria no esta disponible en este momento");
    }

    @Test
    void consultaEstadoInexistenteDevuelve404Envuelto() {
        when(reservaVacanteService.getStatus(RESERVA_ID)).thenReturn(null);

        var response = mockMvc.get().uri(STATUS_URL + RESERVA_ID)
                .assertThat().hasStatus(404);

        response.bodyJson().extractingPath("$.success").isEqualTo(false);
        response.bodyJson().extractingPath("$.mensaje").isEqualTo("Reserva vacante no encontrada");
    }

    @Test
    void traduce404DeCoreEnConsultaA404() {
        when(reservaVacanteService.getStatus(RESERVA_ID))
                .thenThrow(feignException(404, "{\"status\":404}"));

        var response = mockMvc.get().uri(STATUS_URL + RESERVA_ID)
                .assertThat().hasStatus(404);

        response.bodyJson().extractingPath("$.success").isEqualTo(false);
        response.bodyJson().extractingPath("$.mensaje").isEqualTo("Reserva vacante no encontrada");
    }

    @Test
    void traduceFallo5xxDeCoreEnConsultaA502() {
        when(reservaVacanteService.getStatus(RESERVA_ID))
                .thenThrow(feignException(500, "{\"status\":500}"));

        mockMvc.get().uri(STATUS_URL + RESERVA_ID)
                .assertThat().hasStatus(502);

        verify(reservaVacanteService).getStatus(RESERVA_ID);
        verify(reservaVacanteService, never()).createReservaVacante(any());
    }

    private FeignException feignException(int status, String body) {
        Request request = Request.create(Request.HttpMethod.POST, "http://core/reservaVacante",
                Map.of(), (byte[]) null, null);
        Response response = Response.builder()
                .status(status)
                .reason("error")
                .request(request)
                .headers(Map.of())
                .body(body, StandardCharsets.UTF_8)
                .build();
        return FeignException.errorStatus("ReservaVacanteFeignClient#createReservaVacante", response);
    }
}
