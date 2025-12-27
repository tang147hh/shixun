package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Date;

import dao.ApprovalDao;
import entity.Approval;
import util.DBUtil;

public class ApprovalDaoImpl implements ApprovalDao {

    private Approval map(ResultSet rs) throws Exception {
        Approval a = new Approval();
        a.setId(rs.getInt("id"));
        a.setReservationId(rs.getInt("reservation_id"));
        a.setAdminId(rs.getInt("admin_id"));
        a.setResult(rs.getString("result"));
        a.setComment(rs.getString("comment"));
        java.sql.Timestamp ts = rs.getTimestamp("approve_time");
        if (ts != null) a.setApproveTime(new Date(ts.getTime()));
        try {
            a.setAdminName(rs.getString("admin_name"));
        } catch (Exception ignored) {
        }
        return a;
    }

    public Approval findByReservationId(int reservationId) throws Exception {
        String sql = "SELECT a.*, u.real_name AS admin_name " +
                "FROM approval a LEFT JOIN user u ON a.admin_id=u.id " +
                "WHERE a.reservation_id=? ORDER BY a.id DESC LIMIT 1";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    public int insert(Approval approval) throws Exception {
        String sql = "INSERT INTO approval(reservation_id, admin_id, result, comment, approve_time) VALUES(?,?,?,?,NOW())";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, approval.getReservationId());
            ps.setInt(2, approval.getAdminId());
            ps.setString(3, approval.getResult());
            ps.setString(4, approval.getComment());
            return ps.executeUpdate();
        }
    }
}

