import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * VLSServiceImpl is the server-side implementation of the {@link VLSService} RMI interface.
 *
 * <p>All database operations use MySQL via JDBC through {@link DatabaseHelper}.
 * This object is exported by the RMI runtime and bound in the registry so that
 * remote clients can invoke its methods transparently over the network.</p>
 *
 * @author VLS Team
 * @version 1.0
 */
public class VLSServiceImpl extends UnicastRemoteObject implements VLSService {

    /**
     * Constructs and exports a new VLSServiceImpl as an RMI remote object.
     *
     * @throws RemoteException if the object cannot be exported
     */
    public VLSServiceImpl() throws RemoteException {
        super();
    }

    // =========================================================================
    // Genre operations
    // =========================================================================

    /** {@inheritDoc} */
    @Override
    public boolean saveGenre(String name) throws RemoteException {
        String sql = "INSERT INTO genres (genre, isactive) VALUES (?, 1)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[Server] saveGenre: " + e.getMessage());
            return false;
        }
    }

    /** {@inheritDoc} */
    @Override
    public boolean removeGenre(String name) throws RemoteException {
        String sql = "UPDATE genres SET isactive = 0 WHERE genre = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[Server] removeGenre: " + e.getMessage());
            return false;
        }
    }

    /** {@inheritDoc} */
    @Override
    public List<String> getGenres() throws RemoteException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT genre FROM genres WHERE isactive = 1 ORDER BY genre";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(rs.getString("genre"));
        } catch (SQLException e) {
            System.err.println("[Server] getGenres: " + e.getMessage());
        }
        return list;
    }

    // =========================================================================
    // Movie operations
    // =========================================================================

    /** {@inheritDoc} */
    @Override
    public boolean saveMovie(String title, String genreName) throws RemoteException {
        String findGenre  = "SELECT id FROM genres WHERE genre = ? AND isactive = 1";
        String insertMovie = "INSERT INTO movies (genre_id, title, isactive) VALUES (?, ?, 1)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps1 = conn.prepareStatement(findGenre)) {
            ps1.setString(1, genreName.trim());
            ResultSet rs = ps1.executeQuery();
            if (!rs.next()) return false;
            int genreId = rs.getInt("id");
            try (PreparedStatement ps2 = conn.prepareStatement(insertMovie)) {
                ps2.setInt(1, genreId);
                ps2.setString(2, title.trim());
                ps2.executeUpdate();
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[Server] saveMovie: " + e.getMessage());
            return false;
        }
    }

    /** {@inheritDoc} */
    @Override
    public boolean removeMovie(String title) throws RemoteException {
        String sql = "UPDATE movies SET isactive = 0 WHERE title = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title.trim());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[Server] removeMovie: " + e.getMessage());
            return false;
        }
    }

    /** {@inheritDoc} */
    @Override
    public List<String> getMoviesByGenre(String genreName) throws RemoteException {
        List<String> list = new ArrayList<>();
        String sql =
            "SELECT m.title FROM movies m "
            + "JOIN genres g ON m.genre_id = g.id "
            + "WHERE g.genre = ? AND m.isactive = 1 ORDER BY m.title";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, genreName.trim());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(rs.getString("title"));
        } catch (SQLException e) {
            System.err.println("[Server] getMoviesByGenre: " + e.getMessage());
        }
        return list;
    }

    // =========================================================================
    // Client operations
    // =========================================================================

    /** {@inheritDoc} */
    @Override
    public boolean saveClient(String fullname, String phone, String email) throws RemoteException {
        String sql = "INSERT INTO clients (fullname, phone, email, isactive) VALUES (?, ?, ?, 1)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullname.trim());
            ps.setString(2, phone.trim());
            ps.setString(3, email.trim());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[Server] saveClient: " + e.getMessage());
            return false;
        }
    }

    /** {@inheritDoc} */
    @Override
    public boolean removeClient(String fullname) throws RemoteException {
        String sql = "UPDATE clients SET isactive = 0 WHERE fullname = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullname.trim());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[Server] removeClient: " + e.getMessage());
            return false;
        }
    }

    /** {@inheritDoc} */
    @Override
    public List<String> getClients() throws RemoteException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT fullname FROM clients WHERE isactive = 1 ORDER BY fullname";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(rs.getString("fullname"));
        } catch (SQLException e) {
            System.err.println("[Server] getClients: " + e.getMessage());
        }
        return list;
    }

    // =========================================================================
    // Rental operations
    // =========================================================================

    /** {@inheritDoc} */
    @Override
    public boolean saveRental(String clientName, String movieTitle) throws RemoteException {
        String findClient  = "SELECT id FROM clients WHERE fullname = ? AND isactive = 1";
        String findMovie   = "SELECT id FROM movies  WHERE title    = ? AND isactive = 1";
        String insertRental = "INSERT INTO rentals (client_id, movie_id, returned) VALUES (?, ?, 0)";
        try (Connection conn = DatabaseHelper.getConnection()) {
            int clientId, movieId;
            try (PreparedStatement ps = conn.prepareStatement(findClient)) {
                ps.setString(1, clientName.trim());
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) return false;
                clientId = rs.getInt("id");
            }
            try (PreparedStatement ps = conn.prepareStatement(findMovie)) {
                ps.setString(1, movieTitle.trim());
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) return false;
                movieId = rs.getInt("id");
            }
            try (PreparedStatement ps = conn.prepareStatement(insertRental)) {
                ps.setInt(1, clientId);
                ps.setInt(2, movieId);
                ps.executeUpdate();
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[Server] saveRental: " + e.getMessage());
            return false;
        }
    }

    /** {@inheritDoc} */
    @Override
    public boolean returnMovie(String clientName, String movieTitle) throws RemoteException {
        String sql =
            "UPDATE rentals r "
            + "JOIN clients c ON r.client_id = c.id "
            + "JOIN movies  m ON r.movie_id  = m.id "
            + "SET r.returned = 1 "
            + "WHERE c.fullname = ? AND m.title = ? AND r.returned = 0";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, clientName.trim());
            ps.setString(2, movieTitle.trim());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[Server] returnMovie: " + e.getMessage());
            return false;
        }
    }

    /** {@inheritDoc} */
    @Override
    public List<String> getBorrowedMovies(String clientName) throws RemoteException {
        List<String> list = new ArrayList<>();
        String sql =
            "SELECT m.title FROM rentals r "
            + "JOIN movies  m ON r.movie_id  = m.id "
            + "JOIN clients c ON r.client_id = c.id "
            + "WHERE c.fullname = ? AND r.returned = 0 ORDER BY m.title";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, clientName.trim());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(rs.getString("title"));
        } catch (SQLException e) {
            System.err.println("[Server] getBorrowedMovies: " + e.getMessage());
        }
        return list;
    }

    /** {@inheritDoc} */
    @Override
    public List<String> getReturnedMovies(String clientName) throws RemoteException {
        List<String> list = new ArrayList<>();
        String sql =
            "SELECT m.title FROM rentals r "
            + "JOIN movies  m ON r.movie_id  = m.id "
            + "JOIN clients c ON r.client_id = c.id "
            + "WHERE c.fullname = ? AND r.returned = 1 ORDER BY m.title";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, clientName.trim());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(rs.getString("title"));
        } catch (SQLException e) {
            System.err.println("[Server] getReturnedMovies: " + e.getMessage());
        }
        return list;
    }
}
