package ma.ensaf.inscript.outils;

import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Situation 5 : trois étudiants de GI valident leur panier AU MÊME MOMENT.
 * À lancer comme un programme Java ordinaire (clic droit > Run As > Java Application),
 * pendant que Tomcat tourne. Argument facultatif : le code du module (M299 par défaut).
 */
public class Rafale {

    private static final String BASE = "http://localhost:8080/inscript";

    public static void main(String[] args) throws Exception {
        String code = args.length > 0 ? args[0] : "M299";
        String[][] comptes = {
                {"D130000101", "salma2026"}, {"D130000103", "youssef2026"}, {"D130000104", "hajar2026"}};

        // 1. Chaque étudiant a son propre client, donc ses propres cookies (sa session)
        List<HttpClient> clients = new ArrayList<>();
        List<String> basics = new ArrayList<>();
        for (String[] compte : comptes) {
            HttpClient client = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
            // v4 : plus de page /connexion, le serveur authentifie (HTTP Basic) à chaque requête
            String basic = Base64.getEncoder().encodeToString((compte[0] + ":" + compte[1]).getBytes());
            basics.add(basic);
            envoyer(client, "/etudiant/panier", "action=ajouter&code=" + code, basic);
            clients.add(client);
        }

        // 2. Les trois validations partent ensemble, sans attendre les réponses
        List<CompletableFuture<HttpResponse<String>>> envois = new ArrayList<>();
        for (int i = 0; i < clients.size(); i++) {
            envois.add(clients.get(i).sendAsync(requete("/etudiant/panier", "action=valider", basics.get(i)),
                    HttpResponse.BodyHandlers.ofString()));
        }
        for (CompletableFuture<HttpResponse<String>> envoi : envois) {
            envoi.join();
        }
        System.out.println("Les trois validations sont terminées. Regardez " + BASE + "/modules/" + code
                + " et " + BASE + "/admin/inscrits?code=" + code);
    }

    private static void envoyer(HttpClient client, String chemin, String corps, String basic) throws Exception {
        client.send(requete(chemin, corps, basic), HttpResponse.BodyHandlers.discarding());
    }

    private static HttpRequest requete(String chemin, String corps, String basic) {
        return HttpRequest.newBuilder(URI.create(BASE + chemin))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("Authorization", "Basic " + basic)
                .POST(HttpRequest.BodyPublishers.ofString(corps))
                .build();
    }
}
