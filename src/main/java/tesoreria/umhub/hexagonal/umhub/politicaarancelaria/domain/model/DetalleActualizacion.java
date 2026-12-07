package tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Detalle de una cuota o de una serie omitida por la P.A. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DetalleActualizacion {

    private String cuota;
    private Integer documentoId;
    private String estado;
    private String motivo;
    private BigDecimal importe3Antes;
    private BigDecimal importe3Despues;
    private OffsetDateTime vencimiento3Antes;
    private OffsetDateTime vencimiento3Despues;
    private boolean manualAntes;
    private boolean manualDespues;
    private String referencia;
    private String regla;
    private BigDecimal valorReferencia;
}
