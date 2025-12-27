package servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import entity.User;
import service.ServiceException;
import service.UserService;
import service.impl.UserServiceImpl;
import util.Constants;

public class UserServlet extends HttpServlet {
    private final UserService userService = new UserServiceImpl();

    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doPost(req, resp);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "";

        try {
            if ("login".equals(action)) {
                handleLogin(req, resp);
                return;
            }
            if ("register".equals(action)) {
                handleRegister(req, resp);
                return;
            }
            if ("logout".equals(action)) {
                handleLogout(req, resp);
                return;
            }

            resp.sendRedirect(req.getContextPath() + "/index.jsp");
        } catch (ServiceException se) {
            req.setAttribute("msg", se.getMessage());
            if ("register".equals(action)) {
                req.getRequestDispatcher("/register.jsp").forward(req, resp);
            } else {
                req.getRequestDispatcher("/login.jsp").forward(req, resp);
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        User u = userService.login(username, password);

        HttpSession session = req.getSession();
        session.setAttribute(Constants.SESSION_USER, u);

        if (Constants.ROLE_ADMIN.equals(u.getRole())) {
            resp.sendRedirect(req.getContextPath() + "/admin/reservation?action=list&status=PENDING");
        } else {
            resp.sendRedirect(req.getContextPath() + "/device?action=list");
        }
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String realName = req.getParameter("realName");
        String phone = req.getParameter("phone");
        userService.register(username, password, realName, phone);
        resp.sendRedirect(req.getContextPath() + "/login.jsp?registered=1");
    }

    private void handleLogout(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        HttpSession session = req.getSession(false);
        if (session != null) session.invalidate();
        resp.sendRedirect(req.getContextPath() + "/login.jsp");
    }
}

