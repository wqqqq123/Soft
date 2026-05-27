package com.example.dormdryer.service;

import com.example.dormdryer.entity.Dryer;
import com.example.dormdryer.mapper.DryerMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 烘干机设备业务逻辑层
 */
@Service
public class DryerService {

    @Resource
    private DryerMapper dryerMapper;

    /** 设备状态常量 */
    public static final int STATUS_IDLE = 0;     // 空闲
    public static final int STATUS_IN_USE = 1;   // 使用中
    public static final int STATUS_RESERVED = 2; // 已预约
    public static final int STATUS_FAULT = 3;    // 故障

    /**
     * 查询所有设备
     */
    public List<Dryer> findAll() {
        return dryerMapper.findAll();
    }

    /**
     * 根据ID查询设备
     */
    public Dryer findById(Long id) {
        return dryerMapper.findById(id);
    }

    /**
     * 添加设备
     */
    public int add(Dryer dryer) {
        if (dryer.getStatus() == null) {
            dryer.setStatus(STATUS_IDLE); // 默认状态为"空闲"
        }
        return dryerMapper.insert(dryer);
    }

    /**
     * 更新设备信息
     */
    public int update(Dryer dryer) {
        return dryerMapper.update(dryer);
    }

    /**
     * 更新设备状态
     */
    public int updateStatus(Long id, Integer status) {
        return dryerMapper.updateStatus(id, status);
    }

    /**
     * 删除设备
     */
    public int delete(Long id) {
        return dryerMapper.deleteById(id);
    }

    /**
     * 查询空闲设备列表（供学生预约和启动使用）
     */
    public List<Dryer> findIdleDryers() {
        return dryerMapper.findByStatus(STATUS_IDLE);
    }
}
