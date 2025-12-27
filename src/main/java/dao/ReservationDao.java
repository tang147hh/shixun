package dao;

import java.util.Date;
import java.util.List;

import entity.Reservation;

public interface ReservationDao {
    Reservation findById(int id) throws Exception;

    Reservation findByIdWithJoin(int id) throws Exception;

    int insert(Reservation reservation) throws Exception;

    boolean hasTimeConflict(int deviceId, Date startTime, Date endTime, Integer excludeReservationId) throws Exception;

    int updateStatus(int id, String status) throws Exception;

    int countForUser(int userId, String status) throws Exception;

    List<Reservation> listForUser(int userId, String status, int offset, int limit) throws Exception;

    int countForAdmin(String status) throws Exception;

    List<Reservation> listForAdmin(String status, int offset, int limit) throws Exception;
}

