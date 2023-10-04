package com.basefw.ulti;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class BaseLog {

    private static final Log LOGGER = LogFactory.getLog(BaseLog.class);

    private enum Type{
        CHECK, ACTION, DEBUG, INFO, ERROR, WEB_CONSOLE
    }

    private static void log(Type type, String content){
        LOGGER.info("[" + type.toString() + "]" + content);
    }

    public static void check(String content) {log(Type.CHECK, content);}

    public static void action(String content) {log(Type.ACTION, content);}

    public static void debug(String content) {log(Type.DEBUG, content);}

    public static void info(String content) {log(Type.INFO, content);}

    public static void error(String content) {log(Type.ERROR, content);}

    public static void webConsole(String content) {log(Type.WEB_CONSOLE, content);}

}
