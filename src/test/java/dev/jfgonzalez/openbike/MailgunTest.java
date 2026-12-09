import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;

public class MailgunTest {

    public static void main(String[] args) {
        String apiKey = System.getenv("MAILGUN_API_KEY");
        String domain = System.getenv("MAILGUN_DOMAIN");
        String destinatario = System.getenv("MAILGUN_TO");

        if (apiKey == null || domain == null || destinatario == null) {
            System.err.println("Faltan variables: MAILGUN_API_KEY, MAILGUN_DOMAIN o MAILGUN_TO");
            return;
        }

        HttpResponse<JsonNode> response = Unirest
            .post("https://api.mailgun.net/v3/" + domain + "/messages")
            .basicAuth("api", apiKey)
            .queryString("from", "OpenBike <postmaster@" + domain + ">")
            .queryString("to", destinatario)
            .queryString("subject", "Prueba OpenBike")
            .queryString("text", "Si lees esto, Mailgun funciona.")
            .asJson();

        System.out.println("Código HTTP: " + response.getStatus());
        System.out.println("Respuesta: " + response.getBody());
    }
