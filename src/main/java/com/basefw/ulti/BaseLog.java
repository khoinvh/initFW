package com.basefw.ulti;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BaseLog {

    private static final Logger LOGGER = LogManager.getLogger();

    private enum Type{
        CHECK, ACTION, DEBUG, INFO, ERROR, WEB_CONSOLE, WARN
    }

    private static void log(Type type, String content){
        switch (type){
            case DEBUG:
                LOGGER.debug("[" + type + "] " + content);
                break;
            case ERROR:
                LOGGER.error("[" + type + "] " + content);
                break;
            case WARN:
                LOGGER.warn("[" + type + "] " + content);
                break;
            default:
                LOGGER.info("[" + type + "] " + content);
                break;

        }
    }

    private static void logWithClass(Type type, String className, String content){
        switch (type){
            case DEBUG:
                LogManager.getLogger(className).debug("[" + type + "] " + content);
                break;
            case ERROR:
                LogManager.getLogger(className).error("[" + type + "] " + content);
                break;
            case WARN:
                LogManager.getLogger(className).warn("[" + type + "] " + content);
                break;
            default:
                LogManager.getLogger(className).info("[" + type + "] " + content);
                break;

        }
    }

    public static void check(String content) {log(Type.CHECK, content);}

    public static void action(String content) {log(Type.ACTION, content);}

    public static void debug(String content) {log(Type.DEBUG, content);}

    public static void info(String content) {log(Type.INFO, content);}

    public static void error(String content) {log(Type.ERROR, content);}

    public static void warn(String content) {log(Type.WARN, content);}

    public static void webConsole(String content) {log(Type.WEB_CONSOLE, content);}

    public static void step(String content) {log(Type.INFO, "Step "+content);}

    public static void check(String className, String content) {logWithClass(Type.CHECK, className, content);}

    public static void action(String className, String content) {logWithClass(Type.ACTION, className, content);}

    public static void debug(String className, String content) {logWithClass(Type.DEBUG, className, content);}

    public static void info(String className, String content) {logWithClass(Type.INFO, className, content);}

    public static void error(String className, String content) {logWithClass(Type.ERROR, className, content);}

    public static void warn(String className, String content) {logWithClass(Type.WARN, className, content);}

    public static void webConsole(String className, String content) {logWithClass(Type.WEB_CONSOLE, className, content);}

    public static void step(String className, String content) {logWithClass(Type.INFO,className,  "Step "+content);}

}
