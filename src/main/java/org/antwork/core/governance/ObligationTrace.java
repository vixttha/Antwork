package org.antwork.core.governance;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Runtime traceability metadata linking code modules to architectures, work packages, and features. */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface ObligationTrace {
    String architecture();

    String workPackage();

    String[] features() default {};

    String[] obligations() default {};
}
