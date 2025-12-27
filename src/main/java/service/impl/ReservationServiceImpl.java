package service.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Date;

import dao.ApprovalDao;
import dao.DeviceDao;
import dao.ReservationDao;
import dao.UsageRecordDao;
import dao.impl.ApprovalDaoImpl;
import dao.impl.DeviceDaoImpl;
import dao.impl.ReservationDaoImpl;
import dao.impl.UsageRecordDaoImpl;
import entity.Approval;
import entity.Device;
import entity.Reservation;
import entity.UsageRecord;
import service.ReservationService;
import service.ServiceException;
import util.Constants;
import util.DBUtil;
import util.Page;
import util.PageUtil;

public class ReservationServiceImpl implements ReservationService {
    private final ReservationDao reservationDao = new ReservationDaoImpl();
    private final DeviceDao deviceDao = new DeviceDaoImpl();
    private final ApprovalDao approvalDao = new ApprovalDaoImpl();
    private final UsageRecordDao usageDao = new UsageRecordDaoImpl();

    private void validateTime(Date startTime, Date endTime) {
        if (startTime == null || endTime == null) throw new ServiceException("请选择时间段");
        if (!endTime.after(startTime)) throw new ServiceException("结束时间必须晚于开始时间");
        long durationMs = endTime.getTime() - startTime.getTime();
        if (durationMs <= 0) throw new ServiceException("时间段不合法");
    }

