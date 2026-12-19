package com.laundry.dao;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionSQLite {

    private static final String DB_FOLDER = "data";
    private static final String DB_PATH = DB_FOLDER + File.separator + "laundry.db";
    private static final String URL = "jdbc:sqlite:" + DB_PATH;

    public static Connection conectar() throws SQLException {
        File carpeta = new File(DB_FOLDER);
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }
        Connection conn = DriverManager.getConnection(URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void inicializarBD() {
        try (Connection conn = conectar()) {
            if (!existeTablaCliente(conn)) {
                ejecutarSchema(conn);
                System.out.println("Base de datos creada e inicializada en: " + DB_PATH);
            } else {
                System.out.println("Base de datos encontrada en: " + DB_PATH);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error al inicializar la base de datos SQLite", e);
        }
    }

    private static boolean existeTablaCliente(Connection conn) throws SQLException {
        String sql = "SELECT name FROM sqlite_master WHERE type='table' AND name='cliente';";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next();
        }
    }

    private static void ejecutarSchema(Connection conn) throws Exception {
        InputStream is = ConexionSQLite.class.getResourceAsStream("/schema.sql");
        if (is == null) {
            throw new RuntimeException("No se encontró /schema.sql en src/main/resources");
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String trimmed = linea.trim();
                // Ignorar líneas vacías y comentarios
                if (!trimmed.isEmpty() && !trimmed.startsWith("--")) {
                    sb.append(linea).append("\n");
                }
            }
        }

        // Ejecutar cada sentencia SQL separada por punto y coma
        String[] sentencias = sb.toString().split(";");
        try (Statement stmt = conn.createStatement()) {
            for (String sentencia : sentencias) {
                String sql = sentencia.trim();
                if (!sql.isEmpty()) {
                    stmt.execute(sql + ";");
                }
            }
        }
    }
}