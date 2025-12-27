package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import dao.DeviceDao;
import entity.Device;
import util.DBUtil;

public class DeviceDaoImpl implements DeviceDao {

    private Device map(ResultSet rs) throws Exception {
        Device d = new Device();
        d.setId(rs.getInt("id"));
        d.setName(rs.getString("name"));
        d.setCategory(rs.getString("category"));
        d.setModel(rs.getString("model"));
        d.setLocation(rs.getString("location"));
        d.setStatus(rs.getString("status"));
        d.setDescription(rs.getString("description"));
        return d;
    }

    public Device findById(int id) throws Exception {
        String sql = "SELECT * FROM device WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    public int insert(Device device) throws Exception {
        String sql = "INSERT INTO device(name,category,model,location,status,description) VALUES(?,?,?,?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, device.getName());
            ps.setString(2, device.getCategory());
            ps.setString(3, device.getModel());
            ps.setString(4, device.getLocation());
            ps.setString(5, device.getStatus());
            ps.setString(6, device.getDescription());
            return ps.executeUpdate();
        }
    }

    public int update(Device device) throws Exception {
        String sql = "UPDATE device SET name=?,category=?,model=?,location=?,status=?,description=? WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, device.getName());
            ps.setString(2, device.getCategory());
            ps.setString(3, device.getModel());
            ps.setString(4, device.getLocation());
            ps.setString(5, device.getStatus());
            ps.setString(6, device.getDescription());
            ps.setInt(7, device.getId());
            return ps.executeUpdate();
        }
    }

    public int deleteById(int id) throws Exception {
        String sql = "DELETE FROM device WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    public int count(String keyword, String category, String status) throws Exception {
        StringBuilder sb = new StringBuilder("SELECT COUNT(*) FROM device WHERE 1=1 ");
        List<Object> params = new ArrayList<Object>();
        if (keyword != null && keyword.trim().length() > 0) {
            sb.append("AND (name LIKE ? OR model LIKE ? OR location LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (category != null && category.trim().length() > 0) {
            sb.append("AND category=? ");
            params.add(category.trim());
        }
        if (status != null && status.trim().length() > 0) {
            sb.append("AND status=? ");
            params.add(status.trim());
        }

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public List<Device> list(String keyword, String category, String status, int offset, int limit) throws Exception {
        StringBuilder sb = new StringBuilder("SELECT * FROM device WHERE 1=1 ");
        List<Object> params = new ArrayList<Object>();
        if (keyword != null && keyword.trim().length() > 0) {
            sb.append("AND (name LIKE ? OR model LIKE ? OR location LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (category != null && category.trim().length() > 0) {
            sb.append("AND category=? ");
            params.add(category.trim());
        }
        if (status != null && status.trim().length() > 0) {
            sb.append("AND status=? ");
            params.add(status.trim());
        }
        sb.append("ORDER BY id DESC LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);

        List<Device> list = new ArrayList<Device>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<String> listCategories() throws Exception {
        String sql = "SELECT DISTINCT category FROM device ORDER BY category";
        List<String> list = new ArrayList<String>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(rs.getString(1));
        }
        return list;
    }
}

