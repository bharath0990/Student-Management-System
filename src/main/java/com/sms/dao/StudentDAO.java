package com.sms.dao;

import com.sms.db.DBConnection;
import com.sms.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data access layer for student CRUD operations using JDBC.
 */
public class StudentDAO {

    private static final String INSERT_SQL =
            "INSERT INTO students (roll_number, full_name, email, phone, course, year_of_study, gender, address) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_SQL =
            "UPDATE students SET roll_number = ?, full_name = ?, email = ?, phone = ?, course = ?, "
                    + "year_of_study = ?, gender = ?, address = ? WHERE id = ?";

    private static final String DELETE_SQL = "DELETE FROM students WHERE id = ?";

    private static final String SELECT_ALL_SQL =
            "SELECT id, roll_number, full_name, email, phone, course, year_of_study, gender, address, created_at "
                    + "FROM students ORDER BY id DESC";

    private static final String SEARCH_SQL =
            "SELECT id, roll_number, full_name, email, phone, course, year_of_study, gender, address, created_at "
                    + "FROM students WHERE CAST(id AS CHAR) LIKE ? OR roll_number LIKE ? OR full_name LIKE ? "
                    + "OR email LIKE ? OR course LIKE ? OR phone LIKE ? OR address LIKE ? "
                    + "ORDER BY id DESC";

    private static final String SELECT_BY_ID_SQL =
            "SELECT id, roll_number, full_name, email, phone, course, year_of_study, gender, address, created_at "
                    + "FROM students WHERE id = ?";

    public Student insert(Student student) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            bindStudent(statement, student);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    student.setId(keys.getInt(1));
                }
            }
            return student;
        }
    }

    public boolean update(Student student) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
            bindStudent(statement, student);
            statement.setInt(9, student.getId());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    public List<Student> findAll() throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            return mapStudents(resultSet);
        }
    }

    public List<Student> search(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }
        String like = "%" + keyword.trim() + "%";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SEARCH_SQL)) {
            statement.setString(1, like);
            statement.setString(2, like);
            statement.setString(3, like);
            statement.setString(4, like);
            statement.setString(5, like);
            statement.setString(6, like);
            statement.setString(7, like);
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapStudents(resultSet);
            }
        }
    }

    public Optional<Student> findById(int id) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID_SQL)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapStudent(resultSet));
                }
                return Optional.empty();
            }
        }
    }

    private void bindStudent(PreparedStatement statement, Student student) throws SQLException {
        statement.setString(1, student.getRollNumber());
        statement.setString(2, student.getFullName());
        statement.setString(3, student.getEmail());
        statement.setString(4, student.getPhone());
        statement.setString(5, student.getCourse());
        statement.setInt(6, student.getYearOfStudy());
        statement.setString(7, student.getGender());
        statement.setString(8, student.getAddress());
    }

    private List<Student> mapStudents(ResultSet resultSet) throws SQLException {
        List<Student> students = new ArrayList<>();
        while (resultSet.next()) {
            students.add(mapStudent(resultSet));
        }
        return students;
    }

    private Student mapStudent(ResultSet resultSet) throws SQLException {
        Student student = new Student();
        student.setId(resultSet.getInt("id"));
        student.setRollNumber(resultSet.getString("roll_number"));
        student.setFullName(resultSet.getString("full_name"));
        student.setEmail(resultSet.getString("email"));
        student.setPhone(resultSet.getString("phone"));
        student.setCourse(resultSet.getString("course"));
        student.setYearOfStudy(resultSet.getInt("year_of_study"));
        student.setGender(resultSet.getString("gender"));
        student.setAddress(resultSet.getString("address"));
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            student.setCreatedAt(createdAt.toLocalDateTime());
        }
        return student;
    }
}
