package tesoreria.umhub.hexagonal.umhub.politicaarancelaria.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.model.ActualizacionPolitica;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.ports.in.ActualizarPoliticaDocumentoUseCase;
import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.ports.out.PoliticaArancelariaExternalService;

@Component
@RequiredArgsConstructor
public class ActualizarPoliticaDocumentoUseCaseImpl implements ActualizarPoliticaDocumentoUseCase {

    private final PoliticaArancelariaExternalService politicaArancelariaExternalService;

    @Override
    public ActualizacionPolitica actualizar(String numeroDocumento, Integer documentoId, boolean dryRun) {
        return politicaArancelariaExternalService.actualizar(numeroDocumento, documentoId, dryRun);
    }
}
