package com.football.mapper;

import com.football.entity.Orders;
import com.football.entity.OrderItem;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 订单Mapper接口
 */
public interface OrdersMapper {
    List<Orders> findList(@Param("orderNo") String orderNo, @Param("userId") Long userId, @Param("status") Integer status);
    Orders findById(@Param("id") Long id);
    int insert(Orders order);
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    int updateTrackingNo(@Param("id") Long id, @Param("trackingNo") String trackingNo);
    int deleteById(@Param("id") Long id);
    List<OrderItem> findItemsByOrderId(@Param("orderId") Long orderId);
    int insertItem(OrderItem item);
    int countTotal();
    List<Map<String, Object>> countByStatus();
    List<Map<String, Object>> salesByMonth();
}
