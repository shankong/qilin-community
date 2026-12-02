package com.qilin.repair.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qilin.repair.entity.RepairOrder;

/**
 * 工单主表Mapper
 * RepairOrderMapper
 */
@Mapper 
public interface RepairOrderMapper extends BaseMapper<RepairOrder>{
    /**
     * 维修工接单，更改工单状态为已接单，并设置维修工ID，接单时间
     * @param repairOrder 工单对象，包含id和workerId
     * @return int 受影响的行数
     */
    @Update("""
        UPDATE biz_repair_order
        SET worker_id = #{workerId},
            status = #{status},
            accept_time = #{acceptTime}
        WHERE id = #{id}
        AND status = 'PENDING_DISPATCH'
        AND worker_id IS NULL
        AND deleted = 0
        """)
    int dispatchOrder(RepairOrder repairOrder);

    /**
     * 维修工开始维修，更改工单状态为处理中
     * @param repairOrder 工单对象，包含id和workerId
     * @return int 受影响的行数
     */
    @Update("""
        UPDATE biz_repair_order
        SET status = 'PROCESSING'
        WHERE id = #{id}
        AND worker_id = #{workerId}
        AND status = 'ACCEPTED'
        AND deleted = 0
        """)
    int startOrder(RepairOrder repairOrder);

    /**
     * 维修工完成处理，更改工单状态为已完成，并设置完成时间
     * @param repairOrder 工单对象，包含id和workerId
     * @return int 受影响的行数
     */
    @Update("""
        UPDATE biz_repair_order
        SET status = 'FINISHORDER',
            finish_time = #{finishTime}
        WHERE id = #{id}
        AND worker_id = #{workerId}
        AND status = 'PROCESSING'
        AND deleted = 0
        """)
    int finishOrder(RepairOrder repairOrder);

    /**
     * 业主评价，仅维修完成的工单可评价，同时写入评分和评价内容
     * @param repairOrder 工单对象，包含id、ownerId、score、evaluateComment
     * @return int 受影响的行数
     */
    @Update("""
        UPDATE biz_repair_order
        SET status = 'EVALUATED',
            score = #{score},
            evaluate_comment = #{evaluateComment,jdbcType=VARCHAR}
        WHERE id = #{id}
        AND owner_id = #{ownerId}
        AND status = 'FINISHORDER'
        AND deleted = 0
        """)
    int evaluateOrder(RepairOrder repairOrder);

    /**
     * 查询维修工当前正在处理的工单数量
     * @param workerId 维修工ID
     * @return int 当前正在处理的工单数量
     */
    @Select ("""
        SELECT COUNT(*)
        FROM biz_repair_order
        WHERE worker_id = #{workerId}
        AND status IN ('ACCEPTED', 'PROCESSING')
        AND deleted = 0
        """)
    int workerOrderCount(Long workerId);

    /**
     * 锁定维修工记录，确保维修工是活跃状态
     * @param workerId 维修工ID
     * @return Long 锁定的维修工ID，如果没有锁定到则返回null
     */
    @Select("""
        SELECT id
        FROM biz_repair_worker
        WHERE user_id = #{workerId}
        AND status = 'ACTIVE'
        AND deleted = 0
        FOR UPDATE
        """)
    Long lockActiveWorker(Long workerId);
}
