package sistemaapa;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;

/** Gestiona los instrumentos usando ArrayList y algoritmos sencillos. */
public class GestorInstrumentos {
    private final ArrayList<Instrumento> instrumentos = new ArrayList<>();

    public void registrar(Instrumento instrumento) {
        boolean claveRepetida = instrumentos.stream()
                .anyMatch(i -> i.getClave() == instrumento.getClave());
        if (claveRepetida) {
            throw new IllegalArgumentException("Ya existe la clave " + instrumento.getClave() + ".");
        }
        instrumentos.add(instrumento);
    }

    /** Consulta por clave mediante filter y findFirst. */
    public Instrumento buscarPorClave(int clave) {
        return instrumentos.stream()
                .filter(i -> i.getClave() == clave)
                .findFirst()
                .orElse(null);
    }

    public boolean eliminarPorClave(int clave) {
        return instrumentos.removeIf(i -> i.getClave() == clave);
    }

    public ArrayList<Instrumento> consultarPorAutor(String autor) {
        String buscado = normalizar(autor);
        return instrumentos.stream()
                .filter(i -> Arrays.stream(i.getAutores())
                        .anyMatch(a -> normalizar(a).contains(buscado)))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<Instrumento> consultarPorTipo(String tipo) {
        return instrumentos.stream()
                .filter(i -> i.getTipo().equalsIgnoreCase(tipo.trim()))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<Instrumento> consultarPorForma(String forma) {
        return instrumentos.stream()
                .filter(i -> i.getForma().equalsIgnoreCase(forma.trim()))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<Instrumento> consultarPorCondicion(String condicion) {
        return instrumentos.stream()
                .filter(i -> i.getCondicion().equalsIgnoreCase(condicion.trim()))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<Instrumento> consultarPorEvaluacion(boolean evaluado) {
        return instrumentos.stream()
                .filter(i -> i.isEvaluado() == evaluado)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<Instrumento> consultarPorCondicionYEvaluacion(
            String condicion, boolean evaluado) {
        return instrumentos.stream()
                .filter(i -> i.getCondicion().equalsIgnoreCase(condicion.trim())
                        && i.isEvaluado() == evaluado)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<Instrumento> obtenerTodos() {
        return instrumentos.stream()
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /** Ordenamiento por seleccion, implementado manualmente. */
    public ArrayList<Instrumento> ordenarPorClave() {
        ArrayList<Instrumento> copia = obtenerTodos();
        for (int i = 0; i < copia.size() - 1; i++) {
            int menor = i;
            for (int j = i + 1; j < copia.size(); j++) {
                if (copia.get(j).getClave() < copia.get(menor).getClave()) menor = j;
            }
            intercambiar(copia, i, menor);
        }
        return copia;
    }

    /** Ordenamiento por insercion, implementado manualmente. */
    public ArrayList<Instrumento> ordenarPorPrimerAutor() {
        ArrayList<Instrumento> copia = obtenerTodos();
        for (int i = 1; i < copia.size(); i++) {
            Instrumento auxiliar = copia.get(i);
            int j = i - 1;
            while (j >= 0 && copia.get(j).getPrimerAutor()
                    .compareToIgnoreCase(auxiliar.getPrimerAutor()) > 0) {
                copia.set(j + 1, copia.get(j));
                j--;
            }
            copia.set(j + 1, auxiliar);
        }
        return copia;
    }

    public void reemplazarTodos(ArrayList<Instrumento> nuevos) {
        instrumentos.clear();
        nuevos.forEach(this::registrar);
    }

    private static void intercambiar(ArrayList<Instrumento> lista, int a, int b) {
        Instrumento auxiliar = lista.get(a);
        lista.set(a, lista.get(b));
        lista.set(b, auxiliar);
    }

    private static String normalizar(String texto) {
        return texto == null ? "" : texto.trim().toLowerCase();
    }
}
