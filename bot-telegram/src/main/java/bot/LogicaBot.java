package bot;

public class LogicaBot {

    private final ClienteApi api = new ClienteApi();

    public String responder(String mensaje) {
        if (mensaje == null || mensaje.isBlank()) {
            return "Escribe un comando: /estado, /libros, /autores o /crear-libro";
        }

        String texto = mensaje.trim();

        try {
            if (texto.equalsIgnoreCase("/estado") || texto.equalsIgnoreCase("/start")) {
                String respuesta = api.get("/autores");
                return respuesta != null
                        ? "Conexion con servicio-principal activa. Autores:\n" + respuesta
                        : "Conexion activa, pero no hay autores registrados.";
            }

            if (texto.equalsIgnoreCase("/libros")) {
                String respuesta = api.get("/libros");
                return respuesta != null ? respuesta : "No hay libros registrados.";
            }

            if (texto.equalsIgnoreCase("/autores")) {
                String respuesta = api.get("/autores");
                return respuesta != null ? respuesta : "No hay autores registrados.";
            }

            if (texto.toLowerCase().startsWith("/libro ")) {
                String idTexto = texto.substring("/libro ".length()).trim();
                long id = Long.parseLong(idTexto);
                String respuesta = api.get("/libros/" + id);
                return respuesta != null ? respuesta : "No se encontro el libro con ID " + id;
            }

            if (texto.toLowerCase().startsWith("/crear-libro ")) {
                // Formato: /crear-libro Titulo|Seccion|diasAtraso|autorId
                String[] partes = texto.substring("/crear-libro ".length()).split("\\|");
                if (partes.length < 4) {
                    return "Usa: /crear-libro Titulo|Seccion|diasAtraso|autorId\nEjemplo: /crear-libro Cien anos|Novela|3|1";
                }

                String titulo = partes[0].trim();
                String seccion = partes[1].trim();
                int diasAtraso = Integer.parseInt(partes[2].trim());
                long autorId = Long.parseLong(partes[3].trim());

                String json = String.format(
                        "{\"titulo\":\"%s\",\"seccion\":\"%s\",\"diasAtraso\":%d,\"autorId\":%d}",
                        escaparJson(titulo), escaparJson(seccion), diasAtraso, autorId
                );

                int codigo = api.post("/libros", json);
                return "Respuesta al crear libro: HTTP " + codigo;
            }

            return "Comandos disponibles:\n"
                    + "/estado\n"
                    + "/libros\n"
                    + "/autores\n"
                    + "/libro <id>\n"
                    + "/crear-libro Titulo|Seccion|diasAtraso|autorId";

        } catch (NumberFormatException e) {
            return "Revisa que el ID, diasAtraso o autorId sean numeros validos.";
        } catch (Exception e) {
            return "Error al conectar con el servicio principal: " + e.getMessage();
        }
    }

    private String escaparJson(String valor) {
        return valor.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}