import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;

/**
 * AdminClient is the JavaFX GUI application for the Admin user of the Video Library System.
 *
 * <p>The Admin can:
 * <ul>
 *   <li>Register and remove Genres</li>
 *   <li>Register and remove Movies (linked to a genre)</li>
 *   <li>Register and remove Customers</li>
 * </ul>
 * All operations are executed via RMI calls to {@link VLSService} on the server.</p>
 *
 * <p><b>Usage:</b> {@code java AdminClient <server-ip>}  (default: localhost)</p>
 *
 * @author VLS Team
 * @version 1.0
 */
public class AdminClient extends Application {

    /** Remote service stub. */
    private VLSService service;

    /** Server host / IP supplied as a launch argument. */
    private String serverHost = "localhost";

    /**
     * JavaFX entry point – connects to the RMI server and builds the tabbed UI.
     *
     * @param primaryStage the primary window provided by JavaFX
     */
    @Override
    public void start(Stage primaryStage) {
        List<String> params = getParameters().getRaw();
        if (!params.isEmpty()) serverHost = params.get(0);

        try {
            Registry registry = LocateRegistry.getRegistry(serverHost, 1099);
            service = (VLSService) registry.lookup("VLSService");
            System.out.println("[Admin] Connected to VLS Server at " + serverHost);
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Connection Error",
                    "Cannot connect to server at " + serverHost + ":\n" + e.getMessage());
            Platform.exit();
            return;
        }

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.getTabs().addAll(buildGenresTab(), buildMoviesTab(), buildCustomersTab());

