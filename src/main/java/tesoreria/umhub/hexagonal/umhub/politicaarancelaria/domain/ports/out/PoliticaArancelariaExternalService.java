package tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.ports.out;

import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.model.ActualizacionPolitica;

/** Puerto de salida hacia tesoreria-core (endpoint manual de P.A. por documento). */
public interface PoliticaArancelariaExternalService {

    ActualizacionPolitica actualizar(String numeroDocumento, Integer documentoId, boolean dryRun);
}
