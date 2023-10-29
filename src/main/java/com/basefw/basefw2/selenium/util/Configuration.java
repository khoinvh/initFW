package com.basefw.basefw2.selenium.util;

public class Configuration {
    private static final String remoteURL = null;

    private static class SingletonHolder {
        private static final Configuration INSTANCE = new Configuration();

        static Configuration getInstance() { return INSTANCE; }
    }

    private static Configuration getInstance(){
        return SingletonHolder.getInstance();
    }

    public static String getSeleniumRemoteURL(){
        return getInstance().internalGetSeleniumRemoteURL();
    }

    private String internalGetSeleniumRemoteURL(){
        return remoteURL;
    }
}
