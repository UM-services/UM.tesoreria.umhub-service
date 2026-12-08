package tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Resultado de la verificación/actualización de la preferencia de una cuota afectada por la P.A. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreferenciaActualizada {

    private String cuota;
    private String estado;
    private String preferenceId;
    private String initPoint;
    private BigDecimal importeAntes;
    private BigDecimal importeDespues;
    private OffsetDateTime vencimientoAntes;
    private OffsetDateTime vencimientoDespues;
    private String error;
}
