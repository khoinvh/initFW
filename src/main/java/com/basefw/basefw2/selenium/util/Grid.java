package com.basefw.basefw2.selenium.util;

import java.net.URL;

public class Grid {
    private final String name;
    private final URL url;

    public String getName() {
        return name;
    }

    public URL getUrl() {
        return url;
    }

    public Grid(final URL url,final String name) {
        this.name = name;
        this.url = url;
    }


}
