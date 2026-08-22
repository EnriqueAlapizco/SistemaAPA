package sistemaapa;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.function.Function;
import javafx.application.Application;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/** Interfaz sencilla del sistema APA. */
public class SistemaAPAGUI extends Application {
    private static final Path ARCHIVO_CSV = Path.of("instrumentos.csv");
    private final GestorInstrumentos gestor = new GestorInstrumentos();
    private final TableView<Instrumento> tabla = new TableView<>();

    private final TextField txtClave = new TextField();
    private final TextField txtNombre = new TextField();
    private final ComboBox<String> cmbTipo = combo("Identificar", "Manejar");
    private final ComboBox<String> cmbForma = combo("Test", "Escala", "Cuestionario");
    private final ComboBox<String> cmbCondicion = combo("Ansiedad", "Estres", "Ambos");
    private final TextField txtAutores = new TextField();
    private final CheckBox chkEvaluado = new CheckBox("Evaluado");
    private final TextField txtCita = new TextField();

    private final ComboBox<String> cmbConsulta = combo("Autor", "Tipo", "Forma",
            "Condicion", "Evaluacion", "Condicion + evaluacion");
    private final TextField txtConsulta = new TextField();
    private final Label lblEstado = new Label("0 instrumentos");

    @Override
    public void start(Stage ventana) {
        VBox raiz = new VBox(10);
        raiz.setPadding(new Insets(10));

        Label titulo = new Label("Sistema APA");
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        raiz.getChildren().addAll(titulo, crearFormulario(), crearBotonesRegistro(),
                new Separator(), crearConsulta(), crearTabla(), lblEstado);
        VBox.setVgrow(tabla, Priority.ALWAYS);

        ventana.setTitle("Sistema APA");
        ventana.setScene(new Scene(raiz, 1000, 650));
        ventana.show();
        cargarAutomaticamente();
    }

    private GridPane crearFormulario() {
        GridPane formulario = new GridPane();
        formulario.setHgap(8);
        formulario.setVgap(8);
        formulario.addRow(0, new Label("Clave:"), txtClave,
                new Label("Nombre:"), txtNombre);
        formulario.addRow(1, new Label("Tipo:"), cmbTipo,
                new Label("Forma:"), cmbForma);
        formulario.addRow(2, new Label("Condicion:"), cmbCondicion,
                new Label("Autores:"), txtAutores);
        formulario.addRow(3, new Label("Cita:"), txtCita,
                new Label("Evaluacion:"), chkEvaluado);

        txtClave.setPromptText("Numero");
        txtNombre.setPromptText("Nombre del instrumento");
        txtAutores.setPromptText("Autor 1; Autor 2");
        txtCita.setPromptText("Cita o referencia");
        txtNombre.setPrefWidth(250);
        txtAutores.setPrefWidth(250);
        txtCita.setPrefWidth(250);
        return formulario;
    }

    private HBox crearBotonesRegistro() {
        Button agregar = new Button("Agregar");
        agregar.setOnAction(e -> agregar());
        Button limpiar = new Button("Limpiar");
        limpiar.setOnAction(e -> limpiarCampos());
        Button eliminar = new Button("Eliminar seleccionado");
        eliminar.setOnAction(e -> eliminar());
        return new HBox(8, agregar, limpiar, eliminar);
    }

    private HBox crearConsulta() {
        txtConsulta.setPromptText("Valor a buscar");
        txtConsulta.setPrefWidth(250);
        Button buscar = new Button("Buscar");
        buscar.setOnAction(e -> consultar());
        Button todos = new Button("Mostrar todos");
        todos.setOnAction(e -> mostrar(gestor.obtenerTodos()));
        Button porClave = new Button("Ordenar por clave");
        porClave.setOnAction(e -> mostrar(gestor.ordenarPorClave()));
        Button porAutor = new Button("Ordenar por autor");
        porAutor.setOnAction(e -> mostrar(gestor.ordenarPorPrimerAutor()));
        return new HBox(8, new Label("Buscar por:"), cmbConsulta, txtConsulta,
                buscar, todos, porClave, porAutor);
    }

