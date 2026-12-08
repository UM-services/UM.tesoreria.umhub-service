package tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/** Resultado agregado de una actualización de P.A. por documento. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActualizacionPolitica {

    private String numeroDocumento;
    private Integer documentoId;
    private boolean dryRun;
    private int cuotasEvaluadas;
    private int cuotasActualizadas;
    private int cuotasOmitidas;
    private int cuotasError;
    private int seriesOmitidas;
    private BigDecimal importe3Incremento;
    private List<DetalleActualizacion> detalles;

    private int preferenciasVerificadas;
    private int preferenciasActualizadas;
    private int preferenciasConsistentes;
    private int preferenciasOmitidas;
    private int preferenciasError;
    private List<PreferenciaActualizada> preferencias;
}
