package servlet.admin;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import entity.User;
import service.ServiceException;
import service.UserService;
import service.impl.UserServiceImpl;
import util.Constants;
import util.Page;
import util.PageUtil;

public class AdminUserServlet extends HttpServlet {
    private final UserService userService = new UserServiceImpl();

    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doPost(req, resp);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        try {
            if ("toggle".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                String status = req.getParameter("status");
                userService.updateStatus(id, status);
                resp.sendRedirect(req.getContextPath() + "/admin/user?action=list");
                return;
            }
            if ("resetPwd".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                userService.resetPassword(id, "123456");
                resp.sendRedirect(req.getContextPath() + "/admin/user?action=list&reset=1");
                return;
            }

            handleList(req, resp);
        } catch (ServiceException se) {
            req.setAttribute("msg", se.getMessage());
            try {
                handleList(req, resp);
            } catch (Exception e) {
                throw new ServletException(e);
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void handleList(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String keyword = req.getParameter("keyword");
        String role = req.getParameter("role");
        int pageNo = PageUtil.parsePageNo(req.getParameter("pageNo"));
        int pageSize = PageUtil.parsePageSize(req.getParameter("pageSize"), 10);
        Page<User> page = userService.listUsers(keyword, role, pageNo, pageSize);

        req.setAttribute("page", page);
        req.setAttribute("keyword", keyword);
        req.setAttribute("role", role);
        req.getRequestDispatcher("/WEB-INF/views/admin/user_manage.jsp").forward(req, resp);
    }
}
