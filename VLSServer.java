import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * VLSServer is the entry point for the server component of the Video Library System.
 *
 * <p>On startup it:
 * <ol>
 *   <li>Initialises the MySQL database (creates the schema and tables if absent).</li>
 *   <li>Creates and exports the {@link VLSServiceImpl} RMI object.</li>
 *   <li>Starts an RMI registry on port {@value #PORT} and binds the service
 *       under the name {@code "VLSService"}.</li>
 * </ol>
 * </p>
 *
 * <p><b>Usage:</b> Run on the machine designated as the Server. Clients connect
 * using this machine's IP address on port 1099.</p>
 *
 * @author VLS Team
 * @version 1.0
 */
public class VLSServer {

    /** RMI registry port. */
    private static final int PORT = 1098;

    /** Name under which the service is bound in the RMI registry. */
    public static final String SERVICE_NAME = "VLSService";

    /**
     * Main method – initialises MySQL and starts the RMI server.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        try {
            // Step 1: Initialise MySQL database and tables
            DatabaseHelper.initDatabase();

            // Step 2: Create the remote service object
            VLSService service = new VLSServiceImpl();

            // Step 3: Start the RMI registry and bind the service
            Registry registry = LocateRegistry.createRegistry(PORT);
            registry.rebind(SERVICE_NAME, service);

            System.out.println("============================================");
            System.out.println("  VLS Server running on port " + PORT);
            System.out.println("  Service bound as : " + SERVICE_NAME);
            System.out.println("  Waiting for client connections...");
            System.out.println("============================================");

        } catch (Exception e) {
            System.err.println("[Server] Fatal error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
