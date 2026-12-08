package tesoreria.umhub.hexagonal.umhub.politicaarancelaria.infrastructure.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/** Respuesta camelCase del endpoint manual de core. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BackendPoliticaResponse {

    private BigDecimal personaId;
    private Integer documentoId;
    private boolean dryRun;
    private int cuotasEvaluadas;
    private int cuotasActualizadas;
    private int cuotasOmitidas;
    private int cuotasError;
    private int seriesOmitidas;
    private BigDecimal importe3Incremento;
    private List<BackendDetalle> detalles;

    private int preferenciasVerificadas;
    private int preferenciasActualizadas;
    private int preferenciasConsistentes;
    private int preferenciasOmitidas;
    private int preferenciasError;
    private List<BackendPreferencia> preferencias;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class BackendDetalle {
        private String cuotaKey;
        private Integer documentoId;
        private String estado;
        private String motivo;
        private BigDecimal importe3Antes;
        private BigDecimal importe3Despues;
        private OffsetDateTime vencimiento3Antes;
        private OffsetDateTime vencimiento3Despues;
        private Byte manualAntes;
        private Byte manualDespues;
        private String referenciaKey;
        private String regla;
        private BigDecimal valorReferencia;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class BackendPreferencia {
        private Long chequeraCuotaId;
        private String cuotaKey;
        private String estado;
        private String preferenceId;
        private String initPoint;
        private BigDecimal importeAntes;
        private BigDecimal importeDespues;
        private OffsetDateTime fechaVencimientoAntes;
        private OffsetDateTime fechaVencimientoDespues;
        private String error;
    }
}
