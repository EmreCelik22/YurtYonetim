package org.yurt_yonetim.connections;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static volatile DatabaseConnection instance; //volatile = yapılan değişikliğin anında ana belleğe yansımasını ve tüm thread'lerin güncel nesneyi görmesini sağlar.
    private Connection connection;

    private static final String URL =
            "jdbc:sqlserver://localhost:1433;databaseName=yurt_yonetim_db;encrypt=true;trustServerCertificate=true;";
    private static final String USER = "sa"; //Sql server'a giriş yaparken gereken varsayılan admin bilgileri
    private static final String PASSWORD = "1234";

    private DatabaseConnection() throws SQLException {
        this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static DatabaseConnection getInstance() throws SQLException {
        if (instance == null || instance.getConnection().isClosed()) { // SINGLETON YAPISI
            synchronized (DatabaseConnection.class) {
                if (instance == null || instance.getConnection().isClosed()) {
                    instance = new DatabaseConnection();
                }
            }
        }

        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

}