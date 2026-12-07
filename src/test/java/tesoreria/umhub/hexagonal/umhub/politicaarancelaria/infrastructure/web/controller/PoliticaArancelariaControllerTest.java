package tesoreria.umhub.hexagonal.umhub.politicaarancelaria.infrastructure.web.controller;

import feign.FeignException;
import feign.Request;
import feign.Response;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.application.service.PoliticaArancelariaService;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.model.ActualizacionPolitica;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.infrastructure.web.mapper.PoliticaArancelariaDtoMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebMvcTest(PoliticaArancelariaController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(PoliticaArancelariaDtoMapper.class)
class PoliticaArancelariaControllerTest {

    private static final String URL = "/api/tesoreria/umhub/persona/50478688/politicaArancelaria";

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private PoliticaArancelariaService politicaArancelariaService;

    private ActualizacionPolitica resultado(boolean dryRun, int actualizadas) {
        return ActualizacionPolitica.builder()
                .numeroDocumento("50478688")
                .documentoId(1)
                .dryRun(dryRun)
                .cuotasEvaluadas(8)
                .cuotasActualizadas(actualizadas)
                .cuotasOmitidas(0)
                .cuotasError(0)
                .seriesOmitidas(0)
                .importe3Incremento(new BigDecimal("37000.00"))
                .detalles(List.of())
                .build();
    }

    @Test
    void rechazaNumeroInvalidoSinLlamarAlServicio() {
        mockMvc.post().uri("/api/tesoreria/umhub/persona/123/politicaArancelaria")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"dryRun\":true}")
                .assertThat().hasStatus(400);

        verify(politicaArancelariaService, never()).actualizar(anyString(), any(), anyBoolean());
    }

    @Test
    void exigeDryRunExplicito() {
        mockMvc.post().uri(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
                .assertThat().hasStatus(400);

        verify(politicaArancelariaService, never()).actualizar(anyString(), any(), anyBoolean());
    }

    @Test
    void simulaSinEscribir() {
        when(politicaArancelariaService.actualizar("50478688", 1, true))
                .thenReturn(resultado(true, 0));

        var response = mockMvc.post().uri(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"documentoId\":1,\"dryRun\":true}")
                .assertThat().hasStatusOk();

        response.bodyJson().extractingPath("$.data.dry_run").isEqualTo(true);
        response.bodyJson().extractingPath("$.data.numero_documento").isEqualTo("50478688");
        response.bodyJson().extractingPath("$.mensaje").isEqualTo("Simulacion realizada");
    }

    @Test
    void aplicaYDevuelveContadores() {
        when(politicaArancelariaService.actualizar("50478688", 1, false))
                .thenReturn(resultado(false, 2));

        var response = mockMvc.post().uri(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"documentoId\":1,\"dryRun\":false}")
                .assertThat().hasStatusOk();

        response.bodyJson().extractingPath("$.data.cuotas_actualizadas").isEqualTo(2);
        response.bodyJson().extractingPath("$.data.importe3_incremento").isEqualTo(37000.00);
        response.bodyJson().extractingPath("$.mensaje").isEqualTo("Actualizacion aplicada");
    }

    @Test
    void documentoInexistenteDevuelveCeroYNoError() {
        when(politicaArancelariaService.actualizar("50478688", null, false))
                .thenReturn(ActualizacionPolitica.builder()
                        .numeroDocumento("50478688")
                        .dryRun(false)
                        .cuotasEvaluadas(0)
                        .cuotasActualizadas(0)
                        .importe3Incremento(BigDecimal.ZERO)
                        .detalles(List.of())
                        .build());

        var response = mockMvc.post().uri(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"dryRun\":false}")
                .assertThat().hasStatusOk();

        response.bodyJson().extractingPath("$.data.cuotas_evaluadas").isEqualTo(0);
        response.bodyJson().extractingPath("$.data.cuotas_actualizadas").isEqualTo(0);
        response.bodyJson().extractingPath("$.mensaje").isEqualTo("Sin cuotas para actualizar");
    }

    @Test
    void traduceErrorDeNegocioDelBackend() {
        when(politicaArancelariaService.actualizar("50478688", 1, false))
                .thenThrow(feignException(422));

        mockMvc.post().uri(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"documentoId\":1,\"dryRun\":false}")
                .assertThat().hasStatus(422);
    }

    @Test
    void responde502CuandoElBackendNoEstaDisponible() {
        when(politicaArancelariaService.actualizar("50478688", 1, false))
                .thenThrow(feignException(503));

        var response = mockMvc.post().uri(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"documentoId\":1,\"dryRun\":false}")
                .assertThat().hasStatus(502);

        response.bodyJson().extractingPath("$.success").isEqualTo(false);
    }

    private FeignException feignException(int status) {
        Request request = Request.create(Request.HttpMethod.POST, "http://core/politica",
                Map.of(), (byte[]) null, null);
        Response response = Response.builder()
                .status(status).reason("error").request(request).headers(Map.of()).build();
        return FeignException.errorStatus("PoliticaArancelariaFeignClient#actualizar", response);
    }
}
