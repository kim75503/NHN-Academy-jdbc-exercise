package com.nhnacademy.jdbc.student.repository.impl;

import com.nhnacademy.jdbc.student.domain.Student;
import com.nhnacademy.jdbc.student.repository.StudentRepository;
import lombok.extern.slf4j.Slf4j;
import java.sql.*;
import java.util.Optional;

@Slf4j
public class StudentRepositoryImpl implements StudentRepository {

    @Override
    public int save(Connection connection, Student student){
        //todo#2 학생등록

        String sql = String.format(
                "insert into jdbc_students(id, name, gender, age) values ('%s', '%s', '%s', '%d')"
                ,student.getId()
                ,student.getName()
                ,student.getGender()
                ,student.getAge());

        try(Statement statement = connection.createStatement()){
            return statement.executeUpdate(sql);
        }catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Student> findById(Connection connection,String id){
        //todo#3 학생조회
        String sql = String.format(
                "select id, name, gender, age, created_at from jdbc_students where id = '%s'", id);

        try(Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(sql)){
            if(rs.next()){
                return Optional.of(
                        new Student(rs.getString("id"),
                                rs.getString("name"),
                                Student.GENDER.valueOf(rs.getString("gender")),
                                rs.getInt("age"),
                                rs.getTimestamp("created_at").toLocalDateTime())
                );
            }
        }catch (SQLException e){
            throw new RuntimeException(e);
        }
        return Optional.empty();
    }

    @Override
    public int update(Connection connection,Student student){
        //todo#4 학생수정
        String sql = String.format("update jdbc_students set name= '%s', gender= '%s', age=%d where id ='%s'"
                , student.getName()
                ,student.getGender()
                ,student.getAge()
                , student.getId());
        try (Statement stmt = connection.createStatement()) {
            return stmt.executeUpdate(sql);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int deleteById(Connection connection,String id){
        //todo#5 학생삭제
        String sql = String.format("delete from jdbc_students where id='%s'", id);
        try(Statement statement = connection.createStatement();
        ){
            int result = statement.executeUpdate(sql);
            log.debug("result:{}", result);
            return result;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}