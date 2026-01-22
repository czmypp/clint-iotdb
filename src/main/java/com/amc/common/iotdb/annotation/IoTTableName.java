package com.amc.common.iotdb.annotation;

import java.lang.annotation.*;

@Documented
@SuppressWarnings("ALL")
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
public @interface IoTTableName {
    /**
     * 实体对应的表名
     */
    String value() default "";
}
