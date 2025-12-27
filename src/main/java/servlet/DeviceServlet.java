package servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import entity.Device;
import service.DeviceService;
import service.impl.DeviceServiceImpl;
import util.Page;
import util.PageUtil;

public class DeviceServlet extends HttpServlet {
    private final DeviceService deviceService = new DeviceServiceImpl();

    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doPost(req, resp);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        try {
            if ("detail".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                Device d = deviceService.getDevice(id);
                req.setAttribute("device", d);
                req.getRequestDispatcher("/WEB-INF/views/user/device_detail.jsp").forward(req, resp);
                return;
            }

            String keyword = req.getParameter("keyword");
            String category = req.getParameter("category");
            String status = req.getParameter("status");
            int pageNo = PageUtil.parsePageNo(req.getParameter("pageNo"));
            int pageSize = PageUtil.parsePageSize(req.getParameter("pageSize"), 10);
            Page<Device> page = deviceService.listDevices(keyword, category, status, pageNo, pageSize);

            req.setAttribute("page", page);
            req.setAttribute("keyword", keyword);
            req.setAttribute("category", category);
            req.setAttribute("status", status);
            req.setAttribute("categories", deviceService.listCategories());
            req.getRequestDispatcher("/WEB-INF/views/user/device_list.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}

