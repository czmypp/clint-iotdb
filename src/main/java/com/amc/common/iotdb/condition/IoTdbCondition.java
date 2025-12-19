package com.amc.common.iotdb.condition;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
public class IoTdbCondition {

    /**
     * 查询
     */
    private List<Operation> queryList;

    /**
     * 分组
     */
    private Operation groupBy;

    /**
     * 排序
     */
    private Operation orderBy;

    /**
     * 开始行
     */
    private Integer limit;

    /**
     * 结束行
     */
    private Integer offset;
}
