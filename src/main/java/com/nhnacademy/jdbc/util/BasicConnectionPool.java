package com.nhnacademy.jdbc.util;

import com.mysql.cj.jdbc.ConnectionImpl;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Collection;
import java.util.LinkedList;
import java.util.Queue;

public class BasicConnectionPool  {
    private final String jdbcUrl;
    private final String username;
    private final String password;
    private final int maximumPoolSize;
    private final Queue<Connection> connections;

    public BasicConnectionPool(String driverClassName, String jdbcUrl, String username, String password, int maximumPoolSize) throws SQLException {

        this.jdbcUrl = jdbcUrl;
        this.username = username;
        this.password = password;
        this.maximumPoolSize = maximumPoolSize;
        connections = new LinkedList<>();

        checkDriver(driverClassName);
        initialize();
    }

    private void checkDriver(String driverClassName){
        //todo#1 driverClassName에 해당하는 class가 존재하는지 check합니다.
        //존재하지 않는다면 RuntimeException 예외처리.
        try{
            Class.forName(driverClassName);
        }catch (ClassNotFoundException e){
            throw new RuntimeException(e);
        }
    }

    private void initialize() throws SQLException {
        //todo#2 maximumPoolSize만큼 Connection 객체를 생성해서 Connection Pool에 등록합니다.
        for(int i = 0; i <maximumPoolSize; i++){
            Connection conn = DriverManager.getConnection(jdbcUrl, username,password);
            connections.add(conn);
        }
    }

    public Connection getConnection() throws InterruptedException {
        synchronized (connections) {
            while (connections.isEmpty()) {
                connections.wait();
            }
            return connections.poll();
        }
    }
    public void releaseConnection(Connection connection) throws SQLException {
        //todo#4 작업을 완료한 Connection 객체를 Connection Pool에 반납 합니다.
        if(connection == null) return;

        synchronized (connections){
            if(!connection.isClosed()){
                connections.offer(connection);
                connections.notifyAll();
            }
        }

    }

    public int getUsedConnectionSize(){
        //todo#5 현재 사용중인 Connection 객체 수를 반환합니다.
        return maximumPoolSize - connections.size();
    }

    public void destroy() throws SQLException {
        synchronized (connections) {
            for (Connection conn : connections) {
                if (conn != null && !conn.isClosed()) {
                    conn.close();
                }
            }
            connections.clear();
        }
}
}
