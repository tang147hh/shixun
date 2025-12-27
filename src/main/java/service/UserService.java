package service;

import util.Page;
import entity.User;

public interface UserService {
    void register(String username, String password, String realName, String phone) throws Exception;

    User login(String username, String password) throws Exception;

    Page<User> listUsers(String keyword, String role, int pageNo, int pageSize) throws Exception;

    void updateStatus(int id, String status) throws Exception;

    void resetPassword(int id, String newPassword) throws Exception;
}

