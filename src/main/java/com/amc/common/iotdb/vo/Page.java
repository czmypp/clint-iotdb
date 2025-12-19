package com.amc.common.iotdb.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Page {

    /**
     * 当前页
     */
    private int pageNo;

    /**
     * 每页条数
     */
    private int pageSize;

}
