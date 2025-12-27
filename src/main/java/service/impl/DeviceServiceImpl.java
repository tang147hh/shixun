package service.impl;

import java.util.List;

import dao.DeviceDao;
import dao.impl.DeviceDaoImpl;
import entity.Device;
import service.DeviceService;
import service.ServiceException;
import util.Constants;
import util.Page;
import util.PageUtil;

public class DeviceServiceImpl implements DeviceService {
    private final DeviceDao deviceDao = new DeviceDaoImpl();

    public Page<Device> listDevices(String keyword, String category, String status, int pageNo, int pageSize) throws Exception {
        pageNo = pageNo <= 0 ? 1 : pageNo;
        pageSize = pageSize <= 0 ? 10 : pageSize;
        int total = deviceDao.count(keyword, category, status);
        int offset = PageUtil.calcOffset(pageNo, pageSize);
        return new Page<Device>(pageNo, pageSize, total, deviceDao.list(keyword, category, status, offset, pageSize));
    }

    public Device getDevice(int id) throws Exception {
        Device d = deviceDao.findById(id);
        if (d == null) throw new ServiceException("设备不存在");
        return d;
    }

    public List<String> listCategories() throws Exception {
        return deviceDao.listCategories();
    }

    public void createDevice(Device device) throws Exception {
        if (device == null) throw new ServiceException("参数错误");
        if (device.getName() == null || device.getName().trim().length() == 0) throw new ServiceException("设备名称不能为空");
        if (device.getCategory() == null || device.getCategory().trim().length() == 0) throw new ServiceException("设备类别不能为空");
        if (device.getStatus() == null || device.getStatus().trim().length() == 0) device.setStatus(Constants.DEVICE_STATUS_AVAILABLE);
        deviceDao.insert(device);
    }

    public void updateDevice(Device device) throws Exception {
        if (device == null || device.getId() == null) throw new ServiceException("参数错误");
        deviceDao.update(device);
    }

    public void deleteDevice(int id) throws Exception {
        deviceDao.deleteById(id);
    }
}
