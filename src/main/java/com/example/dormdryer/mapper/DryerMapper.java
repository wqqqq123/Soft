package com.example.dormdryer.mapper;

import com.example.dormdryer.entity.Dryer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 烘干机设备 Mapper 接口
 */
@Mapper
public interface DryerMapper {

    /** 查询所有设备 */
    List<Dryer> findAll();

    /** 根据ID查询设备 */
    Dryer findById(Long id);

    /** 根据状态查询设备列表 */
    List<Dryer> findByStatus(Integer status);

    /** 添加设备 */
    int insert(Dryer dryer);

    /** 更新设备信息 */
    int update(Dryer dryer);

    /** 更新设备状态 */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /** 删除设备 */
    int deleteById(Long id);
}
