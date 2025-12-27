package service;

import java.util.List;

import entity.Device;
import util.Page;

public interface DeviceService {
    Page<Device> listDevices(String keyword, String category, String status, int pageNo, int pageSize) throws Exception;

    Device getDevice(int id) throws Exception;

    List<String> listCategories() throws Exception;

    void createDevice(Device device) throws Exception;

    void updateDevice(Device device) throws Exception;

    void deleteDevice(int id) throws Exception;
}

