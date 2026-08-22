package sistemaapa;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;

/** Guarda y carga la lista en formato CSV. */
public final class ArchivoCSV {
    private static final String ENCABEZADO =
            "clave,nombre,tipo,forma,condicion,autores,evaluado,cita";

    private ArchivoCSV() { }

    public static void guardar(Path archivo, ArrayList<Instrumento> instrumentos)
            throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            escritor.write(ENCABEZADO);
            escritor.newLine();
            for (Instrumento i : instrumentos) {
                escritor.write(filaCSV(new String[]{String.valueOf(i.getClave()), i.getNombre(),
                    i.getTipo(), i.getForma(), i.getCondicion(), i.getAutoresComoTexto(),
                    String.valueOf(i.isEvaluado()), i.getCita()}));
                escritor.newLine();
            }
        }
    }

    public static ArrayList<Instrumento> cargar(Path archivo) throws IOException {
        ArrayList<Instrumento> resultado = new ArrayList<>();
        try (BufferedReader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            int numero = 0;
            while ((linea = lector.readLine()) != null) {
                numero++;
                if (numero == 1 && linea.replace("\uFEFF", "").equalsIgnoreCase(ENCABEZADO)) continue;
                if (linea.trim().isEmpty()) continue;
                try {
                    String[] campos = separarCSV(linea);
                    if (campos.length != 8) throw new IllegalArgumentException("se esperaban 8 campos");
                    resultado.add(new Instrumento(Integer.parseInt(campos[0].trim()),
                            campos[1], campos[2], campos[3], campos[4],
                            separarAutores(campos[5]), Boolean.parseBoolean(campos[6]), campos[7]));
                } catch (RuntimeException ex) {
                    throw new IOException("Error en la linea " + numero + ": " + ex.getMessage(), ex);
                }
            }
        }
        return resultado;
    }

    private static String filaCSV(String[] campos) {
        StringBuilder fila = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) fila.append(',');
            fila.append('"').append(campos[i].replace("\"", "\"\"")).append('"');
        }
        return fila.toString();
    }

    private static String[] separarCSV(String linea) {
        ArrayList<String> campos = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean comillas = false;
        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (c == '"') {
                if (comillas && i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                    campo.append('"');
                    i++;
                } else comillas = !comillas;
            } else if (c == ',' && !comillas) {
                campos.add(campo.toString());
                campo.setLength(0);
            } else campo.append(c);
        }
        if (comillas) return new String[0];
        campos.add(campo.toString());
        return campos.toArray(new String[0]);
    }

    private static String[] separarAutores(String texto) {
        String[] partes = texto.split(";");
        ArrayList<String> autores = new ArrayList<>();
        for (String parte : partes) {
            if (!parte.trim().isEmpty()) autores.add(parte.trim());
        }
        return autores.toArray(new String[0]);
    }
}
