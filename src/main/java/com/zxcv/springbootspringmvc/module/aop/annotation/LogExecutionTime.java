package com.zxcv.springbootspringmvc.module.aop.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD) // can only be used on methods
@Retention(RetentionPolicy.RUNTIME) // must be RUNTIME, so Spring can read it while the app is running
public @interface LogExecutionTime {
}
