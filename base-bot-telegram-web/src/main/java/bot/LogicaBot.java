package bot;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class LogicaBot {

    private final ClienteApi api = new ClienteApi();
    private final ObjectMapper mapper = new ObjectMapper();

    public String responder(String mensaje) {
        if (mensaje == null || mensaje.isBlank()) {
            return ayuda();
        }

        String texto = mensaje.trim();
        String lower = texto.toLowerCase();

        try {
            // 1. Comando: listar
            if (lower.equals("listar") || lower.equals("/listar")) {
                String json = api.get("/libros");
                JsonNode lista = mapper.readTree(json);

                if (!lista.isArray() || lista.isEmpty()) {
                    return "No hay libros registrados en la biblioteca.";
                }

                StringBuilder sb = new StringBuilder("📚 LISTA DE LIBROS:\n\n");
                for (JsonNode libro : lista) {
                    sb.append(formatearLibro(libro)).append("\n\n");
                }
                return sb.toString().trim();
            }

            // 2. Comando: buscar <id>
            if (lower.startsWith("buscar") || lower.startsWith("/buscar")) {
                String[] partes = texto.split("\\s+");
                if (partes.length < 2) {
                    return "Uso correcto: buscar <id>\nEjemplo: buscar 1";
                }

                String id = partes[1];
                String json = api.get("/libros/" + id);

                if (json == null) {
                    return "❌ No se encontró ningún libro con el ID " + id + ".";
                }

                JsonNode libro = mapper.readTree(json);
                return "🔎 LIBRO ENCONTRADO:\n\n" + formatearLibro(libro);
            }

            // 3. Comando: autores
            if (lower.equals("autores") || lower.equals("/autores")) {
                String json = api.get("/autores");
                JsonNode autores = mapper.readTree(json);

                if (!autores.isArray() || autores.isEmpty()) {
                    return "No hay autores registrados.";
                }

                StringBuilder sb = new StringBuilder("✍️ AUTORES Y SUS LIBROS:\n\n");
                for (JsonNode autor : autores) {
                    sb.append("• [ID ").append(autor.get("id").asText()).append("] ")
                            .append(autor.get("nombre").asText());

                    if (autor.hasNonNull("nacionalidad") && !autor.get("nacionalidad").asText().isBlank()) {
                        sb.append(" (").append(autor.get("nacionalidad").asText()).append(")");
                    }
                    sb.append("\n");

                    JsonNode libros = autor.get("libros");
                    if (libros == null || !libros.isArray() || libros.isEmpty()) {
                        sb.append("   └ Sin libros registrados\n\n");
                    } else {
                        for (JsonNode l : libros) {
                            sb.append("   └ [ID ").append(l.get("id").asText()).append("] ")
                                    .append(l.get("titulo").asText())
                                    .append(" (").append(l.get("seccion").asText()).append(")\n");
                        }
                        sb.append("\n");
                    }
                }
                return sb.toString().trim();
            }

            // 4. Comando: agregar titulo | seccion | anio | autorId
            if (lower.startsWith("agregar") || lower.startsWith("/agregar")) {
                String contenido = texto.replaceFirst("(?i)^/?agregar\\s*", "");
                String[] datos = contenido.split("\\|");

                if (datos.length < 4) {
                    return """
                           Formato para agregar un libro:
                           agregar titulo | seccion | anio | autorId
                           
                           Ejemplo:
                           agregar El Principito | INFANTIL | 1943 | 1""";
                }

                String titulo = datos[0].trim();
                String seccion = datos[1].trim();
                int anio = Integer.parseInt(datos[2].trim());
                long autorId = Long.parseLong(datos[3].trim());

                String jsonBody = String.format(
                        "{\"titulo\":\"%s\",\"seccion\":\"%s\",\"anioPublicacion\":%d,\"autorId\":%d}",
                        escaparJson(titulo), escaparJson(seccion), anio, autorId
                );

                int status = api.post("/libros", jsonBody);

                if (status == 201) {
                    return "✅ Libro \"" + titulo + "\" agregado correctamente.";
                } else if (status == 401) {
                    return "🔒 Error de autenticación (401). Revisa credenciales.txt.";
                } else if (status == 404) {
                    return "❌ No existe un autor con ID " + autorId + ".";
                } else {
                    return "⚠️ No se pudo crear el libro. La API respondió con código " + status + ".";
                }
            }

            return ayuda();

        } catch (NumberFormatException e) {
            return "⚠️ El año y el ID del autor deben ser números válidos.";
        } catch (Exception e) {
            return "🚨 Error de conexión: el servicio de biblioteca no responde en este momento.";
        }
    }

    private String formatearLibro(JsonNode libro) {
        String multaTexto = libro.hasNonNull("multaPorDia")
                ? "$" + libro.get("multaPorDia").asDouble() + " / día"
                : "No disponible (servicio de multas fuera de línea)";

        String anio = libro.hasNonNull("anioPublicacion")
                ? libro.get("anioPublicacion").asText()
                : "S/F";

        return "ID: " + libro.get("id").asText() + "\n" +
                "Título: " + libro.get("titulo").asText() + "\n" +
                "Sección: " + libro.get("seccion").asText() + " | Año: " + anio + "\n" +
                "Autor: " + libro.get("autorNombre").asText() + "\n" +
                "Multa por atraso: " + multaTexto;
    }

    private String escaparJson(String texto) {
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String ayuda() {
        return """
               📖 Comandos disponibles de la Biblioteca:
               
               • listar
               • buscar <id>
               • autores
               • agregar titulo | seccion | anio | autorId""";
    }
}