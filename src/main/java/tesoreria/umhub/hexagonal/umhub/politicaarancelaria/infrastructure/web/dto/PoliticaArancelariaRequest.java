package tesoreria.umhub.hexagonal.umhub.politicaarancelaria.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PoliticaArancelariaRequest {

    private Integer documentoId;
    private Boolean dryRun;
}
