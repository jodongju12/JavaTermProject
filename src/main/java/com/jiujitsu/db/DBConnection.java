
package com.jiujitsu.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JPasswordField;
import javax.swing.JOptionPane;

public class DBConnection {

    private static final String URL =
            "jdbc:oracle:thin:@localhost:1521:xe";

    private static final String USER = "c##dbsoft";

    private static String cachedPassword;

    public static Connection getConnection() {

        try {
            if (cachedPassword == null) {

                String envPassword =
                        System.getenv("ORACLE_DB_PASSWORD");

                if (envPassword != null && !envPassword.isEmpty()) {
                    cachedPassword = envPassword;
                } else {
                    JPasswordField passwordField =
                            new JPasswordField();

                    int result = JOptionPane.showConfirmDialog(
                            null,
                            passwordField,
                            "Oracle DB 비밀번호 입력",
                            JOptionPane.OK_CANCEL_OPTION
                    );

                    if (result != JOptionPane.OK_OPTION) {
                        return null;
                    }

                    cachedPassword =
                            new String(passwordField.getPassword());
                }
            }

            return DriverManager.getConnection(
                    URL, USER, cachedPassword
            );

        } catch (SQLException e) {

            cachedPassword = null;

            JOptionPane.showMessageDialog(
                    null,
                    "DB 연결 실패:\n" + e.getMessage()
            );

            return null;
        }
    }
}
