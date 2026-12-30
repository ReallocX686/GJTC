package org.example;

import jlti.app.interfaceAppMain;

public class pluginFn {
    private interfaceAppMain app;

    public pluginFn() {

    }

    public void init(interfaceAppMain app) {
        this.app = app;
    }

    public int ConsoleGetWidth() {
        return this.app.getWidth() - 5;
    }

    public int ConsoleGetHeight() {
        return this.app.getHeight() - 5;
    }
}