        primaryStage.setTitle("VLS Admin – " + serverHost);
        primaryStage.setScene(new Scene(tabPane, 650, 500));
        primaryStage.show();
    }

    // =========================================================================
    // Genres Tab
    // =========================================================================

    /**
     * Builds the Genres management tab.
     *
     * @return a configured {@link Tab} for managing genres
     */
    private Tab buildGenresTab() {
        Tab tab = new Tab("Genres");
        GridPane grid = baseGrid();

        Text lblName       = label("Name:");
        TextField tfName   = field("Enter genre name");
        Button btnSave     = button("Save Genre");
        Text lblRegistered = label("Registered:");
        ComboBox<String> cb = combo();
        Button btnRemove   = button("Remove Genre");

        refresh(cb, () -> service.getGenres());

        btnSave.setOnAction(e -> {
            String name = tfName.getText().trim();
            if (name.isEmpty()) { warn("Please enter a genre name."); return; }
            try {
                if (service.saveGenre(name)) {
                    tfName.clear();
                    refresh(cb, () -> service.getGenres());
                    info("Genre '" + name + "' saved.");
                }
            } catch (Exception ex) { err(ex); }
        });

        btnRemove.setOnAction(e -> {
            String sel = cb.getValue();
            if (sel == null) { warn("Please select a genre to remove."); return; }
            try {
                if (service.removeGenre(sel)) {
                    refresh(cb, () -> service.getGenres());
                    info("Genre '" + sel + "' removed.");
                }
            } catch (Exception ex) { err(ex); }
        });

        grid.add(lblName,       0, 0); grid.add(tfName, 1, 0);
        grid.add(btnSave,       1, 1);
        grid.add(lblRegistered, 0, 2); grid.add(cb,     1, 2);
        grid.add(btnRemove,     1, 3);

        tab.setContent(scroll(grid));
        return tab;
    }

    // =========================================================================
    // Movies Tab
    // =========================================================================

    /**
     * Builds the Movies management tab.
     *
     * @return a configured {@link Tab} for managing movies
     */
    private Tab buildMoviesTab() {
        Tab tab = new Tab("Movies");
        GridPane grid = baseGrid();

        Text lblGenre      = label("Genre:");
        ComboBox<String> cbGenre = combo();
        Text lblName       = label("Name:");
        TextField tfName   = field("Enter movie title");
        Button btnSave     = button("Save Movie");
        Text lblRegistered = label("Registered:");
        ComboBox<String> cbMovies = combo();
        Button btnRemove   = button("Remove Movie");

        refresh(cbGenre, () -> service.getGenres());

        cbGenre.setOnAction(e -> {
            String g = cbGenre.getValue();
            if (g != null) refresh(cbMovies, () -> service.getMoviesByGenre(g));
        });

        btnSave.setOnAction(e -> {
            String title = tfName.getText().trim();
            String genre = cbGenre.getValue();
            if (title.isEmpty() || genre == null) { warn("Select a genre and enter a movie title."); return; }
            try {
                if (service.saveMovie(title, genre)) {
                    tfName.clear();
                    refresh(cbMovies, () -> service.getMoviesByGenre(genre));
                    info("Movie '" + title + "' saved.");
                }
            } catch (Exception ex) { err(ex); }
        });

        btnRemove.setOnAction(e -> {
            String sel   = cbMovies.getValue();
            String genre = cbGenre.getValue();
            if (sel == null) { warn("Select a movie to remove."); return; }
            try {
                if (service.removeMovie(sel)) {
                    if (genre != null) refresh(cbMovies, () -> service.getMoviesByGenre(genre));
                    info("Movie '" + sel + "' removed.");
                }
            } catch (Exception ex) { err(ex); }
        });

        grid.add(lblGenre,      0, 0); grid.add(cbGenre,  1, 0);
        grid.add(lblName,       0, 1); grid.add(tfName,   1, 1);
        grid.add(btnSave,       1, 2);
        grid.add(lblRegistered, 0, 3); grid.add(cbMovies, 1, 3);
        grid.add(btnRemove,     1, 4);

        tab.setContent(scroll(grid));
        return tab;
    }

    // =========================================================================
    // Customers Tab
    // =========================================================================

    /**
     * Builds the Customers management tab.
     *
     * @return a configured {@link Tab} for managing customers
     */
    private Tab buildCustomersTab() {
        Tab tab = new Tab("Customers");
        GridPane grid = baseGrid();

        Text lblName       = label("Name:");
        Text lblPhone      = label("Phone:");
        Text lblEmail      = label("Email:");
        TextField tfName   = field("Full name");
        TextField tfPhone  = field("Phone number");
        TextField tfEmail  = field("Email address");
        Button btnSave     = button("Save Customer");
        Text lblRegistered = label("Registered:");
        ComboBox<String> cb = combo();
        Button btnRemove   = button("Remove Customer");

        refresh(cb, () -> service.getClients());

        btnSave.setOnAction(e -> {
            String name  = tfName.getText().trim();
            String phone = tfPhone.getText().trim();
            String email = tfEmail.getText().trim();
            if (name.isEmpty()) { warn("Please enter a customer name."); return; }
            try {
                if (service.saveClient(name, phone, email)) {
                    tfName.clear(); tfPhone.clear(); tfEmail.clear();
                    refresh(cb, () -> service.getClients());
                    info("Customer '" + name + "' saved.");
                }
            } catch (Exception ex) { err(ex); }
        });

        btnRemove.setOnAction(e -> {
            String sel = cb.getValue();
            if (sel == null) { warn("Select a customer to remove."); return; }
            try {
                if (service.removeClient(sel)) {
                    refresh(cb, () -> service.getClients());
                    info("Customer '" + sel + "' removed.");
                }
            } catch (Exception ex) { err(ex); }
        });

        grid.add(lblName,       0, 0); grid.add(tfName,  1, 0);
        grid.add(lblPhone,      0, 1); grid.add(tfPhone, 1, 1);
        grid.add(lblEmail,      0, 2); grid.add(tfEmail, 1, 2);
        grid.add(btnSave,       1, 3);
        grid.add(lblRegistered, 0, 4); grid.add(cb,      1, 4);
        grid.add(btnRemove,     1, 5);

        tab.setContent(scroll(grid));
        return tab;
    }

    // =========================================================================
    // UI helpers
    // =========================================================================

    /**
     * Creates a base {@link GridPane} with standard padding and gaps.
     *
     * @return a configured GridPane
     */
    private GridPane baseGrid() {
        GridPane g = new GridPane();
        g.setMinSize(600, 400);
        g.setPadding(new Insets(30, 40, 30, 40));
        g.setVgap(14); g.setHgap(16);
        g.setAlignment(Pos.CENTER);
        g.setStyle("-fx-background-color: #f0f4f8;");
        g.getColumnConstraints().addAll(new ColumnConstraints(130), new ColumnConstraints(280));
        return g;
    }

    /**
     * Creates a bold serif {@link Text} label.
     *
     * @param text the label text
     * @return a styled Text node
     */
    private Text label(String text) {
        Text t = new Text(text);
        t.setFont(Font.font("Serif", FontWeight.BOLD, 16));
        return t;
    }

    /**
     * Creates a {@link TextField} with a placeholder prompt.
     *
     * @param prompt the prompt text
     * @return a TextField
     */
    private TextField field(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        return tf;
    }

    /**
     * Creates a full-width {@link ComboBox}.
     *
     * @return a configured ComboBox
     */
    private ComboBox<String> combo() {
        ComboBox<String> cb = new ComboBox<>();
        cb.setMaxWidth(Double.MAX_VALUE);
        return cb;
    }

    /**
     * Creates a styled dark-blue {@link Button}.
     *
     * @param text the button label
     * @return a styled Button
     */
    private Button button(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        String base  = "-fx-background-color:#1a3a6b;-fx-text-fill:white;-fx-font-size:13pt;"
                     + "-fx-font-weight:bold;-fx-background-radius:6;-fx-cursor:hand;";
        String hover = "-fx-background-color:#2e5aab;-fx-text-fill:white;-fx-font-size:13pt;"
                     + "-fx-font-weight:bold;-fx-background-radius:6;-fx-cursor:hand;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e  -> btn.setStyle(base));
        return btn;
    }

    /**
     * Wraps a node in a fit-to-size {@link ScrollPane}.
     *
     * @param node the node to wrap
     * @return a ScrollPane
     */
    private ScrollPane scroll(javafx.scene.Node node) {
        ScrollPane sp = new ScrollPane(node);
        sp.setFitToWidth(true); sp.setFitToHeight(true);
        return sp;
    }

    /**
     * Refreshes a ComboBox using the supplied data source.
     *
     * @param cb       the ComboBox to update
     * @param supplier data source that returns a list of strings
     */
    private void refresh(ComboBox<String> cb, DataSupplier supplier) {
        try { cb.getItems().setAll(supplier.get()); }
        catch (Exception e) { showAlert(Alert.AlertType.ERROR, "Error", e.getMessage()); }
    }

    /** Shows an information alert. */
    private void info(String msg)  { showAlert(Alert.AlertType.INFORMATION, "Success", msg); }
    /** Shows a warning alert. */
    private void warn(String msg)  { showAlert(Alert.AlertType.WARNING, "Input Required", msg); }
    /** Shows an error alert from an exception. */
    private void err(Exception e)  { showAlert(Alert.AlertType.ERROR, "Error", e.getMessage()); }

    /**
     * Displays a modal alert dialog.
     *
     * @param type    alert severity
     * @param title   window title
     * @param message body text
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert a = new Alert(type);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(message);
        a.showAndWait();
    }

    /** Functional interface for data retrieval that may throw a checked exception. */
    @FunctionalInterface
    private interface DataSupplier { List<String> get() throws Exception; }

    /**
     * Application main method.
     *
     * @param args optional: server host/IP as first argument (default: localhost)
     */
    public static void main(String[] args) { launch(args); }
}
