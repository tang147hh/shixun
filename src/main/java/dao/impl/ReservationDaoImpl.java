package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import dao.ReservationDao;
import entity.Reservation;
import util.DBUtil;

public class ReservationDaoImpl implements ReservationDao {

    private Reservation map(ResultSet rs) throws Exception {
        Reservation r = new Reservation();
        r.setId(rs.getInt("id"));
        r.setUserId(rs.getInt("user_id"));
        r.setDeviceId(rs.getInt("device_id"));
        Timestamp st = rs.getTimestamp("start_time");
        Timestamp et = rs.getTimestamp("end_time");
        Timestamp at = rs.getTimestamp("apply_time");
        if (st != null) r.setStartTime(new Date(st.getTime()));
        if (et != null) r.setEndTime(new Date(et.getTime()));
        if (at != null) r.setApplyTime(new Date(at.getTime()));
        r.setPurpose(rs.getString("purpose"));
        r.setStatus(rs.getString("status"));

        try { r.setUsername(rs.getString("username")); } catch (Exception ignored) {}
        try { r.setUserRealName(rs.getString("user_real_name")); } catch (Exception ignored) {}
        try { r.setDeviceName(rs.getString("device_name")); } catch (Exception ignored) {}
        try { r.setDeviceCategory(rs.getString("device_category")); } catch (Exception ignored) {}
        try { r.setApproveResult(rs.getString("approve_result")); } catch (Exception ignored) {}
        try { r.setApproveComment(rs.getString("approve_comment")); } catch (Exception ignored) {}
        try { r.setApproveAdminName(rs.getString("approve_admin_name")); } catch (Exception ignored) {}
        try {
            Timestamp apt = rs.getTimestamp("approve_time");
            if (apt != null) r.setApproveTime(new Date(apt.getTime()));
        } catch (Exception ignored) {}
        return r;
    }

    public Reservation findById(int id) throws Exception {
        String sql = "SELECT * FROM reservation WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    public Reservation findByIdWithJoin(int id) throws Exception {
        String sql = "SELECT r.*, u.username AS username, u.real_name AS user_real_name, " +
                "d.name AS device_name, d.category AS device_category, " +
                "a.result AS approve_result, a.comment AS approve_comment, a.approve_time AS approve_time, au.real_name AS approve_admin_name " +
                "FROM reservation r " +
                "LEFT JOIN user u ON r.user_id=u.id " +
                "LEFT JOIN device d ON r.device_id=d.id " +
                "LEFT JOIN approval a ON a.reservation_id=r.id " +
                "LEFT JOIN user au ON a.admin_id=au.id " +
                "WHERE r.id=? ORDER BY a.id DESC LIMIT 1";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    public int insert(Reservation reservation) throws Exception {
        String sql = "INSERT INTO reservation(user_id, device_id, start_time, end_time, purpose, status, apply_time) VALUES(?,?,?,?,?,?,NOW())";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, reservation.getUserId());
            ps.setInt(2, reservation.getDeviceId());
            ps.setTimestamp(3, new Timestamp(reservation.getStartTime().getTime()));
            ps.setTimestamp(4, new Timestamp(reservation.getEndTime().getTime()));
            ps.setString(5, reservation.getPurpose());
            ps.setString(6, reservation.getStatus());
            int rows = ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) reservation.setId(keys.getInt(1));
            }
            return rows;
        }
    }

    public boolean hasTimeConflict(int deviceId, Date startTime, Date endTime, Integer excludeReservationId) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("SELECT COUNT(*) FROM reservation ");
        sb.append("WHERE device_id=? ");
        sb.append("AND status NOT IN ('REJECTED','CANCELED') ");
        sb.append("AND start_time < ? AND end_time > ? ");
        if (excludeReservationId != null) sb.append("AND id<>? ");

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            int idx = 1;
            ps.setInt(idx++, deviceId);
            ps.setTimestamp(idx++, new Timestamp(endTime.getTime()));
            ps.setTimestamp(idx++, new Timestamp(startTime.getTime()));
            if (excludeReservationId != null) ps.setInt(idx, excludeReservationId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public int updateStatus(int id, String status) throws Exception {
        String sql = "UPDATE reservation SET status=? WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate();
        }
    }

    public int countForUser(int userId, String status) throws Exception {
        StringBuilder sb = new StringBuilder("SELECT COUNT(*) FROM reservation WHERE user_id=? ");
        List<Object> params = new ArrayList<Object>();
        params.add(userId);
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

    public List<Reservation> listForUser(int userId, String status, int offset, int limit) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("SELECT r.*, d.name AS device_name, d.category AS device_category, ");
        sb.append("a.result AS approve_result, a.comment AS approve_comment, a.approve_time AS approve_time, au.real_name AS approve_admin_name ");
        sb.append("FROM reservation r ");
        sb.append("LEFT JOIN device d ON r.device_id=d.id ");
        sb.append("LEFT JOIN approval a ON a.reservation_id=r.id ");
        sb.append("LEFT JOIN user au ON a.admin_id=au.id ");
        sb.append("WHERE r.user_id=? ");
        List<Object> params = new ArrayList<Object>();
        params.add(userId);
        if (status != null && status.trim().length() > 0) {
            sb.append("AND r.status=? ");
            params.add(status.trim());
        }
        sb.append("ORDER BY r.id DESC LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);

        List<Reservation> list = new ArrayList<Reservation>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public int countForAdmin(String status) throws Exception {
        StringBuilder sb = new StringBuilder("SELECT COUNT(*) FROM reservation WHERE 1=1 ");
        List<Object> params = new ArrayList<Object>();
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

    public List<Reservation> listForAdmin(String status, int offset, int limit) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("SELECT r.*, u.username AS username, u.real_name AS user_real_name, ");
        sb.append("d.name AS device_name, d.category AS device_category, ");
        sb.append("a.result AS approve_result, a.comment AS approve_comment, a.approve_time AS approve_time, au.real_name AS approve_admin_name ");
        sb.append("FROM reservation r ");
        sb.append("LEFT JOIN user u ON r.user_id=u.id ");
        sb.append("LEFT JOIN device d ON r.device_id=d.id ");
        sb.append("LEFT JOIN approval a ON a.reservation_id=r.id ");
        sb.append("LEFT JOIN user au ON a.admin_id=au.id ");
        sb.append("WHERE 1=1 ");
        List<Object> params = new ArrayList<Object>();
        if (status != null && status.trim().length() > 0) {
            sb.append("AND r.status=? ");
            params.add(status.trim());
        }
        sb.append("ORDER BY r.id DESC LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);

        List<Reservation> list = new ArrayList<Reservation>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }
}

