/*
Author:         Phologo Motswaledi
Date:           2026
Program Name:   KanaDojo
Class Name:     DBConnection

Function:
 *  - Establishes a connection to the KanaDojo database.
 *  - Executes INSERT, UPDATE and DELETE SQL statements.
 *  - Executes SELECT queries and returns their results.
 */
package PM.util;

import java.sql.*;

public class DBConnection {
    private static final String url = "jdbc:ucanaccess://"
            + "src\\DB\\KanaDojoDB.accdb";
    private Connection conn;
    private PreparedStatement statement;
    private ResultSet resultSet;
    private String username;
    private String password;
    
    public DBConnection() {
        try {
            conn = DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            e.printStackTrace();
            DialogUtils.showError("Unable to connect to the KanaDojo database."
                    + "\nPlease try again.");
        }
    }
    
    public int update(String sql) throws SQLException {
        statement = conn.prepareStatement(sql);
        int rows = statement.executeUpdate();
        statement.close();
        
        return rows;
    }
    
    public ResultSet query(String stmt) throws SQLException{
        statement = conn.prepareStatement(stmt);
        resultSet = statement.executeQuery();
        return resultSet;
    }
    
    public String processResultSet(ResultSet rs) {
        String temp = "";
        try {
            ResultSetMetaData meta = rs.getMetaData();
            int size = meta.getColumnCount();
            
            while (rs.next()) {
                for (int i = 1; i <= size; i++) {
                    Object value = rs.getObject(i);       
                    if (i > 1) 
                        temp += "#";
                    temp += value;
                }
                temp += "\n";
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return temp;
    }
}
