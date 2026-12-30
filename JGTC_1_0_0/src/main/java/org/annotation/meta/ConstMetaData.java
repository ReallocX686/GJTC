package org.annotation.meta;

import java.lang.annotation.Target;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Retention;
import java.lang.annotation.ElementType;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.SOURCE)
public @interface ConstMetaData {
    String gets() default "null";
    long numerate() default 0L;
}
