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
 * CustomerClient is the JavaFX GUI application for the Customer user of the Video Library System.
 *
 * <p>The Customer can:
 * <ul>
 *   <li>Select themselves from the registered customers list</li>
 *   <li>Browse movies by genre and rent one</li>
 *   <li>View their currently borrowed movies and return them</li>
 *   <li>View their previously returned movies</li>
 * </ul>
 * All operations are executed via RMI calls to {@link VLSService} on the server.</p>
 *
 * <p><b>Usage:</b> {@code java CustomerClient <server-ip>}  (default: localhost)</p>
 *
 * @author VLS Team
 * @version 1.0
 */
public class CustomerClient extends Application {

    /** Remote service stub. */
    private VLSService service;

    /** Server host / IP supplied as a launch argument. */
    private String serverHost = "localhost";

    /**
     * JavaFX entry point – connects to the RMI server and builds the UI.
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
            System.out.println("[Customer] Connected to VLS Server at " + serverHost);
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Connection Error",
                    "Cannot connect to server at " + serverHost + ":\n" + e.getMessage());
            Platform.exit();
            return;
        }

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.getTabs().add(buildRentalsTab());

        primaryStage.setTitle("VLS Customer Portal – " + serverHost);
        primaryStage.setScene(new Scene(tabPane, 650, 560));
        primaryStage.show();
    }

    // =========================================================================
    // Rentals Tab
    // =========================================================================

    /**
     * Builds the Rentals tab where customers can rent and return movies.
     *
     * @return a configured {@link Tab} for rental operations
     */
    private Tab buildRentalsTab() {
        Tab tab = new Tab("Rentals");
        GridPane grid = baseGrid();

        Text lblCustomer  = label("Customer:");
        ComboBox<String> cbCustomer = combo("Select your name");

        Text lblGenre     = label("Genre:");
        ComboBox<String> cbGenre = combo("Select genre");

        Text lblMovies    = label("Movies:");
        ComboBox<String> cbMovies = combo("Select movie");

        Button btnSave    = button("Save Rental");

        Separator sep     = new Separator();

        Text lblBorrowed  = label("Borrowed:");
        ComboBox<String> cbBorrowed = combo("Your borrowed movies");

        Button btnReturn  = button("Return Movie");

        Text lblReturned  = label("Returned:");
        ComboBox<String> cbReturned = combo("Your returned movies");

        // Populate dropdowns
        refresh(cbCustomer, () -> service.getClients());
        refresh(cbGenre,    () -> service.getGenres());

        // Customer selection → refresh borrowed / returned lists
        cbCustomer.setOnAction(e -> {
            String c = cbCustomer.getValue();
            if (c != null) {
                refresh(cbBorrowed, () -> service.getBorrowedMovies(c));
                refresh(cbReturned, () -> service.getReturnedMovies(c));
            }
        });

        // Genre selection → populate movies for that genre
        cbGenre.setOnAction(e -> {
            String g = cbGenre.getValue();
            if (g != null) refresh(cbMovies, () -> service.getMoviesByGenre(g));
        });

        // Rent a movie
        btnSave.setOnAction(e -> {
            String customer = cbCustomer.getValue();
            String movie    = cbMovies.getValue();
            if (customer == null || movie == null) {
                warn("Please select your name and a movie to rent.");
                return;
            }
            try {
                if (service.saveRental(customer, movie)) {
                    refresh(cbBorrowed, () -> service.getBorrowedMovies(customer));
                    info("'" + movie + "' rented to " + customer + ".");
                } else {
                    warn("Could not save rental. Please try again.");
                }
            } catch (Exception ex) { err(ex); }
        });

        // Return a borrowed movie
        btnReturn.setOnAction(e -> {
            String customer = cbCustomer.getValue();
            String movie    = cbBorrowed.getValue();
            if (customer == null || movie == null) {
                warn("Please select your name and the movie to return.");
                return;
            }
            try {
                if (service.returnMovie(customer, movie)) {
                    refresh(cbBorrowed, () -> service.getBorrowedMovies(customer));
                    refresh(cbReturned, () -> service.getReturnedMovies(customer));
                    info("'" + movie + "' returned successfully.");
                }
            } catch (Exception ex) { err(ex); }
        });

        // Layout
        grid.add(lblCustomer, 0, 0); grid.add(cbCustomer, 1, 0);
        grid.add(lblGenre,    0, 1); grid.add(cbGenre,    1, 1);
        grid.add(lblMovies,   0, 2); grid.add(cbMovies,   1, 2);
        grid.add(btnSave,     1, 3);
        grid.add(sep,         0, 4); GridPane.setColumnSpan(sep, 2);
        grid.add(lblBorrowed, 0, 5); grid.add(cbBorrowed, 1, 5);
        grid.add(btnReturn,   1, 6);
        grid.add(lblReturned, 0, 7); grid.add(cbReturned, 1, 7);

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
        g.setMinSize(600, 500);
        g.setPadding(new Insets(30, 40, 30, 40));
        g.setVgap(14); g.setHgap(16);
        g.setAlignment(Pos.CENTER);
        g.setStyle("-fx-background-color: #eef2f7;");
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
     * Creates a full-width {@link ComboBox} with a prompt.
     *
     * @param prompt the placeholder text
     * @return a configured ComboBox
     */
    private ComboBox<String> combo(String prompt) {
        ComboBox<String> cb = new ComboBox<>();
        cb.setMaxWidth(Double.MAX_VALUE);
        cb.setPromptText(prompt);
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
    private void info(String msg) { showAlert(Alert.AlertType.INFORMATION, "Success", msg); }
    /** Shows a warning alert. */
    private void warn(String msg) { showAlert(Alert.AlertType.WARNING, "Input Required", msg); }
    /** Shows an error alert from an exception. */
    private void err(Exception e) { showAlert(Alert.AlertType.ERROR, "Error", e.getMessage()); }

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
