package bot;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

public class ClienteApi {

    // En local usa 8080 (coincide con application.properties).
    // Cuando despliegues en Railway, cambia esta URL por la de tu servicio principal.
    public static final String URL_BASE = "http://localhost:8080";

    private final HttpClient cliente = HttpClient.newHttpClient();

    private Path resolverArchivo(String nombre) throws IOException {
        Path directo = Path.of(nombre);
        if (Files.exists(directo)) {
            return directo;
        }
        Path enBotTelegram = Path.of("bot-telegram", nombre);
        if (Files.exists(enBotTelegram)) {
            return enBotTelegram;
        }
        throw new IOException("No se encontro el archivo " + nombre + " en la carpeta actual ni en bot-telegram/");
    }

    private String construirBasicAuth() throws IOException {
        String credenciales = Files.readString(resolverArchivo("credenciales.txt"), StandardCharsets.UTF_8).trim();
        String codificado = Base64.getEncoder().encodeToString(credenciales.getBytes(StandardCharsets.UTF_8));
        return "Basic " + codificado;
    }

    public String get(String ruta) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(URL_BASE + ruta))
                .GET();

        // Si tu endpoint GET tambien requiere Basic Auth, descomenta la siguiente linea:
        // builder.header("Authorization", construirBasicAuth());

        HttpResponse<String> respuesta = cliente.send(builder.build(), HttpResponse.BodyHandlers.ofString());

        if (respuesta.statusCode() == 404) {
            return null;
        }
        if (respuesta.statusCode() < 200 || respuesta.statusCode() >= 300) {
            throw new IOException("La API respondio con estado " + respuesta.statusCode() + ": " + respuesta.body());
        }
        return respuesta.body();
    }

    public int post(String ruta, String json) throws IOException, InterruptedException {
        HttpRequest peticion = HttpRequest.newBuilder()
                .uri(URI.create(URL_BASE + ruta))
                .header("Content-Type", "application/json")
                .header("Authorization", construirBasicAuth())
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
        return respuesta.statusCode();
    }
}