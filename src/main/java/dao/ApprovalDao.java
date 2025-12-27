package dao;

import entity.Approval;

public interface ApprovalDao {
    Approval findByReservationId(int reservationId) throws Exception;

    int insert(Approval approval) throws Exception;
}

