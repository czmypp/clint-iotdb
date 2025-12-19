package com.amc.common.iotdb.common;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
public class IoTDBRecord {

    /**
     * 时间戳
     */
    private long timestamp;

    /**
     * 节点路径
     */
    private String deviceId;

    /**
     * 属性
     */
    private List<String> measurementsList;
    /**
     * 属性值
     */
    private List<Object> valuesList;
    /**
     * 数据类型
     */
    private List<String> typeList;

}
