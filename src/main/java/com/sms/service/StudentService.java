package com.sms.service;

import com.sms.dao.StudentDAO;
import com.sms.model.Student;

import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Business rules and validation for student records.
 */
public class StudentService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9]{10}$");

    private final StudentDAO studentDAO;

    public StudentService(StudentDAO studentDAO) {
        this.studentDAO = studentDAO;
    }

    public Student addStudent(Student student) throws SQLException {
        validate(student);
        return studentDAO.insert(student);
    }

    public boolean updateStudent(Student student) throws SQLException {
        if (student == null || student.getId() <= 0) {
            throw new IllegalArgumentException("Select a student before updating.");
        }
        validate(student);
        return studentDAO.update(student);
    }

    public boolean deleteStudent(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Select a student before deleting.");
        }
        return studentDAO.delete(id);
    }

    public List<Student> getAllStudents() throws SQLException {
        return studentDAO.findAll();
    }

    public List<Student> searchStudents(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return studentDAO.findAll();
        }
        return studentDAO.search(keyword);
    }

    private void validate(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student information cannot be null.");
        }
        requireText(student.getRollNumber(), "Roll number");
        requireText(student.getFullName(), "Full name");
        requireText(student.getEmail(), "Email");
        requireText(student.getPhone(), "Phone");
        requireText(student.getCourse(), "Course");
        requireText(student.getGender(), "Gender");
        requireText(student.getAddress(), "Address");

        if (!EMAIL_PATTERN.matcher(student.getEmail().trim()).matches()) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        if (!PHONE_PATTERN.matcher(student.getPhone().trim()).matches()) {
            throw new IllegalArgumentException("Phone number must be 10 digits.");
        }
        if (student.getYearOfStudy() < 1 || student.getYearOfStudy() > 5) {
            throw new IllegalArgumentException("Year of study must be between 1 and 5.");
        }

        student.setRollNumber(student.getRollNumber().trim().toUpperCase());
        student.setFullName(student.getFullName().trim());
        student.setEmail(student.getEmail().trim().toLowerCase());
        student.setPhone(student.getPhone().trim());
        student.setCourse(student.getCourse().trim());
        student.setGender(student.getGender().trim());
        student.setAddress(student.getAddress().trim());
    }

    private void requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
    }
}
