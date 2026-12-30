package com.onlinenewsmagazine.shared;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * What this method saves is saved as a whole or not at all. The application only says so; platform opens the
 * transaction from outside, so the application knows no framework (ARC-010).
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface InOneTransaction {}
