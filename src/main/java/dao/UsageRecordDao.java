package dao;

import java.util.List;

import entity.UsageRecord;

public interface UsageRecordDao {
    UsageRecord findByReservationId(int reservationId) throws Exception;

    int insertCheckin(int reservationId, java.util.Date checkinTime) throws Exception;

    int updateCheckout(int reservationId, java.util.Date checkoutTime, String conditionNote) throws Exception;

    int countForUser(int userId) throws Exception;

    List<UsageRecord> listForUser(int userId, int offset, int limit) throws Exception;

    int countForAdmin() throws Exception;

    List<UsageRecord> listForAdmin(int offset, int limit) throws Exception;
}

