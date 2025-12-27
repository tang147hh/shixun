package service;

import java.util.Date;

import entity.Reservation;
import util.Page;

public interface ReservationService {
    void createReservation(int userId, int deviceId, Date startTime, Date endTime, String purpose) throws Exception;

    void cancelReservation(int userId, int reservationId) throws Exception;

    Page<Reservation> listMyReservations(int userId, String status, int pageNo, int pageSize) throws Exception;

    Page<Reservation> listReservationsForAdmin(String status, int pageNo, int pageSize) throws Exception;

    Reservation getReservationDetail(int reservationId) throws Exception;

    void approve(int adminId, int reservationId, String result, String comment) throws Exception;

    void checkin(int adminId, int reservationId) throws Exception;

    void checkout(int adminId, int reservationId, String conditionNote) throws Exception;

    void checkoutByUser(int userId, int reservationId, String conditionNote) throws Exception;
}
