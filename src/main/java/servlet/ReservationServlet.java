package servlet;

import java.io.IOException;
import java.util.Date;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import entity.User;
import entity.Reservation;
import entity.UsageRecord;
import service.DeviceService;
import service.ReservationService;
import service.ServiceException;
import service.UsageService;
import service.impl.DeviceServiceImpl;
import service.impl.ReservationServiceImpl;
import service.impl.UsageServiceImpl;
import util.Constants;
import util.DateTimeUtil;
import util.Page;
import util.PageUtil;

public class ReservationServlet extends HttpServlet {
    private final ReservationService reservationService = new ReservationServiceImpl();
    private final DeviceService deviceService = new DeviceServiceImpl();
    private final UsageService usageService = new UsageServiceImpl();

    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doPost(req, resp);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "";

        try {
            if ("createPage".equals(action)) {
                int deviceId = Integer.parseInt(req.getParameter("deviceId"));
                req.setAttribute("device", deviceService.getDevice(deviceId));
                req.getRequestDispatcher("/WEB-INF/views/user/reservation_create.jsp").forward(req, resp);
                return;
            }

            if ("create".equals(action)) {
                handleCreate(req, resp);
                return;
            }

            if ("cancel".equals(action)) {
                handleCancel(req, resp);
                return;
            }

            if ("checkout".equals(action)) {
                handleCheckout(req, resp);
                return;
            }

            if ("myUsage".equals(action)) {
                handleMyUsage(req, resp);
                return;
            }

            handleMyReservations(req, resp);
        } catch (ServiceException se) {
            req.setAttribute("msg", se.getMessage());
            if ("create".equals(action)) {
                try {
                    String deviceId = req.getParameter("deviceId");
                    if (deviceId != null) req.setAttribute("device", deviceService.getDevice(Integer.parseInt(deviceId)));
                    req.getRequestDispatcher("/WEB-INF/views/user/reservation_create.jsp").forward(req, resp);
                } catch (Exception e) {
                    throw new ServletException(e);
                }
            } else {
                try {
                    handleMyReservations(req, resp);
                } catch (Exception e) {
                    throw new ServletException(e);
                }
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private int getLoginUserId(HttpServletRequest req) {
        User u = (User) req.getSession().getAttribute(Constants.SESSION_USER);
        return u.getId();
    }

    private void handleCreate(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        int userId = getLoginUserId(req);
        int deviceId = Integer.parseInt(req.getParameter("deviceId"));
        String date = req.getParameter("date");
        String start = req.getParameter("startTime");
        String end = req.getParameter("endTime");
        String purpose = req.getParameter("purpose");

        Date startTime = DateTimeUtil.parseDateTime(date, start);
        Date endTime = DateTimeUtil.parseDateTime(date, end);
        reservationService.createReservation(userId, deviceId, startTime, endTime, purpose);
        resp.sendRedirect(req.getContextPath() + "/reservation?action=myList");
    }

    private void handleCancel(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        int userId = getLoginUserId(req);
        int id = Integer.parseInt(req.getParameter("id"));
        reservationService.cancelReservation(userId, id);
        resp.sendRedirect(req.getContextPath() + "/reservation?action=myList");
    }

    private void handleCheckout(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        int userId = getLoginUserId(req);
        int id = Integer.parseInt(req.getParameter("id"));
        String note = req.getParameter("conditionNote");
        reservationService.checkoutByUser(userId, id, note);
        resp.sendRedirect(req.getContextPath() + "/reservation?action=myList");
    }

    private void handleMyReservations(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        int userId = getLoginUserId(req);
        String status = req.getParameter("status");
        int pageNo = PageUtil.parsePageNo(req.getParameter("pageNo"));
        int pageSize = PageUtil.parsePageSize(req.getParameter("pageSize"), 10);
        Page<Reservation> page = reservationService.listMyReservations(userId, status, pageNo, pageSize);
        req.setAttribute("page", page);
        req.setAttribute("status", status);
        req.getRequestDispatcher("/WEB-INF/views/user/my_reservations.jsp").forward(req, resp);
    }

    private void handleMyUsage(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        int userId = getLoginUserId(req);
        int pageNo = PageUtil.parsePageNo(req.getParameter("pageNo"));
        int pageSize = PageUtil.parsePageSize(req.getParameter("pageSize"), 10);
        Page<UsageRecord> page = usageService.listMyUsage(userId, pageNo, pageSize);
        req.setAttribute("page", page);
        req.getRequestDispatcher("/WEB-INF/views/user/my_usage.jsp").forward(req, resp);
    }
}
