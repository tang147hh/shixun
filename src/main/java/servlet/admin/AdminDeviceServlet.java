package servlet.admin;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import entity.Device;
import service.DeviceService;
import service.ServiceException;
import service.impl.DeviceServiceImpl;
import util.Page;
import util.PageUtil;

public class AdminDeviceServlet extends HttpServlet {
    private final DeviceService deviceService = new DeviceServiceImpl();

    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doPost(req, resp);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        try {
            if ("add".equals(action)) {
                handleAdd(req, resp);
                return;
            }
            if ("editPage".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                req.setAttribute("device", deviceService.getDevice(id));
                req.setAttribute("categories", deviceService.listCategories());
                req.getRequestDispatcher("/WEB-INF/views/admin/device_edit.jsp").forward(req, resp);
                return;
            }
            if ("update".equals(action)) {
                handleUpdate(req, resp);
                return;
            }
            if ("delete".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                deviceService.deleteDevice(id);
                resp.sendRedirect(req.getContextPath() + "/admin/device?action=list");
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
        req.getRequestDispatcher("/WEB-INF/views/admin/device_manage.jsp").forward(req, resp);
    }

    private void handleAdd(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        Device d = new Device();
        d.setName(req.getParameter("name"));
        d.setCategory(req.getParameter("category"));
        d.setModel(req.getParameter("model"));
        d.setLocation(req.getParameter("location"));
        d.setStatus(req.getParameter("status"));
        d.setDescription(req.getParameter("description"));
        deviceService.createDevice(d);
        resp.sendRedirect(req.getContextPath() + "/admin/device?action=list");
    }

    private void handleUpdate(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        Device d = new Device();
        d.setId(Integer.parseInt(req.getParameter("id")));
        d.setName(req.getParameter("name"));
        d.setCategory(req.getParameter("category"));
        d.setModel(req.getParameter("model"));
        d.setLocation(req.getParameter("location"));
        d.setStatus(req.getParameter("status"));
        d.setDescription(req.getParameter("description"));
        deviceService.updateDevice(d);
        resp.sendRedirect(req.getContextPath() + "/admin/device?action=list");
    }
}
