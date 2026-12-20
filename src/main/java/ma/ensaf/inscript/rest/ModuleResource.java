package ma.ensaf.inscript.rest;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.model.Module;
import ma.ensaf.inscript.service.InscriptionService;

/**
 * /api/modules. Les ressources n'ont aucun try/catch pour les refus métier : ce sont les ExceptionMapper qui traduisent.
 * R5 : POST et DELETE sont réservés à l'admin par web.xml.
 */
@Path("/modules")
@Produces(MediaType.APPLICATION_JSON)
@RequestScoped
public class ModuleResource {

    @Inject
    private ModuleDao moduleDao;

    @Inject
    private InscriptionService service;

    @GET
    public List<ModuleDto> lister(@QueryParam("filiere") String filiere) {
        List<Module> modules;
        if (filiere == null) {
            modules = moduleDao.findAll();
        } else if ("GI".equals(filiere) || "GM".equals(filiere)) {
            modules = moduleDao.findByFiliere(filiere);
        } else {
            throw Reponses.erreur(404, "Filière inconnue : " + filiere);
        }
        return modules.stream().map(ModuleDto::de).toList();
    }

    @GET
    @Path("{code}")
    public ModuleDto lire(@PathParam("code") String code) {
        Module module = moduleDao.findByCode(code);
        if (module == null) {
            throw Reponses.erreur(404, "Module inconnu : " + code);
        }
        return ModuleDto.de(module);                                   // 200, converti en JSON
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response creer(NouveauModule entree, @Context UriInfo uriInfo) {
        if (entree == null) {
            throw Reponses.erreur(400, "Corps JSON manquant");
        }
        // les cinq contrôles du formulaire (TP 1), version API : 400 avec leurs messages
        List<String> erreurs = new ArrayList<>();
        if (entree.code() == null || !entree.code().matches("[A-Z][0-9]{3}")) {
            erreurs.add("Code : une lettre majuscule et trois chiffres (ex. M231)");
        }
        if (entree.intitule() == null || entree.intitule().isBlank()) {
            erreurs.add("L'intitulé est obligatoire");
        }
        if (!"GI".equals(entree.filiere()) && !"GM".equals(entree.filiere())) {
            erreurs.add("Filière inconnue");
        }
        if (entree.semestre() == null || entree.semestre() < 1 || entree.semestre() > 10) {
            erreurs.add("Semestre : un nombre de 1 à 10");
        }
        if (entree.places() == null || entree.places() < 0) {
            erreurs.add("Places : un nombre positif ou nul");
        }
        if (!erreurs.isEmpty()) {
            throw Reponses.erreur(400, String.join(" ; ", erreurs));
        }
        if (moduleDao.findByCode(entree.code()) != null) {
            throw Reponses.erreur(409, "Ce code existe déjà");
        }
        Module module = new Module(entree.code(), entree.intitule().strip(), entree.filiere(),
                entree.semestre(), entree.places());
        moduleDao.save(module);
        URI location = uriInfo.getAbsolutePathBuilder().path(module.getCode()).build();
        return Response.created(location).entity(ModuleDto.de(module)).build();   // 201 + Location
    }

    @DELETE
    @Path("{code}")
    public Response supprimer(@PathParam("code") String code) {
        if (moduleDao.findByCode(code) == null) {
            throw Reponses.erreur(404, "Module inconnu : " + code);
        }
        if (!service.inscritsA(code).isEmpty()) {
            throw Reponses.erreur(409, code + " a des inscrits : suppression refusée");
        }
        moduleDao.delete(code);
        return Response.noContent().build();                           // 204
    }
}
