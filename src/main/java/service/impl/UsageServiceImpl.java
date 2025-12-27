package service.impl;

import dao.UsageRecordDao;
import dao.impl.UsageRecordDaoImpl;
import entity.UsageRecord;
import service.UsageService;
import util.Page;
import util.PageUtil;

public class UsageServiceImpl implements UsageService {
    private final UsageRecordDao usageDao = new UsageRecordDaoImpl();

    public Page<UsageRecord> listMyUsage(int userId, int pageNo, int pageSize) throws Exception {
        pageNo = pageNo <= 0 ? 1 : pageNo;
        pageSize = pageSize <= 0 ? 10 : pageSize;
        int total = usageDao.countForUser(userId);
        int offset = PageUtil.calcOffset(pageNo, pageSize);
        return new Page<UsageRecord>(pageNo, pageSize, total, usageDao.listForUser(userId, offset, pageSize));
    }

    public Page<UsageRecord> listAllUsage(int pageNo, int pageSize) throws Exception {
        pageNo = pageNo <= 0 ? 1 : pageNo;
        pageSize = pageSize <= 0 ? 10 : pageSize;
        int total = usageDao.countForAdmin();
        int offset = PageUtil.calcOffset(pageNo, pageSize);
        return new Page<UsageRecord>(pageNo, pageSize, total, usageDao.listForAdmin(offset, pageSize));
    }
}

