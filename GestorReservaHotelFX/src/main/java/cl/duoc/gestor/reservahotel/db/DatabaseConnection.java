package cl.duoc.gestor.reservahotel.db;

import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    private static final String DB_URL = "jdbc:sqlite:" +
            Paths.get("hotel.db").toAbsolutePath().normalize().toString().replace("\\", "/");

    private static boolean inicializada = false;

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void inicializarBaseDatos() {
        if (inicializada) {
            return;
        }

        String crearHuesped = """
                CREATE TABLE IF NOT EXISTS huesped (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    rut TEXT NOT NULL UNIQUE,
                    nombre TEXT NOT NULL,
                    telefono TEXT
                );
                """;

        String crearReserva = """
                CREATE TABLE IF NOT EXISTS reserva (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    huesped_id INTEGER NOT NULL,
                    nro_habitacion TEXT NOT NULL,
                    tipo TEXT NOT NULL,
                    noches INTEGER NOT NULL,
                    tarifa_noche INTEGER NOT NULL,
                    FOREIGN KEY (huesped_id) REFERENCES huesped(id)
                );
                """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(crearHuesped);
            stmt.execute(crearReserva);

            // Solo inserta datos iniciales si ambas tablas están completamente vacías
            if (contarRegistros(conn, "huesped") == 0 && contarRegistros(conn, "reserva") == 0) {
                insertarDatosIniciales(conn);
            }

            inicializada = true;
        } catch (SQLException e) {
            throw new RuntimeException("Error al inicializar la base de datos: " + e.getMessage(), e);
        }
    }

    private static int contarRegistros(Connection conn, String tabla) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + tabla;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static void insertarDatosIniciales(Connection conn) throws SQLException {
        String insertHuesped = "INSERT OR IGNORE INTO huesped (rut, nombre, telefono) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertHuesped)) {
            ps.setString(1, "18.234.567-8");
            ps.setString(2, "Camila Rojas");
            ps.setString(3, "+56 9 1111 2222");
            ps.executeUpdate();

            ps.setString(1, "19.876.543-2");
            ps.setString(2, "Diego Morales");
            ps.setString(3, "+56 9 3333 4444");
            ps.executeUpdate();
        }

        int idCamila = buscarIdHuespedPorRut(conn, "18.234.567-8");
        int idDiego = buscarIdHuespedPorRut(conn, "19.876.543-2");

        String insertReserva = "INSERT INTO reserva (huesped_id, nro_habitacion, tipo, noches, tarifa_noche) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertReserva)) {
            if (idCamila > 0) {
                ps.setInt(1, idCamila);
                ps.setString(2, "101");
                ps.setString(3, "ESTANDAR");
                ps.setInt(4, 2);
                ps.setInt(5, 45000);
                ps.executeUpdate();
            }
            if (idDiego > 0) {
                ps.setInt(1, idDiego);
                ps.setString(2, "302");
                ps.setString(3, "SUITE");
                ps.setInt(4, 3);
                ps.setInt(5, 45000);
                ps.executeUpdate();
            }
        }
    }

    private static int buscarIdHuespedPorRut(Connection conn, String rut) throws SQLException {
        String sql = "SELECT id FROM huesped WHERE rut = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("id") : 0;
            }
        }
    }
}