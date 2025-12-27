package filter;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import entity.User;
import util.Constants;

public class AuthFilter implements Filter {

    public void init(FilterConfig filterConfig) throws ServletException {
    }

    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String ctx = req.getContextPath();
        String uri = req.getRequestURI();
        String path = uri.substring(ctx.length());

        // Allow static assets
        if (path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/img/")) {
            chain.doFilter(request, response);
            return;
        }

        // Allow public pages
        if ("/login.jsp".equals(path) || "/register.jsp".equals(path) || "/error.jsp".equals(path)) {
            chain.doFilter(request, response);
            return;
        }
        if ("/".equals(path) || "/index.jsp".equals(path)) {
            chain.doFilter(request, response);
            return;
        }

        // Allow auth actions
        if ("/user".equals(path)) {
            String action = req.getParameter("action");
            if ("login".equals(action) || "register".equals(action) || "logout".equals(action)) {
                chain.doFilter(request, response);
                return;
            }
        }

        HttpSession session = req.getSession(false);
        User loginUser = session == null ? null : (User) session.getAttribute(Constants.SESSION_USER);
        if (loginUser == null) {
            resp.sendRedirect(ctx + "/login.jsp");
            return;
        }

        // /admin/* only for admin
        if (path.startsWith("/admin")) {
            if (!Constants.ROLE_ADMIN.equals(loginUser.getRole())) {
                resp.sendRedirect(ctx + "/error.jsp?msg=NO_PERMISSION");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    public void destroy() {
    }
}
