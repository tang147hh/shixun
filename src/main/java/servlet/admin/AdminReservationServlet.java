package servlet.admin;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import entity.Reservation;
import entity.User;
import service.ReservationService;
import service.ServiceException;
import service.impl.ReservationServiceImpl;
import util.Constants;
import util.Page;
import util.PageUtil;

public class AdminReservationServlet extends HttpServlet {
    private final ReservationService reservationService = new ReservationServiceImpl();

    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doPost(req, resp);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        try {
            if ("detail".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                req.setAttribute("reservation", reservationService.getReservationDetail(id));
                req.getRequestDispatcher("/WEB-INF/views/admin/reservation_detail.jsp").forward(req, resp);
                return;
            }
            if ("approve".equals(action)) {
                handleApprove(req, resp);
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
        String status = req.getParameter("status");
        if (status == null || status.trim().length() == 0) status = Constants.RES_STATUS_PENDING;
        int pageNo = PageUtil.parsePageNo(req.getParameter("pageNo"));
        int pageSize = PageUtil.parsePageSize(req.getParameter("pageSize"), 10);
        Page<Reservation> page = reservationService.listReservationsForAdmin(status, pageNo, pageSize);

        req.setAttribute("page", page);
        req.setAttribute("status", status);
        req.getRequestDispatcher("/WEB-INF/views/admin/reservation_approve.jsp").forward(req, resp);
    }

    private void handleApprove(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        int reservationId = Integer.parseInt(req.getParameter("reservationId"));
        String result = req.getParameter("result"); // APPROVED / REJECTED
        String comment = req.getParameter("comment");
        User admin = (User) req.getSession().getAttribute(Constants.SESSION_USER);
        reservationService.approve(admin.getId(), reservationId, result, comment);
        resp.sendRedirect(req.getContextPath() + "/admin/reservation?action=list&status=" + Constants.RES_STATUS_PENDING);
    }
}
