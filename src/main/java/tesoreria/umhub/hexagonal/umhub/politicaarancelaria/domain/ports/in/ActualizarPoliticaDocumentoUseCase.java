package tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.ports.in;

import tesoreria.umhub.hexagonal.umhub.politicaarancelaria.domain.model.ActualizacionPolitica;

/** Caso de uso: aplicar la P.A. a todas las cuotas elegibles de un documento. */
public interface ActualizarPoliticaDocumentoUseCase {

    ActualizacionPolitica actualizar(String numeroDocumento, Integer documentoId, boolean dryRun);
}
