package com.amc.common.iotdb.util;

import com.amc.common.iotdb.excetion.IotDbException;
import com.amc.common.iotdb.support.SFunction;

import java.lang.invoke.SerializedLambda;
import java.lang.reflect.Method;
import java.util.Locale;

public class FunctionUtil {

    /**
     * 获取字段名称
     *
     * @param fn fn
     * @return String
     */
    public static String fnToFieldName(SFunction fn) {
        try {
            Method method = fn.getClass().getDeclaredMethod("writeReplace");
            method.setAccessible(Boolean.TRUE);
            SerializedLambda serializedLambda = (SerializedLambda) method.invoke(fn);
            String getter = serializedLambda.getImplMethodName();
            return methodToProperty(getter);
        } catch (ReflectiveOperationException e) {
            throw new IotDbException(e);
        }
    }

    /**
     * 方法名转换成属性名
     *
     * @param name name
     * @return String
     */
    public static String methodToProperty(String name) {
        if (name.startsWith("is")) {
            name = name.substring(2);
        } else {
            if (!name.startsWith("get") && !name.startsWith("set")) {
                throw new IotDbException("Error parsing property name '" + name
                        + "'.  Didn't start with 'is', 'get' or 'set'.");
            }
            name = name.substring(3);
        }
        if (name.length() == 1 || name.length() > 1 && !Character.isUpperCase(name.charAt(1))) {
            name = name.substring(0, 1).toLowerCase(Locale.ENGLISH) + name.substring(1);
        }
        return name;
    }
}