    private TableView<Instrumento> crearTabla() {
        TableColumn<Instrumento, Number> clave = new TableColumn<>("Clave");
        clave.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getClave()));
        TableColumn<Instrumento, Boolean> evaluado = new TableColumn<>("Evaluado");
        evaluado.setCellValueFactory(d -> new SimpleBooleanProperty(d.getValue().isEvaluado()));

        tabla.getColumns().add(clave);
        tabla.getColumns().add(columna("Nombre", Instrumento::getNombre));
        tabla.getColumns().add(columna("Tipo", Instrumento::getTipo));
        tabla.getColumns().add(columna("Forma", Instrumento::getForma));
        tabla.getColumns().add(columna("Condicion", Instrumento::getCondicion));
        tabla.getColumns().add(columna("Autores", Instrumento::getAutoresComoTexto));
        tabla.getColumns().add(evaluado);
        tabla.getColumns().add(columna("Cita", Instrumento::getCita));
        tabla.setPlaceholder(new Label("No hay instrumentos"));
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        return tabla;
    }

    private void agregar() {
        try {
            Instrumento instrumento = new Instrumento(
                    Integer.parseInt(txtClave.getText().trim()), txtNombre.getText(),
                    cmbTipo.getValue(), cmbForma.getValue(), cmbCondicion.getValue(),
                    separarAutores(txtAutores.getText()), chkEvaluado.isSelected(),
                    txtCita.getText());
            gestor.registrar(instrumento);
            try {
                guardarAutomaticamente();
            } catch (IOException ex) {
                gestor.eliminarPorClave(instrumento.getClave());
                throw ex;
            }
            mostrar(gestor.obtenerTodos());
            limpiarCampos();
        } catch (NumberFormatException ex) {
            mostrarError("La clave debe ser un numero entero.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        } catch (IOException ex) {
            mostrarError("No se pudo actualizar instrumentos.csv: " + ex.getMessage());
        }
    }

    private void eliminar() {
        Instrumento seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un instrumento en la tabla.");
            return;
        }
        gestor.eliminarPorClave(seleccionado.getClave());
        try {
            guardarAutomaticamente();
            mostrar(gestor.obtenerTodos());
        } catch (IOException ex) {
            gestor.registrar(seleccionado);
            mostrarError("No se pudo actualizar instrumentos.csv: " + ex.getMessage());
        }
    }

    private void consultar() {
        String criterio = cmbConsulta.getValue();
        String valor = txtConsulta.getText().trim();
        if (valor.isEmpty()) {
            mostrarError("Escribe un valor para buscar.");
            return;
        }

        ArrayList<Instrumento> resultado;
        switch (criterio) {
            case "Autor": resultado = gestor.consultarPorAutor(valor); break;
            case "Tipo": resultado = gestor.consultarPorTipo(valor); break;
            case "Forma": resultado = gestor.consultarPorForma(valor); break;
            case "Condicion": resultado = gestor.consultarPorCondicion(valor); break;
            case "Evaluacion": resultado = gestor.consultarPorEvaluacion(esSi(valor)); break;
            default:
                String[] partes = valor.split(";");
                if (partes.length != 2) {
                    mostrarError("Para la consulta combinada escribe: Condicion;Si o Condicion;No");
                    return;
                }
                resultado = gestor.consultarPorCondicionYEvaluacion(partes[0].trim(),
                        esSi(partes[1]));
        }
        mostrar(resultado);
    }

    private void guardarAutomaticamente() throws IOException {
        ArchivoCSV.guardar(ARCHIVO_CSV, gestor.obtenerTodos());
    }

    private void cargarAutomaticamente() {
        if (!Files.exists(ARCHIVO_CSV)) {
            mostrar(gestor.obtenerTodos());
            return;
        }
        try {
            ArrayList<Instrumento> cargados = ArchivoCSV.cargar(ARCHIVO_CSV);
            GestorInstrumentos comprobacion = new GestorInstrumentos();
            for (Instrumento instrumento : cargados) comprobacion.registrar(instrumento);
            gestor.reemplazarTodos(cargados);
            mostrar(gestor.obtenerTodos());
        } catch (IOException | IllegalArgumentException ex) {
            mostrarError("No se pudo cargar instrumentos.csv: " + ex.getMessage());
        }
    }

    private void mostrar(ArrayList<Instrumento> instrumentos) {
        tabla.setItems(FXCollections.observableArrayList(instrumentos));
        lblEstado.setText(instrumentos.size() + " instrumento(s) mostrado(s)");
    }

    private void limpiarCampos() {
        txtClave.clear();
        txtNombre.clear();
        txtAutores.clear();
        txtCita.clear();
        chkEvaluado.setSelected(false);
        cmbTipo.getSelectionModel().selectFirst();
        cmbForma.getSelectionModel().selectFirst();
        cmbCondicion.getSelectionModel().selectFirst();
    }

    private static String[] separarAutores(String texto) {
        String[] partes = texto.split(";");
        ArrayList<String> autores = new ArrayList<>();
        for (String parte : partes) {
            if (!parte.trim().isEmpty()) autores.add(parte.trim());
        }
        return autores.toArray(new String[0]);
    }

    private static boolean esSi(String texto) {
        return texto.equalsIgnoreCase("si") || texto.equalsIgnoreCase("sí")
                || texto.equalsIgnoreCase("true");
    }

    private static ComboBox<String> combo(String... valores) {
        ComboBox<String> combo = new ComboBox<>();
        combo.getItems().addAll(valores);
        combo.getSelectionModel().selectFirst();
        return combo;
    }

    private static TableColumn<Instrumento, String> columna(String titulo,
            Function<Instrumento, String> valor) {
        TableColumn<Instrumento, String> columna = new TableColumn<>(titulo);
        columna.setCellValueFactory(d -> new SimpleStringProperty(valor.apply(d.getValue())));
        return columna;
    }

    private static void mostrarError(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje, ButtonType.OK).showAndWait();
    }
}
