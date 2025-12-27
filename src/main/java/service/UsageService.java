package service;

import entity.UsageRecord;
import util.Page;

public interface UsageService {
    Page<UsageRecord> listMyUsage(int userId, int pageNo, int pageSize) throws Exception;

    Page<UsageRecord> listAllUsage(int pageNo, int pageSize) throws Exception;
}

