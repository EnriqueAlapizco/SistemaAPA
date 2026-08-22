package sistemaapa;

import java.util.Arrays;


public class Instrumento {
    private int clave;
    private String nombre;
    private String tipo;
    private String forma;
    private String condicion;
    private String[] autores;
    private boolean evaluado;
    private String cita;

    public Instrumento(int clave, String nombre, String tipo, String forma,
            String condicion, String[] autores, boolean evaluado, String cita) {
        setClave(clave);
        setNombre(nombre);
        setTipo(tipo);
        setForma(forma);
        setCondicion(condicion);
        setAutores(autores);
        this.evaluado = evaluado;
        setCita(cita);
    }

    public int getClave() {
        return clave;
    }

    public void setClave(int clave) {
        if (clave <= 0) {
            throw new IllegalArgumentException("La clave debe ser mayor que cero.");
        }
        this.clave = clave;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = textoObligatorio(nombre, "nombre");
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = opcionValida(tipo, "tipo", new String[]{"Identificar", "Manejar"});
    }

    public String getForma() {
        return forma;
    }

    public void setForma(String forma) {
        this.forma = opcionValida(forma, "forma",
                new String[]{"Test", "Escala", "Cuestionario"});
    }

    public String getCondicion() {
        return condicion;
    }

    public void setCondicion(String condicion) {
        this.condicion = opcionValida(condicion, "condicion",
                new String[]{"Ansiedad", "Estres", "Ambos"});
    }

    public String[] getAutores() {
        return Arrays.copyOf(autores, autores.length);
    }

    public String getAutoresComoTexto() {
        return String.join("; ", autores);
    }

    public String getPrimerAutor() {
        return autores[0];
    }

    public void setAutores(String[] autores) {
        if (autores == null || autores.length == 0) {
            throw new IllegalArgumentException("Debe indicar al menos un autor.");
        }
        this.autores = new String[autores.length];
        for (int i = 0; i < autores.length; i++) {
            this.autores[i] = textoObligatorio(autores[i], "autor");
        }
    }

    public boolean isEvaluado() {
        return evaluado;
    }

    public void setEvaluado(boolean evaluado) {
        this.evaluado = evaluado;
    }

    public String getEvaluacionComoTexto() {
        return evaluado ? "Si" : "No";
    }

    public String getCita() {
        return cita;
    }

    public void setCita(String cita) {
        this.cita = textoObligatorio(cita, "cita");
    }

    private static String textoObligatorio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
        return valor.trim();
    }

    private static String opcionValida(String valor, String campo, String[] opciones) {
        String texto = textoObligatorio(valor, campo);
        for (String opcion : opciones) {
            if (opcion.equalsIgnoreCase(texto)) {
                return opcion;
            }
        }
        throw new IllegalArgumentException("Valor no valido para " + campo + ": " + valor);
    }
}
