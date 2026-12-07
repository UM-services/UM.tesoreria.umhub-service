package tesoreria.umhub.hexagonal.umhub.politicaarancelaria.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.model.ActualizacionPolitica;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.ports.in.ActualizarPoliticaDocumentoUseCase;

@Service
@RequiredArgsConstructor
public class PoliticaArancelariaService {

    private final ActualizarPoliticaDocumentoUseCase actualizarPoliticaDocumentoUseCase;

    public ActualizacionPolitica actualizar(String numeroDocumento, Integer documentoId, boolean dryRun) {
        return actualizarPoliticaDocumentoUseCase.actualizar(numeroDocumento, documentoId, dryRun);
    }
}
