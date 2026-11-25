package com.football.service;

import com.football.common.PageResult;
import com.football.entity.OrderItem;
import com.football.entity.Orders;
import com.football.entity.SysUser;
import com.football.mapper.GoodsMapper;
import com.football.mapper.OrdersMapper;
import com.football.mapper.SysUserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 订单服务类
 */
@Service
public class OrdersService {

    @Autowired
    private OrdersMapper ordersMapper;
    @Autowired
    private GoodsMapper goodsMapper;
    @Autowired
    private SysUserMapper userMapper;

    public PageResult<Orders> findPage(int pageNum, int pageSize, String orderNo, Long userId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Orders> list = ordersMapper.findList(orderNo, userId, status);
        PageInfo<Orders> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), list);
    }

    public Orders findById(Long id) {
        Orders order = ordersMapper.findById(id);
        if (order != null) {
            order.setItems(ordersMapper.findItemsByOrderId(id));
        }
        return order;
    }

    /** 创建订单（余额支付：校验支付密码 → 校验库存 → 扣余额 → 扣库存） */
    @Transactional
    public String createOrder(Orders order, String payPassword) {
        SysUser user = userMapper.findById(order.getUserId());
        if (user == null) return "用户不存在";
        if (user.getPayPassword() == null || user.getPayPassword().isEmpty()) return "请先设置支付密码";
        if (!DigestUtils.md5Hex(payPassword).equals(user.getPayPassword())) return "支付密码错误";

        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                com.football.entity.Goods goods = goodsMapper.findById(item.getGoodsId());
                if (goods == null) return "商品不存在：" + item.getGoodsName();
                if (goods.getStock() < item.getQuantity()) return "商品【" + goods.getName() + "】库存不足，剩余" + goods.getStock() + "件";
            }
        }

        int balanceResult = userMapper.updateBalance(order.getUserId(), order.getTotalAmount().negate());
        if (balanceResult == 0) return "余额不足，请先充值";

        String orderNo = "ORD" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + String.format("%04d", (int)(Math.random() * 10000));
        order.setOrderNo(orderNo);
        order.setStatus(1);
        order.setPayTime(new Date());
        order.setPayMethod("balance");
        ordersMapper.insert(order);
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                item.setOrderId(order.getId());
                ordersMapper.insertItem(item);
                goodsMapper.updateStock(item.getGoodsId(), -item.getQuantity());
                goodsMapper.updateSales(item.getGoodsId(), item.getQuantity());
            }
        }
        return null;
    }

    /** 取消订单（退还余额 + 恢复库存） */
    @Transactional
    public String cancelOrder(Long id) {
        Orders order = ordersMapper.findById(id);
        if (order == null) return "订单不存在";
        if (order.getStatus() == 4) return "订单已取消";
        if (order.getStatus() == 3) return "已完成的订单不能取消";

        if (order.getStatus() == 1 || order.getStatus() == 2) {
            userMapper.updateBalance(order.getUserId(), order.getTotalAmount());
        }
        List<OrderItem> items = ordersMapper.findItemsByOrderId(id);
        if (items != null) {
            for (OrderItem item : items) {
                goodsMapper.updateStock(item.getGoodsId(), item.getQuantity());
                goodsMapper.updateSales(item.getGoodsId(), -item.getQuantity());
            }
        }
        ordersMapper.updateStatus(id, 4);
        return null;
    }

    public int updateStatus(Long id, Integer status) { return ordersMapper.updateStatus(id, status); }
    public int updateTrackingNo(Long id, String trackingNo) { return ordersMapper.updateTrackingNo(id, trackingNo); }
    public int delete(Long id) { return ordersMapper.deleteById(id); }
    public int countTotal() { return ordersMapper.countTotal(); }
    public List<Map<String, Object>> countByStatus() { return ordersMapper.countByStatus(); }
    public List<Map<String, Object>> salesByMonth() { return ordersMapper.salesByMonth(); }
}
