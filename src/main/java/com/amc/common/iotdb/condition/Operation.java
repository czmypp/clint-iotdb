package com.amc.common.iotdb.condition;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class Operation {

    /**
     * 列名
     */
    private String columnName;

    /**
     * 操作符
     */
    private String operator;

    /**
     * 值
     */
    private Object value;
}
