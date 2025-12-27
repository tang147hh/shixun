package servlet.admin;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import entity.Reservation;
import entity.UsageRecord;
import entity.User;
import service.ReservationService;
import service.ServiceException;
import service.UsageService;
import service.impl.ReservationServiceImpl;
import service.impl.UsageServiceImpl;
import util.Constants;
import util.Page;
import util.PageUtil;

public class AdminUsageServlet extends HttpServlet {
    private final ReservationService reservationService = new ReservationServiceImpl();
    private final UsageService usageService = new UsageServiceImpl();

    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doPost(req, resp);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        try {
            if ("checkin".equals(action)) {
                int reservationId = Integer.parseInt(req.getParameter("reservationId"));
                User admin = (User) req.getSession().getAttribute(Constants.SESSION_USER);
                reservationService.checkin(admin.getId(), reservationId);
                resp.sendRedirect(req.getContextPath() + "/admin/usage?action=list&resStatus=" + Constants.RES_STATUS_IN_USE);
                return;
            }
            if ("checkout".equals(action)) {
                int reservationId = Integer.parseInt(req.getParameter("reservationId"));
                String note = req.getParameter("conditionNote");
                User admin = (User) req.getSession().getAttribute(Constants.SESSION_USER);
                reservationService.checkout(admin.getId(), reservationId, note);
                resp.sendRedirect(req.getContextPath() + "/admin/usage?action=list&resStatus=" + Constants.RES_STATUS_FINISHED);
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
        String resStatus = req.getParameter("resStatus");
        if (resStatus == null || resStatus.trim().length() == 0) resStatus = Constants.RES_STATUS_APPROVED;

        int pageNo = PageUtil.parsePageNo(req.getParameter("pageNo"));
        int pageSize = PageUtil.parsePageSize(req.getParameter("pageSize"), 10);

        Page<Reservation> reservationPage = reservationService.listReservationsForAdmin(resStatus, pageNo, pageSize);
        req.setAttribute("reservationPage", reservationPage);
        req.setAttribute("resStatus", resStatus);

        int usagePageNo = PageUtil.parsePageNo(req.getParameter("usagePageNo"));
        Page<UsageRecord> usagePage = usageService.listAllUsage(usagePageNo, 10);
        req.setAttribute("usagePage", usagePage);

        req.getRequestDispatcher("/WEB-INF/views/admin/usage_manage.jsp").forward(req, resp);
    }
}
