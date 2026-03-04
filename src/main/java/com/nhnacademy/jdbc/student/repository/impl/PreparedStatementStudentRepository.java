package com.nhnacademy.jdbc.student.repository.impl;

import com.nhnacademy.jdbc.student.domain.Student;
import com.nhnacademy.jdbc.student.repository.StudentRepository;
import com.nhnacademy.jdbc.util.DbUtils;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.Optional;

@Slf4j
public class PreparedStatementStudentRepository implements StudentRepository {
    @Override
    public int save(Student student) {
        String sql = "INSERT INTO jdbc_students(id, name, gender, age) VALUES (?, ?, ?, ?)";

        try (Connection conn = DbUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, student.getId());
            ps.setString(2, student.getName());
            ps.setString(3, student.getGender().name());
            ps.setInt(4, student.getAge());

            int result = ps.executeUpdate();
            log.debug("save-result:{}", result);
            return result;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Student> findById(String id) {
        String sql = "SELECT id, name, gender, age, created_at FROM jdbc_students WHERE id = ?";

        try (Connection conn = DbUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Student(
                            rs.getString("id"),
                            rs.getString("name"),
                            Student.GENDER.valueOf(rs.getString("gender")),
                            rs.getInt("age"),
                            rs.getTimestamp("created_at").toLocalDateTime()
                    ));
                }
            }
            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int update(Student student) {
        String sql = "UPDATE jdbc_students SET name = ?, gender = ?, age = ? WHERE id = ?";

        try (Connection conn = DbUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, student.getName());
            ps.setString(2, student.getGender().name());
            ps.setInt(3, student.getAge());
            ps.setString(4, student.getId());

            return ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int deleteById(String id) {
        String sql = "DELETE FROM jdbc_students WHERE id = ?";

        try (Connection conn = DbUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);

            int result = ps.executeUpdate();
            log.debug("result:{}", result);
            return result;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

}