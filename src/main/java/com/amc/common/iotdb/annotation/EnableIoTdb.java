
package com.amc.common.iotdb.annotation;

import com.amc.common.iotdb.config.ConfigComponent;
import com.amc.common.iotdb.config.IotDbProperties;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;


@Inherited
@Documented
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Import({ConfigComponent.class, IotDbProperties.class})
public @interface EnableIoTdb {

}
