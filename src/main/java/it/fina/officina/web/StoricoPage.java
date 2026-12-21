package it.fina.officina.web;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import it.fina.officina.entity.Ingresso;
import it.fina.officina.service.OfficinaService;
import jakarta.inject.Inject;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/storico")
public class StoricoPage {

    @Inject
    Template storico;

    @Inject
    OfficinaService officinaService;

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance mostra(@QueryParam("targa") @DefaultValue("") String targa) {
        // Senza targa mostra tutti i veicoli gia' ritirati
        List<Ingresso> ingressi;
        if (targa.isBlank()) {
            ingressi = officinaService.cercaRitirati();
        } else {
            ingressi = officinaService.cercaStorico(targa);
        }
        return storico.data("targa", targa)
                .data("ingressi", ingressi);
    }
}
