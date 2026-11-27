package modelo;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PersonaDAO {
    private static final Logger LOGGER = Logger.getLogger(PersonaDAO.class.getName());
    private static final Path DATA_DIRECTORY = resolverDirectorioDatos();
    private static final String CONTACTS_JSON_FILE = "tabla_contactos.json";
    private static final Object LOCK_ARCHIVO_MAESTRO = new Object();
    private static final Type LISTA_PERSONAS = new TypeToken<List<Persona>>() {
    }.getType();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final File archivo;
    private final Persona persona;

    public PersonaDAO(Persona persona) {
        this.persona = persona;
        this.archivo = DATA_DIRECTORY.resolve(CONTACTS_JSON_FILE).toFile();
        prepararArchivo();
    }

    private static Path resolverDirectorioDatos() {
        Path rutaProyecto = Paths.get("src", "main", "resources", "files");
        if (Files.isDirectory(rutaProyecto)) {
            return rutaProyecto;
        }
        return Paths.get("data", "files");
    }

    private void prepararArchivo() {
        synchronized (LOCK_ARCHIVO_MAESTRO) {
            try {
                Files.createDirectories(archivo.toPath().getParent());
                if (Files.notExists(archivo.toPath())) {
                    Files.writeString(archivo.toPath(), "[]\n", StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
                }
            } catch (IOException e) {
                LOGGER.log(Level.SEVERE, "No se pudo preparar el archivo JSON de contactos", e);
            }
        }
    }

    public void escribirArchivo() throws IOException {
        synchronized (LOCK_ARCHIVO_MAESTRO) {
            List<Persona> personas = leerArchivo();
            personas.add(persona);
            actualizarContactos(personas);
        }
    }

    public List<Persona> leerArchivo() throws IOException {
        synchronized (LOCK_ARCHIVO_MAESTRO) {
            return importarJSON(archivo);
        }
    }

    public void actualizarContactos(List<Persona> personas) throws IOException {
        synchronized (LOCK_ARCHIVO_MAESTRO) {
            try (BufferedWriter escritor = Files.newBufferedWriter(archivo.toPath(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                GSON.toJson(personas, escritor);
                escritor.newLine();
            }
        }
    }

    public void exportarJSON(File destino, List<Persona> lista) throws IOException {
        Path padre = destino.toPath().toAbsolutePath().getParent();
        if (padre != null) Files.createDirectories(padre);
        synchronized (LOCK_ARCHIVO_MAESTRO) {
            try (BufferedWriter escritor = Files.newBufferedWriter(destino.toPath(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                GSON.toJson(lista, escritor);
                escritor.newLine();
            }
        }
    }

    public List<Persona> importarJSON(File origen) throws IOException {
        if (Files.notExists(origen.toPath())) {
            return new ArrayList<>();
        }
        synchronized (LOCK_ARCHIVO_MAESTRO) {
            try (BufferedReader lector = Files.newBufferedReader(origen.toPath(), StandardCharsets.UTF_8)) {
                List<Persona> personas = GSON.fromJson(lector, LISTA_PERSONAS);
                return personas != null ? personas : new ArrayList<>();
            } catch (JsonParseException e) {
                throw new IOException("El archivo JSON de contactos no tiene un formato válido", e);
            }
        }
    }
}
