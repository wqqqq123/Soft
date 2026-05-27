package com.example.dormdryer.service;

import com.example.dormdryer.entity.FaultReport;
import com.example.dormdryer.mapper.DryerMapper;
import com.example.dormdryer.mapper.FaultReportMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * 故障报修业务逻辑层
 */
@Service
public class FaultReportService {

    @Resource
    private FaultReportMapper faultReportMapper;

    @Resource
    private DryerMapper dryerMapper;

    /** 报修状态常量 */
    public static final int STATUS_PENDING = 0;    // 待处理
    public static final int STATUS_PROCESSING = 1; // 处理中
    public static final int STATUS_RESOLVED = 2;   // 已解决

    /**
     * 创建故障报修
     * 学生上报故障后，设备状态自动变为"故障"
     */
    @Transactional
    public void createReport(Long userId, Long dryerId, String description) {
        // 创建报修记录
        FaultReport report = new FaultReport();
        report.setUserId(userId);
        report.setDryerId(dryerId);
        report.setDescription(description);
        report.setStatus(STATUS_PENDING);
        faultReportMapper.insert(report);
        // 自动更新设备状态为"故障"
        dryerMapper.updateStatus(dryerId, DryerService.STATUS_FAULT);
    }

    /**
     * 查询我的报修列表
     */
    public List<FaultReport> findMyReports(Long userId) {
        return faultReportMapper.findByUserId(userId);
    }

    /**
     * 查询所有报修（管理员用）
     */
    public List<FaultReport> findAll() {
        return faultReportMapper.findAll();
    }

    /**
     * 管理员解决故障
     * 解决后恢复设备状态为"空闲"
     */
    @Transactional
    public void resolveReport(Long reportId) {
        FaultReport report = faultReportMapper.findById(reportId);
        if (report == null) {
            throw new RuntimeException("报修记录不存在");
        }
        // 更新报修状态为"已解决"
        faultReportMapper.updateStatus(reportId, STATUS_RESOLVED);
        // 恢复设备状态为"空闲"
        dryerMapper.updateStatus(report.getDryerId(), DryerService.STATUS_IDLE);
    }

    /**
     * 管理员开始处理故障
     */
    public void startProcess(Long reportId) {
        faultReportMapper.updateStatus(reportId, STATUS_PROCESSING);
    }
}
