package org.openDJC;

import api.com.ConsoleApiClassMain;

public class DataProgramRunnable {
    public final ConsoleApiClassMain program;
    public boolean onfKeyboardMode;
    public boolean onReadKeyboard;
    public boolean onfLoop;
    public final boolean onfRoot;
    public final String nameProcess;
    public final String time_hms;
    public final String time_dmy;

    /**
     * 1 - onfCurrentGraphicsCursor
     */
    public volatile byte[] argsByte = new byte[128];

    public DataProgramRunnable(boolean onfKeyboardMode, boolean onfRoot, ConsoleApiClassMain program, boolean onReadKeyboard, String nameProcess, boolean onfLoop, String time_hms, String time_dmy) {
        this.onfKeyboardMode = onfKeyboardMode;
        this.program = program;
        this.onReadKeyboard = onReadKeyboard;
        this.nameProcess = nameProcess;
        this.onfLoop = onfLoop;
        this.time_hms = time_hms;
        this.time_dmy = time_dmy;
        this.onfRoot = onfRoot;
    }
}