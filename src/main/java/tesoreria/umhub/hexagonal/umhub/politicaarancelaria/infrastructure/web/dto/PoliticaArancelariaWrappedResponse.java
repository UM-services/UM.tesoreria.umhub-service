package tesoreria.umhub.hexagonal.umhub.politicaarancelaria.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PoliticaArancelariaWrappedResponse {

    private boolean success;
    private ActualizacionData data;
    private String mensaje;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ActualizacionData {
        @JsonProperty("numero_documento")
        private String numeroDocumento;

        @JsonProperty("documento_id")
        private Integer documentoId;

        @JsonProperty("dry_run")
        private boolean dryRun;

        @JsonProperty("cuotas_evaluadas")
        private int cuotasEvaluadas;

        @JsonProperty("cuotas_actualizadas")
        private int cuotasActualizadas;

        @JsonProperty("cuotas_omitidas")
        private int cuotasOmitidas;

        @JsonProperty("cuotas_error")
        private int cuotasError;

        @JsonProperty("series_omitidas")
        private int seriesOmitidas;

        @JsonProperty("importe3_incremento")
        private BigDecimal importe3Incremento;

        private List<Detalle> detalles;

        @JsonProperty("preferencias_verificadas")
        private int preferenciasVerificadas;

        @JsonProperty("preferencias_actualizadas")
        private int preferenciasActualizadas;

        @JsonProperty("preferencias_consistentes")
        private int preferenciasConsistentes;

        @JsonProperty("preferencias_omitidas")
        private int preferenciasOmitidas;

        @JsonProperty("preferencias_error")
        private int preferenciasError;

        private List<Preferencia> preferencias;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Preferencia {
        private String cuota;
        private String estado;

        @JsonProperty("preference_id")
        private String preferenceId;

        @JsonProperty("init_point")
        private String initPoint;

        @JsonProperty("importe_antes")
        private BigDecimal importeAntes;

        @JsonProperty("importe_despues")
        private BigDecimal importeDespues;

        @JsonProperty("vencimiento_antes")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
        private OffsetDateTime vencimientoAntes;

        @JsonProperty("vencimiento_despues")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
        private OffsetDateTime vencimientoDespues;

        private String error;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Detalle {
        private String cuota;

        @JsonProperty("documento_id")
        private Integer documentoId;

        private String estado;
        private String motivo;

        @JsonProperty("importe3_antes")
        private BigDecimal importe3Antes;

        @JsonProperty("importe3_despues")
        private BigDecimal importe3Despues;

        @JsonProperty("vencimiento3_antes")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
        private OffsetDateTime vencimiento3Antes;

        @JsonProperty("vencimiento3_despues")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
        private OffsetDateTime vencimiento3Despues;

        @JsonProperty("manual_antes")
        private boolean manualAntes;

        @JsonProperty("manual_despues")
        private boolean manualDespues;

        private String referencia;
        private String regla;

        @JsonProperty("valor_referencia")
        private BigDecimal valorReferencia;
    }
}
