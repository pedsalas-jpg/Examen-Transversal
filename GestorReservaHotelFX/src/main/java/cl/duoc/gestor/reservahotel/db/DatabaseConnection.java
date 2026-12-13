package cl.duoc.gestor.reservahotel.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:hotel.db";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void inicializarBaseDatos() {
        String sqlHuesped = """
                CREATE TABLE IF NOT EXISTS huesped (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    rut TEXT NOT NULL UNIQUE,
                    nombre TEXT NOT NULL,
                    telefono TEXT NOT NULL
                );
                """;

        String sqlReserva = """
                CREATE TABLE IF NOT EXISTS reserva (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nro_habitacion TEXT NOT NULL,
                    noches INTEGER NOT NULL CHECK (noches > 0),
                    tarifa_noche INTEGER NOT NULL CHECK (tarifa_noche > 0),
                    tipo TEXT NOT NULL CHECK (tipo IN ('ESTANDAR', 'SUITE')),
                    huesped_id INTEGER NOT NULL,
                    FOREIGN KEY (huesped_id) REFERENCES huesped(id) ON DELETE CASCADE
                );
                """;

        String seedHuespedes = """
                INSERT OR IGNORE INTO huesped (id, rut, nombre, telefono) VALUES
                    (1, '18.234.567-8', 'Camila Rojas', '+56 9 8111 2233'),
                    (2, '16.987.654-3', 'Diego Morales', '+56 9 7444 5566');
                """;

        String seedReservas = """
                INSERT OR IGNORE INTO reserva (id, nro_habitacion, noches, tarifa_noche, tipo, huesped_id) VALUES
                    (1, '101', 2, 45000, 'ESTANDAR', 1),
                    (2, '302', 3, 70000, 'SUITE', 2);
                """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sqlHuesped);
            stmt.execute(sqlReserva);
            stmt.execute(seedHuespedes);
            stmt.execute(seedReservas);
        } catch (SQLException e) {
            throw new RuntimeException("Error al inicializar la base de datos SQLite: " + e.getMessage(), e);
        }
    }
}
