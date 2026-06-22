package com.weblabs.lab14;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDao {
    public StudentDao() {
        Database.loadDriver();
        createTable();
        seedIfEmpty();
    }

    public List<Student> findAll() {
        String sql = "SELECT id, name, email, course FROM students ORDER BY id DESC";
        List<Student> students = new ArrayList<>();

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                students.add(mapStudent(resultSet));
            }
            return students;
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to load students.", exception);
        }
    }

    public Optional<Student> findById(int id) {
        String sql = "SELECT id, name, email, course FROM students WHERE id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapStudent(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to find student.", exception);
        }
    }

    public void create(Student student) {
        String sql = "INSERT INTO students (name, email, course) VALUES (?, ?, ?)";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, student.getName());
            statement.setString(2, student.getEmail());
            statement.setString(3, student.getCourse());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to add student.", exception);
        }
    }

    public void update(Student student) {
        String sql = "UPDATE students SET name = ?, email = ?, course = ? WHERE id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, student.getName());
            statement.setString(2, student.getEmail());
            statement.setString(3, student.getCourse());
            statement.setInt(4, student.getId());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to update student.", exception);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM students WHERE id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to delete student.", exception);
        }
    }

    private void createTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS students (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(100) NOT NULL,
                    email VARCHAR(120) NOT NULL,
                    course VARCHAR(80) NOT NULL
                )
                """;

        try (Connection connection = Database.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to create students table.", exception);
        }
    }

    private void seedIfEmpty() {
        String countSql = "SELECT COUNT(*) FROM students";
        String insertSql = "INSERT INTO students (name, email, course) VALUES (?, ?, ?)";

        try (Connection connection = Database.getConnection();
             Statement countStatement = connection.createStatement();
             ResultSet resultSet = countStatement.executeQuery(countSql)) {
            resultSet.next();
            if (resultSet.getInt(1) > 0) {
                return;
            }

            try (PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {
                insertStatement.setString(1, "Ananya Sharma");
                insertStatement.setString(2, "ananya@example.com");
                insertStatement.setString(3, "Java Web Development");
                insertStatement.executeUpdate();

                insertStatement.setString(1, "Rahul Mehta");
                insertStatement.setString(2, "rahul@example.com");
                insertStatement.setString(3, "Database Systems");
                insertStatement.executeUpdate();
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to seed students table.", exception);
        }
    }

    private Student mapStudent(ResultSet resultSet) throws SQLException {
        return new Student(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                resultSet.getString("email"),
                resultSet.getString("course")
        );
    }
}
