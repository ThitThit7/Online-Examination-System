package com.example.examproject;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String url = "jdbc:mysql://localhost:3306/exam";
    private static final String user = "root";
    private static final String password = "thit776985";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url,user,password);
    }

    public static void main(String[] args) {
        try {
            Connection connection = DBConnection.getConnection();
            if(connection != null){
                System.out.println("Connected!");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

}

