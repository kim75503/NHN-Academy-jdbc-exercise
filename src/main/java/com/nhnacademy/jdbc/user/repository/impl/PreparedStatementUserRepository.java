package com.nhnacademy.jdbc.user.repository.impl;

import com.nhnacademy.jdbc.user.domain.User;
import com.nhnacademy.jdbc.user.repository.UserRepository;
import com.nhnacademy.jdbc.util.DbUtils;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.Optional;

@Slf4j
public class PreparedStatementUserRepository implements UserRepository {
    @Override
    public Optional<User> findByUserIdAndUserPassword(String userId, String userPassword) {
        //todo#11 아이디, 비밀번호가 일치하는 User 조회
        String sql = "select user_id, user_name, user_password from jdbc_users where user_id= ? and user_password= ? ";
        log.debug("sql:{}",sql);
        try(Connection connection = DbUtils.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, userId);
            ps.setString(2, userPassword);

            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()){
                    return Optional.of(
                        new User(rs.getString("user_id"),rs.getString("user_name"),rs.getString("user_password"))
                    );
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<User> findById(String userId) {
        //#todo#2-아이디로 User 조회
        String sql = "select user_id, user_name, user_password from jdbc_users where user_id=? ";
        log.debug("sql:{}",sql);
        try(Connection connection = DbUtils.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql)
        ) {
            ps.setString(1, userId);

            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    return Optional.of(
                            new User(rs.getString("user_id"),rs.getString("user_name"),rs.getString("user_password"))
                    );
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public int save(User user) {
        //todo#13- User 저장
        String sql = "insert into jdbc_users(user_id, user_name, user_password)values (?, ?, ?)";


        try(Connection connection = DbUtils.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql)){

            ps.setString(1, user.getUserId());
            ps.setString(2, user.getUserName());
            ps.setString(3, user.getUserPassword());


                int result = ps.executeUpdate();
                log.debug("save-result:{}", result);
                return result;

        }catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public int updateUserPasswordByUserId(String userId, String userPassword) {
        //todo#14-User 비밀번호 변경
        String sql = "update jdbc_users set user_password= ? where user_id= ? ";

        try(Connection connection = DbUtils.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql)){

            ps.setString(1, userPassword);
            ps.setString(2, userId);

            int result = ps.executeUpdate();
            log.debug("save-result:{}", result);
            return result;
        }catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public int deleteByUserId(String userId) {
        //todo#15 - User 삭제
        String sql = "delete from jdbc_users where user_id= ? ";


        try(Connection connection = DbUtils.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql)){

            ps.setString(1, userId);

            int result = ps.executeUpdate();
            log.debug("save-result:{}", result);
            return result;
        }catch (SQLException e){
            throw new RuntimeException(e);
        }
    }
}
