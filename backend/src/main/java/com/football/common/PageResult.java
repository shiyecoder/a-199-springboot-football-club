package com.football.common;

import lombok.Data;
import java.util.List;

/**
 * 分页结果封装类
 * 用于列表接口的分页数据返回
 */
@Data
public class PageResult<T> {
    /** 总记录数 */
    private long total;
    /** 当前页数据列表 */
    private List<T> list;

    public PageResult(long total, List<T> list) {
        this.total = total;
        this.list = list;
    }
}
