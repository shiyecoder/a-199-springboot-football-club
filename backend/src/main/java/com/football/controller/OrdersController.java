package com.football.controller;

import com.football.common.PageResult;
import com.football.common.Result;
import com.football.entity.Orders;
import com.football.service.OrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 订单管理控制器
 */
@RestController
@RequestMapping("/api/orders")
public class OrdersController {

    @Autowired
    private OrdersService ordersService;

    @GetMapping("/page")
    public Result<PageResult<Orders>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer status) {
        return Result.success(ordersService.findPage(pageNum, pageSize, orderNo, userId, status));
    }

    @GetMapping("/{id}")
    public Result<Orders> findById(@PathVariable Long id) {
        return Result.success(ordersService.findById(id));
    }

    @PostMapping
    public Result<?> add(@RequestBody java.util.Map<String, Object> params) {
        com.alibaba.fastjson.JSONObject json = new com.alibaba.fastjson.JSONObject(params);
        Orders order = com.alibaba.fastjson.JSON.parseObject(json.toJSONString(), Orders.class);
        String payPassword = json.getString("payPassword");
        String error = ordersService.createOrder(order, payPassword);
        if (error == null) {
            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("orderNo", order.getOrderNo());
            result.put("totalAmount", order.getTotalAmount());
            return Result.success(result);
        }
        return Result.error(error);
    }

    @PutMapping("/status")
    public Result<?> updateStatus(@RequestParam Long id, @RequestParam Integer status,
                                   @RequestParam(required = false) String trackingNo) {
        if (status == 4) {
            String error = ordersService.cancelOrder(id);
            return error == null ? Result.success() : Result.error(error);
        }
        if (status == 2 && trackingNo != null && !trackingNo.isEmpty()) {
            ordersService.updateTrackingNo(id, trackingNo);
        }
        ordersService.updateStatus(id, status);
        return Result.success();
    }

    @PostMapping("/cancel/{id}")
    public Result<?> cancelOrder(@PathVariable Long id) {
        String error = ordersService.cancelOrder(id);
        return error == null ? Result.success() : Result.error(error);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        Orders order = ordersService.findById(id);
        if (order != null && order.getStatus() != 3 && order.getStatus() != 4) {
            return Result.error("只能删除已完成或已取消的订单");
        }
        ordersService.delete(id);
        return Result.success();
    }
}
