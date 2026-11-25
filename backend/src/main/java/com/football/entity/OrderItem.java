package com.football.entity;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 订单详情实体类
 */
@Data
public class OrderItem {
    private Long id;
    private Long orderId;
    private Long goodsId;
    private String goodsName;
    private String goodsImage;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal subtotal;
}
