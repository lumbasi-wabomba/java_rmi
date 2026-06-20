import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * VLSService defines the remote interface for the Video Library System server.
 *
 * <p>Clients (Admin and Customer) invoke these methods over Java RMI. The server
 * processes all requests and performs the corresponding MySQL database operations.</p>
 *
 * @author VLS Team
 * @version 1.0
 */
public interface VLSService extends Remote {

    // -------------------------------------------------------------------------
    // Genre operations
    // -------------------------------------------------------------------------

    /**
     * Saves a new genre to the database.
     *
     * @param name the name of the genre
     * @return {@code true} if saved successfully
     * @throws RemoteException if a remote communication error occurs
     */
    boolean saveGenre(String name) throws RemoteException;

    /**
     * Deactivates a genre (soft-delete) by name.
     *
     * @param name the name of the genre to remove
     * @return {@code true} if removed successfully
     * @throws RemoteException if a remote communication error occurs
     */
    boolean removeGenre(String name) throws RemoteException;

    /**
     * Returns a list of all active genre names.
     *
     * @return list of genre name strings
     * @throws RemoteException if a remote communication error occurs
     */
    List<String> getGenres() throws RemoteException;

    // -------------------------------------------------------------------------
    // Movie operations
    // -------------------------------------------------------------------------

    /**
     * Saves a new movie linked to the given genre.
     *
     * @param title     the movie title
     * @param genreName the genre the movie belongs to
     * @return {@code true} if saved successfully
     * @throws RemoteException if a remote communication error occurs
     */
    boolean saveMovie(String title, String genreName) throws RemoteException;

    /**
     * Deactivates a movie (soft-delete) by title.
     *
     * @param title the movie title to remove
     * @return {@code true} if removed successfully
     * @throws RemoteException if a remote communication error occurs
     */
    boolean removeMovie(String title) throws RemoteException;

    /**
     * Returns active movie titles belonging to the given genre.
     *
     * @param genreName the genre to filter by
     * @return list of movie title strings
     * @throws RemoteException if a remote communication error occurs
     */
    List<String> getMoviesByGenre(String genreName) throws RemoteException;

    // -------------------------------------------------------------------------
    // Client operations
    // -------------------------------------------------------------------------

    /**
     * Saves a new customer to the database.
     *
     * @param fullname the customer's full name
     * @param phone    the customer's phone number
     * @param email    the customer's email address
     * @return {@code true} if saved successfully
     * @throws RemoteException if a remote communication error occurs
     */
    boolean saveClient(String fullname, String phone, String email) throws RemoteException;

    /**
     * Deactivates a customer (soft-delete) by full name.
     *
     * @param fullname the customer's full name
     * @return {@code true} if removed successfully
     * @throws RemoteException if a remote communication error occurs
     */
    boolean removeClient(String fullname) throws RemoteException;

    /**
     * Returns a list of all active customer full names.
     *
     * @return list of customer name strings
     * @throws RemoteException if a remote communication error occurs
     */
    List<String> getClients() throws RemoteException;

    // -------------------------------------------------------------------------
    // Rental operations
    // -------------------------------------------------------------------------

    /**
     * Creates a rental record assigning a movie to a customer.
     *
     * @param clientName the customer's full name
     * @param movieTitle the title of the movie being rented
     * @return {@code true} if saved successfully
     * @throws RemoteException if a remote communication error occurs
     */
    boolean saveRental(String clientName, String movieTitle) throws RemoteException;

    /**
     * Marks a borrowed movie as returned for the given customer.
     *
     * @param clientName the customer's full name
     * @param movieTitle the title of the movie being returned
     * @return {@code true} if updated successfully
     * @throws RemoteException if a remote communication error occurs
     */
    boolean returnMovie(String clientName, String movieTitle) throws RemoteException;

    /**
     * Returns movies currently borrowed (not yet returned) by the given customer.
     *
     * @param clientName the customer's full name
     * @return list of borrowed movie title strings
     * @throws RemoteException if a remote communication error occurs
     */
    List<String> getBorrowedMovies(String clientName) throws RemoteException;

    /**
     * Returns movies that have been returned by the given customer.
     *
     * @param clientName the customer's full name
     * @return list of returned movie title strings
     * @throws RemoteException if a remote communication error occurs
     */
    List<String> getReturnedMovies(String clientName) throws RemoteException;
}
