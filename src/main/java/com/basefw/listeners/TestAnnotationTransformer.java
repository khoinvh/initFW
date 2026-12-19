package com.basefw.listeners;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Registered in every testng*.xml. For every @Test it:
 * <ul>
 *   <li>adds the group "regression", so a plain {@code @Test} is part of the regression suite.
 *       Tag only the extras, e.g. {@code @Test(groups = "smoke")}. Use group "wip" to keep a test
 *       you are still writing out of regression;</li>
 *   <li>applies RetryAnalyzer, so no test needs it added by hand;</li>
 * </ul>
 */
public class TestAnnotationTransformer implements IAnnotationTransformer {

    public static final String REGRESSION = "regression";
    public static final String WIP = "wip";

    @Override
    @SuppressWarnings("rawtypes")
    public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
        Set<String> groups = new LinkedHashSet<>(Arrays.asList(annotation.getGroups()));
        if (!groups.contains(WIP)) {
            groups.add(REGRESSION);
        }
        annotation.setGroups(groups.toArray(new String[0]));

        annotation.setRetryAnalyzer(RetryAnalyzer.class);
    }
}
