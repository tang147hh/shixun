package dao;

import java.util.List;

import entity.Device;

public interface DeviceDao {
    Device findById(int id) throws Exception;

    int insert(Device device) throws Exception;

    int update(Device device) throws Exception;

    int deleteById(int id) throws Exception;

    int count(String keyword, String category, String status) throws Exception;

    List<Device> list(String keyword, String category, String status, int offset, int limit) throws Exception;

    List<String> listCategories() throws Exception;
}

