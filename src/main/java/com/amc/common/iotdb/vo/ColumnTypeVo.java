package com.amc.common.iotdb.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Map;

@Data
@Accessors(chain = true)
public class ColumnTypeVo {

    /**
     * 属性集
     */
    private List<String> columns;

    /**
     * 属性类型
     */
    private Map<String,String> columnTypeMap;
}
