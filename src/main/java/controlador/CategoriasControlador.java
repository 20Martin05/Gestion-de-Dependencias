package controlador;

import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

// Convierte la categoría guardada (en cualquier idioma) a su clave interna y a su texto traducido.
public final class CategoriasControlador {
    private static final List<ResourceBundle> BUNDLES = List.of(
            ResourceBundle.getBundle("messages", Locale.of("es")),
            ResourceBundle.getBundle("messages", Locale.of("en")),
            ResourceBundle.getBundle("messages", Locale.of("pt")));

    private CategoriasControlador() {
    }

    // "Família", "Familia" o "familia" -> "familia". Si no coincide con nada, devuelve el valor original.
    public static String clave(String valor) {
        if (valor == null || valor.isBlank()) return "";
        for (ResourceBundle b : BUNDLES) {
            for (String c : Iconos.CLAVES_CATEGORIA) {
                if (valor.equals(textoCategoria(b, c))) return c;
            }
        }
        return valor;
    }

    // Texto a mostrar en el idioma del bundle activo.
    public static String etiqueta(ResourceBundle activo, String valor) {
        String clave = clave(valor);
        String k = claveCategoria(clave);
        if (activo != null && k != null) return activo.getString(k);
        return valor == null ? "" : valor;
    }

    private static String textoCategoria(ResourceBundle bundle, String clave) {
        return switch (clave) {
            case "familia" -> bundle.getString("cat.familia");
            case "amigos" -> bundle.getString("cat.amigos");
            case "trabajo" -> bundle.getString("cat.trabajo");
            case "universidad" -> bundle.getString("cat.universidad");
            case "clientes" -> bundle.getString("cat.clientes");
            case "emergencias" -> bundle.getString("cat.emergencias");
            case "otros" -> bundle.getString("cat.otros");
            default -> clave;
        };
    }

    private static String claveCategoria(String clave) {
        return switch (clave) {
            case "familia" -> "cat.familia";
            case "amigos" -> "cat.amigos";
            case "trabajo" -> "cat.trabajo";
            case "universidad" -> "cat.universidad";
            case "clientes" -> "cat.clientes";
            case "emergencias" -> "cat.emergencias";
            case "otros" -> "cat.otros";
            default -> null;
        };
    }
}
