package com.example.mockservice.db;

import com.example.mockservice.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.sql.*;

@Slf4j
@Repository
public class DataBaseWorker {

    private static final String SELECT_BY_LOGIN = """
            SELECT c.login, c.password, c.date, e.email
            FROM user_credentials c
            LEFT JOIN user_emails e ON e.login = c.login
            WHERE c.login = '%s'
            """;

    private static final String INSERT_USER =
            "INSERT INTO user_credentials (login, password, date) VALUES (?, ?, ?)";

    private static final String INSERT_EMAIL =
            "INSERT INTO user_emails (login, email) VALUES (?, ?)";


    private final String url;
    private final String username;
    private final String password;

    public DataBaseWorker(@Value("${app.db.url}") String url,
                          @Value("${app.db.username}") String username,
                          @Value("${app.db.password}") String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }


    public User findByLogin(String login) {
        Connection connection = null;
        Statement statement = null;
        ResultSet rs = null;
        try {
            connection = getConnection();
            statement = connection.createStatement();
            rs = statement.executeQuery(String.format(SELECT_BY_LOGIN, login));

            if (rs.next()) {
                Timestamp ts = rs.getTimestamp("date");
                return User.builder()
                        .login(rs.getString("login"))
                        .password(rs.getString("password"))
                        .email(rs.getString("email"))
                        .date(ts != null ? ts.toLocalDateTime() : null)
                        .build();
            }
            return null;

        } catch (SQLException e) {
            log.error("Ошибка при выборке пользователя login={}", login, e);
            throw new RuntimeException("Database select failed", e);

        } finally {
            // порядок закрытия — обратный порядку открытия
            try {
                if (rs != null) rs.close();
            } catch (SQLException e) {
                log.warn("close rs", e);
            }
            try {
                if (statement != null) statement.close();
            } catch (SQLException e) {
                log.warn("close stmt", e);
            }
            try {
                if (connection != null) connection.close();
            } catch (SQLException e) {
                log.warn("close conn", e);
            }
        }
    }


    public int insert(User user) {
        try (Connection connection = getConnection();
             PreparedStatement psUser = connection.prepareStatement(INSERT_USER);
             PreparedStatement psEmail = connection.prepareStatement(INSERT_EMAIL)) {

            connection.setAutoCommit(false);          // начинаем транзакцию
            try {
                psUser.setString(1, user.getLogin());
                psUser.setString(2, user.getPassword());
                psUser.setTimestamp(3, Timestamp.valueOf(user.getDate()));
                int rowsUsers = psUser.executeUpdate();

                psEmail.setString(1, user.getLogin());
                psEmail.setString(2, user.getEmail());
                int rowsEmails = psEmail.executeUpdate();

                connection.commit();
                return rowsUsers + rowsEmails;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            log.error("Ошибка при вставке пользователя login={}", user.getLogin(), e);
            throw new RuntimeException("Database insert failed", e);
        }
    }
}