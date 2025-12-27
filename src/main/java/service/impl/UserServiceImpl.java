package service.impl;

import dao.UserDao;
import dao.impl.UserDaoImpl;
import entity.User;
import service.ServiceException;
import service.UserService;
import util.Constants;
import util.Page;
import util.PageUtil;

public class UserServiceImpl implements UserService {
    private final UserDao userDao = new UserDaoImpl();

    public void register(String username, String password, String realName, String phone) throws Exception {
        if (username == null || username.trim().length() < 3) {
            throw new ServiceException("用户名至少 3 位");
        }
        if (password == null || password.trim().length() < 6) {
            throw new ServiceException("密码至少 6 位");
        }
        username = username.trim();
        User exists = userDao.findByUsername(username);
        if (exists != null) {
            throw new ServiceException("用户名已存在");
        }
        User u = new User();
        u.setUsername(username);
        u.setPassword(password.trim());
        u.setRole(Constants.ROLE_USER);
        u.setRealName(realName == null ? null : realName.trim());
        u.setPhone(phone == null ? null : phone.trim());
        u.setStatus(Constants.USER_STATUS_ACTIVE);
        userDao.insert(u);
    }

    public User login(String username, String password) throws Exception {
        if (username == null || password == null) throw new ServiceException("请输入用户名和密码");
        User u = userDao.findByUsernameAndPassword(username.trim(), password.trim());
        if (u == null) throw new ServiceException("用户名或密码错误");
        if (!Constants.USER_STATUS_ACTIVE.equals(u.getStatus())) throw new ServiceException("账号已被禁用");
        return u;
    }

    public Page<User> listUsers(String keyword, String role, int pageNo, int pageSize) throws Exception {
        pageNo = pageNo <= 0 ? 1 : pageNo;
        pageSize = pageSize <= 0 ? 10 : pageSize;
        int total = userDao.count(keyword, role);
        int offset = PageUtil.calcOffset(pageNo, pageSize);
        return new Page<User>(pageNo, pageSize, total, userDao.list(keyword, role, offset, pageSize));
    }

    public void updateStatus(int id, String status) throws Exception {
        userDao.updateStatus(id, status);
    }

    public void resetPassword(int id, String newPassword) throws Exception {
        if (newPassword == null || newPassword.trim().length() < 6) throw new ServiceException("新密码至少 6 位");
        userDao.resetPassword(id, newPassword.trim());
    }
}
