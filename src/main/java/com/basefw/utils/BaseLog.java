package com.basefw.utils;

import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Thin wrapper over log4j2 with a tag for each kind of message. step() also shows up in the Allure report. */
public final class BaseLog {

    private static final Logger LOGGER = LogManager.getLogger("BaseFW");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    /** Log lines of the test running on this thread, attached to the Allure report when it ends. */
    private static final ThreadLocal<StringBuilder> TEST_LOG = new ThreadLocal<>();

    private BaseLog() {
    }

    private enum Type {
        STEP, CHECK, ACTION, DEBUG, INFO, ERROR, WARN
    }

    private static void log(Type type, String content) {
        String msg = "[" + type + "] " + content;
        StringBuilder buffer = TEST_LOG.get();
        if (buffer != null && type != Type.DEBUG) {
            buffer.append(LocalTime.now().format(TIME)).append(' ').append(msg).append('\n');
        }
        switch (type) {
            case DEBUG:
                LOGGER.debug(msg);
                break;
            case ERROR:
                LOGGER.error(msg);
                break;
            case WARN:
                LOGGER.warn(msg);
                break;
            default:
                LOGGER.info(msg);
        }
    }

    /** Starts collecting this thread's log for the current test. */
    public static void startTestLog() {
        TEST_LOG.set(new StringBuilder());
    }

    /** Returns the collected log of the current test and stops collecting. */
    public static String stopTestLog() {
        StringBuilder buffer = TEST_LOG.get();
        TEST_LOG.remove();
        return buffer == null ? "" : buffer.toString();
    }

    /** Collected log so far, without stopping. */
    public static String currentTestLog() {
        StringBuilder buffer = TEST_LOG.get();
        return buffer == null ? "" : buffer.toString();
    }

    /** Logs a test step and adds it to the Allure report. */
    public static void step(String content) {
        log(Type.STEP, content);
        try {
            Allure.step(content);
        } catch (RuntimeException ignored) {
            // no Allure lifecycle (e.g. called outside a test): log only
        }
    }

    public static void check(String content) {
        log(Type.CHECK, content);
    }

    public static void action(String content) {
        log(Type.ACTION, content);
    }

    public static void debug(String content) {
        log(Type.DEBUG, content);
    }

    public static void info(String content) {
        log(Type.INFO, content);
    }

    public static void warn(String content) {
        log(Type.WARN, content);
    }

    public static void error(String content) {
        log(Type.ERROR, content);
    }
}
