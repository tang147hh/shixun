package dao;

import java.util.List;

import entity.User;

public interface UserDao {
    User findById(int id) throws Exception;

    User findByUsername(String username) throws Exception;

    User findByUsernameAndPassword(String username, String password) throws Exception;

    int insert(User user) throws Exception;

    int updateStatus(int id, String status) throws Exception;

    int resetPassword(int id, String newPassword) throws Exception;

    int count(String keyword, String role) throws Exception;

    List<User> list(String keyword, String role, int offset, int limit) throws Exception;
}

