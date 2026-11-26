package controlador;

import modelo.Persona;
import modelo.PersonaDAO;
import vista.ventana;

import javax.swing.SwingWorker;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.IntConsumer;

public class ImportacionControlador extends SwingWorker<List<Persona>, Void> {
    private final ventana delegado;
    private final List<Persona> contactos;
    private final List<Persona> contactosIniciales;
    private final File archivo;
    private final IntConsumer alCompletar;

    public ImportacionControlador(ventana delegado, List<Persona> contactos, File archivo, IntConsumer alCompletar) {
        this.delegado = delegado;
        this.contactos = contactos;
        this.contactosIniciales = new ArrayList<>(contactos);
        this.archivo = archivo;
        this.alCompletar = alCompletar;
    }

    @Override
    protected List<Persona> doInBackground() throws Exception {
        PersonaDAO dao = new PersonaDAO(new Persona());
        List<Persona> importados = dao.importarJSON(archivo);
        List<Persona> resultado = new ArrayList<>(contactosIniciales);
        int siguienteId = resultado.stream().mapToInt(Persona::getId).max().orElse(0) + 1;

        for (Persona importado : importados) {
            if (importado == null) continue;
            resultado.add(new Persona(siguienteId++, importado.getNombre(), importado.getTelefono(),
                    importado.getEmail(), importado.getCategoria(), importado.isFavorito()));
        }

        dao.actualizarContactos(resultado);
        return resultado;
    }

    @Override
    protected void done() {
        try {
            List<Persona> resultado = get();
            contactos.clear();
            contactos.addAll(resultado);
            int cantidadImportada = resultado.size() - contactosIniciales.size();
            if (alCompletar != null) alCompletar.accept(cantidadImportada);
            new NotificacionControlador(delegado, "msg.notificacion.importado", "Importación completada con éxito").start();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            new NotificacionControlador(delegado, "msg.notificacion.importado.interrumpido", "Importación interrumpida", true).start();
        } catch (ExecutionException e) {
            new NotificacionControlador(delegado, "msg.notificacion.importado.error", "Error al importar JSON", true).start();
        }
    }
}
