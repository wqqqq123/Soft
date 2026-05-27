package com.example.dormdryer.mapper;

import com.example.dormdryer.entity.FaultReport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 故障报修 Mapper 接口
 */
@Mapper
public interface FaultReportMapper {

    /** 根据用户ID查询报修列表 */
    List<FaultReport> findByUserId(Long userId);

    /** 根据ID查询报修 */
    FaultReport findById(Long id);

    /** 查询所有报修（管理员用） */
    List<FaultReport> findAll();

    /** 创建报修 */
    int insert(FaultReport faultReport);

    /** 更新报修状态 */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
