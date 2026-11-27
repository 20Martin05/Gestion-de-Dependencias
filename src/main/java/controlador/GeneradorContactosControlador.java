package controlador;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import modelo.Persona;
import modelo.PersonaDAO;
import vista.ventana;

import javax.swing.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.IntConsumer;

public class GeneradorContactosControlador extends SwingWorker<List<Persona>, Void> {
    private static final String API_URL = "https://randomuser.me/api/?results=25&nat=es,ec,us";
    private static final String[] CATEGORIAS_ROTACION = {
            "clientes", "trabajo", "amigos", "universidad", "familia", "emergencias", "otros"
    };

    private final ventana delegado;
    private final List<Persona> contactos;
    private final List<Persona> contactosIniciales;
    private final IntConsumer alCompletar;
    private final Runnable alFinalizar;

    public GeneradorContactosControlador(ventana delegado, List<Persona> contactos, IntConsumer alCompletar) {
        this(delegado, contactos, alCompletar, null);
    }

    public GeneradorContactosControlador(ventana delegado, List<Persona> contactos,
                                         IntConsumer alCompletar, Runnable alFinalizar) {
        this.delegado = delegado;
        this.contactos = contactos;
        this.contactosIniciales = new ArrayList<>(contactos);
        this.alCompletar = alCompletar;
        this.alFinalizar = alFinalizar;
    }

    @Override
    protected List<Persona> doInBackground() throws Exception {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Error HTTP al consultar la API: " + response.statusCode());
        }

        List<Persona> candidatos = parsearRespuesta(response.body());
        List<Persona> resultado = new ArrayList<>(contactosIniciales);
        int siguienteId = resultado.stream().mapToInt(Persona::getId).max().orElse(0) + 1;

        for (Persona c : candidatos) {
            if (esDuplicado(c, resultado)) continue;
            resultado.add(new Persona(
                    siguienteId++,
                    c.getNombre(),
                    c.getTelefono(),
                    c.getEmail(),
                    c.getCategoria(),
                    c.isFavorito()
            ));
        }

        PersonaDAO dao = new PersonaDAO(new Persona());
        dao.actualizarContactos(resultado);
        return resultado;
    }

    private List<Persona> parsearRespuesta(String jsonBody) {
        List<Persona> lista = new ArrayList<>();
        JsonObject raiz = JsonParser.parseString(jsonBody).getAsJsonObject();
        JsonArray results = raiz.getAsJsonArray("results");
        if (results == null) return lista;

        for (int i = 0; i < results.size(); i++) {
            JsonElement elem = results.get(i);
            if (!elem.isJsonObject()) continue;
            JsonObject obj = elem.getAsJsonObject();

            String nombre = extraerNombre(obj.getAsJsonObject("name"));
            String email = extraerTexto(obj, "email");
            String telefonoCrudo = extraerTexto(obj, "phone");
            if (telefonoCrudo.isBlank()) {
                telefonoCrudo = extraerTexto(obj, "cell");
            }
            String telefono = normalizarTelefono(telefonoCrudo);

            if (nombre.isBlank() || email.isBlank() || telefono.isBlank()) continue;

            String claveCat = CATEGORIAS_ROTACION[i % CATEGORIAS_ROTACION.length];
            String categoriaEtiqueta = CategoriasControlador.etiqueta(delegado.getBundle(), claveCat);
            boolean favorito = (i % 4 == 0);

            lista.add(new Persona(0, nombre, telefono, email, categoriaEtiqueta, favorito));
        }
        return lista;
    }

    private String extraerNombre(JsonObject nameObj) {
        if (nameObj == null) return "";
        String first = nameObj.has("first") && !nameObj.get("first").isJsonNull()
                ? nameObj.get("first").getAsString().trim() : "";
        String last = nameObj.has("last") && !nameObj.get("last").isJsonNull()
                ? nameObj.get("last").getAsString().trim() : "";
        String completo = (first + " " + last).trim().replaceAll("\\s+", " ");
        return completo.replaceAll("[^\\p{L} .'-]", "");
    }

    private String extraerTexto(JsonObject obj, String campo) {
        if (obj == null || !obj.has(campo) || obj.get(campo).isJsonNull()) return "";
        return obj.get(campo).getAsString().trim();
    }

    private String normalizarTelefono(String crudo) {
        String digitos = crudo == null ? "" : crudo.replaceAll("\\D+", "");
        if (digitos.length() > 15) {
            digitos = digitos.substring(0, 15);
        }
        while (digitos.length() < 7) {
            digitos += (digitos.length() + 1);
        }
        return digitos;
    }

    private boolean esDuplicado(Persona candidato, List<Persona> existentes) {
        String nom = candidato.getNombre().trim().toLowerCase();
        String tel = candidato.getTelefono().trim();
        String mail = candidato.getEmail().trim().toLowerCase();

        for (Persona p : existentes) {
            if (p == null) continue;
            if (!nom.isEmpty() && nom.equals(p.getNombre().trim().toLowerCase())) return true;
            if (!tel.isEmpty() && tel.equals(p.getTelefono().trim())) return true;
            if (!mail.isEmpty() && mail.equals(p.getEmail().trim().toLowerCase())) return true;
        }
        return false;
    }

    @Override
    protected void done() {
        try {
            List<Persona> resultado = get();
            contactos.clear();
            contactos.addAll(resultado);
            int agregados = resultado.size() - contactosIniciales.size();
            if (alCompletar != null) alCompletar.accept(agregados);
            new NotificacionControlador(delegado, "msg.notificacion.importado",
                    agregados + " contactos generados desde la API").start();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            new NotificacionControlador(delegado, "msg.notificacion.importado.interrumpido",
                    "Generación interrumpida", true).start();
        } catch (ExecutionException e) {
            new NotificacionControlador(delegado, "msg.notificacion.importado.error",
                    "Error al generar contactos desde la API", true).start();
        } finally {
            if (alFinalizar != null) alFinalizar.run();
        }
    }
}