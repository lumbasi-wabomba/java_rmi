/**
 * DatabaseHelper provides utility methods for connecting to and managing
 * the MySQL database used by the Video Library System.
 *
 * <p>Update the constants {@code DB_HOST}, {@code DB_PORT}, {@code DB_NAME},
 * {@code DB_USER}, and {@code DB_PASS} to match your MySQL server configuration
 * before running the application.</p>
 *
 * @author VLS Team
 * @version 1.0
 */
public class DatabaseHelper {

    /** MySQL server hostname or IP address. */
    private static final String DB_HOST = "localhost";

    /** MySQL server port (default 3306). */
    private static final String DB_PORT = "3306";

    /** Name of the MySQL database/schema to use. */
    private static final String DB_NAME = "vls_db";

    /** MySQL username. */
    private static final String DB_USER = "root";

    /** MySQL password. */
    private static final String DB_PASS = "password";

    /** Full JDBC connection URL. */
    private static final String DB_URL =
            "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    /**
     * Returns a new connection to the MySQL database.
     *
     * @return a {@link java.sql.Connection} to the database
     * @throws java.sql.SQLException if a database access error occurs
     */
    public static java.sql.Connection getConnection() throws java.sql.SQLException {
        return java.sql.DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    /**
     * Initialises the database by creating the schema and all required tables
     * if they do not already exist.
     *
     * <p>Tables created: genres, movies, clients, rentals.</p>
     */
    public static void initDatabase() {
        // Create the schema if it doesn't exist, then select it
        String createSchema = "CREATE DATABASE IF NOT EXISTS " + DB_NAME;
        String useSchema    = "USE " + DB_NAME;

        String genres =
            "CREATE TABLE IF NOT EXISTS genres ("
            + "id       INT AUTO_INCREMENT PRIMARY KEY,"
            + "genre    VARCHAR(100) NOT NULL,"
            + "isactive TINYINT(1) DEFAULT 1"
            + ") ENGINE=InnoDB;";

        String movies =
            "CREATE TABLE IF NOT EXISTS movies ("
            + "id       INT AUTO_INCREMENT PRIMARY KEY,"
            + "genre_id INT NOT NULL,"
            + "title    VARCHAR(200) NOT NULL,"
            + "isactive TINYINT(1) DEFAULT 1,"
            + "FOREIGN KEY (genre_id) REFERENCES genres(id)"
            + ") ENGINE=InnoDB;";

        String clients =
            "CREATE TABLE IF NOT EXISTS clients ("
            + "id       INT AUTO_INCREMENT PRIMARY KEY,"
            + "fullname VARCHAR(150) NOT NULL,"
            + "phone    VARCHAR(20),"
            + "email    VARCHAR(100),"
            + "isactive TINYINT(1) DEFAULT 1"
            + ") ENGINE=InnoDB;";

        String rentals =
            "CREATE TABLE IF NOT EXISTS rentals ("
            + "id        INT AUTO_INCREMENT PRIMARY KEY,"
            + "client_id INT NOT NULL,"
            + "movie_id  INT NOT NULL,"
            + "returned  TINYINT(1) DEFAULT 0,"
            + "FOREIGN KEY (client_id) REFERENCES clients(id),"
            + "FOREIGN KEY (movie_id)  REFERENCES movies(id)"
            + ") ENGINE=InnoDB;";

        // Connect without specifying a DB first so we can create it
        String bootstrapUrl =
            "jdbc:mysql://" + DB_HOST + ":" + DB_PORT
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

        try (java.sql.Connection conn =
                     java.sql.DriverManager.getConnection(bootstrapUrl, DB_USER, DB_PASS);
             java.sql.Statement stmt = conn.createStatement()) {

            stmt.execute(createSchema);
            stmt.execute(useSchema);
            stmt.execute(genres);
            stmt.execute(movies);
            stmt.execute(clients);
            stmt.execute(rentals);
            System.out.println("[DB] MySQL tables initialised successfully.");

        } catch (java.sql.SQLException e) {
            System.err.println("[DB] Error initialising tables: " + e.getMessage());
        }
    }
}
