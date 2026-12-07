package tesoreria.umhub.hexagonal.umhub.politicaarancelaria.infrastructure.client;

/** Contrato exacto del body que espera el endpoint manual de core. */
public record BackendPoliticaRequest(Integer documentoId, Boolean dryRun) {
}
