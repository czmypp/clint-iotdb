package com.amc.common.iotdb.condition;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class Operation {

    private String columnName;

    private String operator;

    private Object value;
}
