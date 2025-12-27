package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import dao.UsageRecordDao;
import entity.UsageRecord;
import util.DBUtil;

public class UsageRecordDaoImpl implements UsageRecordDao {

    private UsageRecord map(ResultSet rs) throws Exception {
        UsageRecord ur = new UsageRecord();
        ur.setId(rs.getInt("id"));
        ur.setReservationId(rs.getInt("reservation_id"));
        Timestamp cin = rs.getTimestamp("checkin_time");
        Timestamp cout = rs.getTimestamp("checkout_time");
        if (cin != null) ur.setCheckinTime(new Date(cin.getTime()));
        if (cout != null) ur.setCheckoutTime(new Date(cout.getTime()));
        ur.setConditionNote(rs.getString("condition_note"));

        try { ur.setDeviceId(rs.getInt("device_id")); } catch (Exception ignored) {}
        try { ur.setDeviceName(rs.getString("device_name")); } catch (Exception ignored) {}
        try { ur.setUserId(rs.getInt("user_id")); } catch (Exception ignored) {}
        try { ur.setUserRealName(rs.getString("user_real_name")); } catch (Exception ignored) {}
        try {
            Timestamp st = rs.getTimestamp("start_time");
            if (st != null) ur.setStartTime(new Date(st.getTime()));
        } catch (Exception ignored) {}
        try {
            Timestamp et = rs.getTimestamp("end_time");
            if (et != null) ur.setEndTime(new Date(et.getTime()));
        } catch (Exception ignored) {}
        try { ur.setReservationStatus(rs.getString("reservation_status")); } catch (Exception ignored) {}
        return ur;
    }

    public UsageRecord findByReservationId(int reservationId) throws Exception {
        String sql = "SELECT * FROM usage_record WHERE reservation_id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    public int insertCheckin(int reservationId, Date checkinTime) throws Exception {
        String sql = "INSERT INTO usage_record(reservation_id, checkin_time) VALUES(?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            ps.setTimestamp(2, new Timestamp(checkinTime.getTime()));
            return ps.executeUpdate();
        }
    }

    public int updateCheckout(int reservationId, Date checkoutTime, String conditionNote) throws Exception {
        String sql = "UPDATE usage_record SET checkout_time=?, condition_note=? WHERE reservation_id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, new Timestamp(checkoutTime.getTime()));
            ps.setString(2, conditionNote);
            ps.setInt(3, reservationId);
            return ps.executeUpdate();
        }
    }

    public int countForUser(int userId) throws Exception {
        String sql = "SELECT COUNT(*) " +
                "FROM usage_record ur " +
                "JOIN reservation r ON ur.reservation_id=r.id " +
                "WHERE r.user_id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public List<UsageRecord> listForUser(int userId, int offset, int limit) throws Exception {
        String sql = "SELECT ur.*, r.device_id AS device_id, d.name AS device_name, r.user_id AS user_id, u.real_name AS user_real_name, " +
                "r.start_time AS start_time, r.end_time AS end_time, r.status AS reservation_status " +
                "FROM usage_record ur " +
                "JOIN reservation r ON ur.reservation_id=r.id " +
                "JOIN device d ON r.device_id=d.id " +
                "JOIN user u ON r.user_id=u.id " +
                "WHERE r.user_id=? " +
                "ORDER BY ur.id DESC LIMIT ? OFFSET ?";

        List<UsageRecord> list = new ArrayList<UsageRecord>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public int countForAdmin() throws Exception {
        String sql = "SELECT COUNT(*) FROM usage_record";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public List<UsageRecord> listForAdmin(int offset, int limit) throws Exception {
        String sql = "SELECT ur.*, r.device_id AS device_id, d.name AS device_name, r.user_id AS user_id, u.real_name AS user_real_name, " +
                "r.start_time AS start_time, r.end_time AS end_time, r.status AS reservation_status " +
                "FROM usage_record ur " +
                "JOIN reservation r ON ur.reservation_id=r.id " +
                "JOIN device d ON r.device_id=d.id " +
                "JOIN user u ON r.user_id=u.id " +
                "ORDER BY ur.id DESC LIMIT ? OFFSET ?";

        List<UsageRecord> list = new ArrayList<UsageRecord>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }
}