    private int countActiveReservationsByUser(int userId) throws Exception {
        String sql = "SELECT COUNT(*) FROM reservation WHERE user_id=? AND status IN ('PENDING','APPROVED','IN_USE')";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void createReservation(int userId, int deviceId, Date startTime, Date endTime, String purpose) throws Exception {
        validateTime(startTime, endTime);

        Device device = deviceDao.findById(deviceId);
        if (device == null) throw new ServiceException("设备不存在");
        if (Constants.DEVICE_STATUS_MAINTENANCE.equals(device.getStatus()) || Constants.DEVICE_STATUS_SCRAPPED.equals(device.getStatus())) {
            throw new ServiceException("设备当前不可预约：" + device.getStatus());
        }

        int active = countActiveReservationsByUser(userId);
        if (active >= 3) throw new ServiceException("你当前未结束的预约已达上限（3 条）");

        boolean conflict = reservationDao.hasTimeConflict(deviceId, startTime, endTime, null);
        if (conflict) throw new ServiceException("该设备在该时间段已被预约（时间冲突）");

        Reservation r = new Reservation();
        r.setUserId(userId);
        r.setDeviceId(deviceId);
        r.setStartTime(startTime);
        r.setEndTime(endTime);
        r.setPurpose(purpose == null ? null : purpose.trim());
        r.setStatus(Constants.RES_STATUS_PENDING);
        reservationDao.insert(r);
    }

    public void cancelReservation(int userId, int reservationId) throws Exception {
        Reservation r = reservationDao.findById(reservationId);
        if (r == null) throw new ServiceException("预约不存在");
        if (r.getUserId() == null || r.getUserId() != userId) throw new ServiceException("无权操作该预约");
        if (!(Constants.RES_STATUS_PENDING.equals(r.getStatus()) || Constants.RES_STATUS_APPROVED.equals(r.getStatus()))) {
            throw new ServiceException("该状态不可取消：" + r.getStatus());
        }
        if (r.getStartTime() != null && r.getStartTime().getTime() <= System.currentTimeMillis()) {
            throw new ServiceException("已开始的预约不可取消");
        }

        reservationDao.updateStatus(reservationId, Constants.RES_STATUS_CANCELED);
        // Simplified: if device is RESERVED, restore to AVAILABLE
        try {
            Device d = deviceDao.findById(r.getDeviceId());
            if (d != null && Constants.DEVICE_STATUS_RESERVED.equals(d.getStatus())) {
                d.setStatus(Constants.DEVICE_STATUS_AVAILABLE);
                deviceDao.update(d);
            }
        } catch (Exception ignored) {
        }
    }

    public Page<Reservation> listMyReservations(int userId, String status, int pageNo, int pageSize) throws Exception {
        pageNo = pageNo <= 0 ? 1 : pageNo;
        pageSize = pageSize <= 0 ? 10 : pageSize;
        int total = reservationDao.countForUser(userId, status);
        int offset = PageUtil.calcOffset(pageNo, pageSize);
        return new Page<Reservation>(pageNo, pageSize, total, reservationDao.listForUser(userId, status, offset, pageSize));
    }

    public Page<Reservation> listReservationsForAdmin(String status, int pageNo, int pageSize) throws Exception {
        pageNo = pageNo <= 0 ? 1 : pageNo;
        pageSize = pageSize <= 0 ? 10 : pageSize;
        int total = reservationDao.countForAdmin(status);
        int offset = PageUtil.calcOffset(pageNo, pageSize);
        return new Page<Reservation>(pageNo, pageSize, total, reservationDao.listForAdmin(status, offset, pageSize));
    }

    public Reservation getReservationDetail(int reservationId) throws Exception {
        Reservation r = reservationDao.findByIdWithJoin(reservationId);
        if (r == null) throw new ServiceException("预约不存在");
        return r;
    }

    public void approve(int adminId, int reservationId, String result, String comment) throws Exception {
        if (!("APPROVED".equals(result) || "REJECTED".equals(result))) throw new ServiceException("审批结果非法");

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            Reservation r;
            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM reservation WHERE id=? FOR UPDATE")) {
                ps.setInt(1, reservationId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new ServiceException("预约不存在");
                    r = new Reservation();
                    r.setId(rs.getInt("id"));
                    r.setUserId(rs.getInt("user_id"));
                    r.setDeviceId(rs.getInt("device_id"));
                    java.sql.Timestamp st = rs.getTimestamp("start_time");
                    java.sql.Timestamp et = rs.getTimestamp("end_time");
                    if (st != null) r.setStartTime(new Date(st.getTime()));
                    if (et != null) r.setEndTime(new Date(et.getTime()));
                    r.setStatus(rs.getString("status"));
                }
            }

            if (!Constants.RES_STATUS_PENDING.equals(r.getStatus())) throw new ServiceException("仅待审批状态可审批");

            if ("APPROVED".equals(result)) {
                // 审批通过前再校验一次冲突（防止并发/延迟审批）
                boolean conflict = reservationDao.hasTimeConflict(r.getDeviceId(), r.getStartTime(), r.getEndTime(), r.getId());
                if (conflict) throw new ServiceException("审批失败：该时间段已产生冲突预约");
            }

            try (PreparedStatement ps = conn.prepareStatement("UPDATE reservation SET status=? WHERE id=?")) {
                ps.setString(1, result);
                ps.setInt(2, reservationId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement("INSERT INTO approval(reservation_id, admin_id, result, comment, approve_time) VALUES(?,?,?,?,NOW())")) {
                ps.setInt(1, reservationId);
                ps.setInt(2, adminId);
                ps.setString(3, result);
                ps.setString(4, comment);
                ps.executeUpdate();
            }

            if ("APPROVED".equals(result)) {
                try (PreparedStatement ps = conn.prepareStatement("UPDATE device SET status=? WHERE id=?")) {
                    ps.setString(1, Constants.DEVICE_STATUS_RESERVED);
                    ps.setInt(2, r.getDeviceId());
                    ps.executeUpdate();
                }
            }

            conn.commit();
        } catch (ServiceException se) {
            if (conn != null) conn.rollback();
            throw se;
        } catch (Exception e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (Exception ignored) {}
                DBUtil.close(conn);
            }
        }
    }

    public void checkin(int adminId, int reservationId) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            Reservation r = reservationDao.findById(reservationId);
            if (r == null) throw new ServiceException("预约不存在");
            if (!Constants.RES_STATUS_APPROVED.equals(r.getStatus())) throw new ServiceException("仅已审批通过的预约可登记使用");

            UsageRecord ur = usageDao.findByReservationId(reservationId);
            if (ur != null && ur.getCheckinTime() != null) throw new ServiceException("已登记使用，无需重复登记");

            try (PreparedStatement ps = conn.prepareStatement("UPDATE reservation SET status=? WHERE id=?")) {
                ps.setString(1, Constants.RES_STATUS_IN_USE);
                ps.setInt(2, reservationId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement("UPDATE device SET status=? WHERE id=?")) {
                ps.setString(1, Constants.DEVICE_STATUS_IN_USE);
                ps.setInt(2, r.getDeviceId());
                ps.executeUpdate();
            }

            if (ur == null) {
                try (PreparedStatement ps = conn.prepareStatement("INSERT INTO usage_record(reservation_id, checkin_time) VALUES(?,NOW())")) {
                    ps.setInt(1, reservationId);
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement("UPDATE usage_record SET checkin_time=NOW() WHERE reservation_id=?")) {
                    ps.setInt(1, reservationId);
                    ps.executeUpdate();
                }
            }

            conn.commit();
        } catch (ServiceException se) {
            if (conn != null) conn.rollback();
            throw se;
        } catch (Exception e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (Exception ignored) {}
                DBUtil.close(conn);
            }
        }
    }

    public void checkout(int adminId, int reservationId, String conditionNote) throws Exception {
        doCheckout(null, reservationId, conditionNote);
    }

    public void checkoutByUser(int userId, int reservationId, String conditionNote) throws Exception {
        doCheckout(Integer.valueOf(userId), reservationId, conditionNote);
    }

    private void doCheckout(Integer userIdOrNull, int reservationId, String conditionNote) throws Exception {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            Reservation r = reservationDao.findById(reservationId);
            if (r == null) throw new ServiceException("预约不存在");
            if (userIdOrNull != null && (r.getUserId() == null || r.getUserId().intValue() != userIdOrNull.intValue())) {
                throw new ServiceException("无权操作该预约");
            }
            if (!Constants.RES_STATUS_IN_USE.equals(r.getStatus())) throw new ServiceException("仅使用中的预约可登记归还");

            UsageRecord ur = usageDao.findByReservationId(reservationId);
            if (ur == null || ur.getCheckinTime() == null) throw new ServiceException("尚未登记使用，不能归还");

            try (PreparedStatement ps = conn.prepareStatement("UPDATE usage_record SET checkout_time=NOW(), condition_note=? WHERE reservation_id=?")) {
                ps.setString(1, conditionNote);
                ps.setInt(2, reservationId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement("UPDATE reservation SET status=? WHERE id=?")) {
                ps.setString(1, Constants.RES_STATUS_FINISHED);
                ps.setInt(2, reservationId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement("UPDATE device SET status=? WHERE id=?")) {
                ps.setString(1, Constants.DEVICE_STATUS_AVAILABLE);
                ps.setInt(2, r.getDeviceId());
                ps.executeUpdate();
            }

            conn.commit();
        } catch (ServiceException se) {
            if (conn != null) conn.rollback();
            throw se;
        } catch (Exception e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (Exception ignored) {}
                DBUtil.close(conn);
            }
        }
    }
}
