package api.com;

import api.com.ConsoleApiInterface;
import api.com.ConsoleApiInterfaceRoot;
import api.io.keyboard.keyboardListenerApi;

import jlti.view.TView;
import jlti.view.CTView;
import jlti.app.interfaceAppMain;
import jlti.io.keyboardOutput.keyboardCode;

import java.util.Map;
import java.util.HashMap;
import java.util.function.Consumer;

import jtc.reader.ListTc;

import org.bash.ABSBashCommand;

public abstract class ConsoleApiClassMain {
    public boolean onfGraphics = false;

    public Map<String, DataRunMap> runMapLaterLocal = new HashMap<>(8);
    private keyboardListenerApi keyboardListenerInterface = null;
    private String nameProcess;
    private boolean onRoot = false;
    private volatile int processonf = 1;
    private volatile byte[] byteArgs = null;

    public final TView[] ThisView = new TView[64];

    //sudo
    public interfaceAppMain app = null;
    public ListTc configList = null;
    public ABSBashCommand bashMain = null;
    public Object[] args = new Object[128];

    public class DataRunMap {
        public final boolean for_on;
        public final Runnable fn;
        public final Consumer<Integer> fnc;
        public final int max_time_mls;
        public final int for_do;
        public int current_time_mls = 0;
        public int current_for = 0;

        public DataRunMap(Runnable fn, int max_time_mls) {
            this.fn = fn;
            this.fnc = null;
            this.max_time_mls = max_time_mls;
            this.for_on = false;
            this.for_do = 0;
        }

        public DataRunMap(Consumer<Integer> fn, int max_time_mls, int for_ot, int for_do) {
            this.fn = null;
            this.fnc = fn;
            this.max_time_mls = max_time_mls;
            this.for_on = true;
            this.for_do = for_do;
            this.current_for = for_ot;
        }
    }

    public abstract void initSettingsPlugin();
    public abstract void onEnabled();
    public abstract void onDisabled();
    public abstract void ConsoleCallCommand(String com);

    public boolean getOnfCurrentGraphics() {
        if (byteArgs != null) {
            return (byteArgs[0] == (byte)1 ? true : false);
        }
        return false;
    }

    public void shutDownNow() {
        api.ConsoleSetCoordinateCursor(0, 0);
        processonf = 0;
    }

    public void setKeyboardListener(keyboardListenerApi key) {
        this.keyboardListenerInterface = key;
    }

    public keyboardListenerApi getKeyboardListenerApi() {
        return this.keyboardListenerInterface;
    }

    public void loop() {
        for (Map.Entry<String, DataRunMap> i : runMapLaterLocal.entrySet()) {
            if (i.getValue() != null) {
                final DataRunMap data = i.getValue();
                if (data.for_on) {
                    if (data.current_for >= data.for_do) {
                        runMapLaterLocal.remove(i.getKey());
                        continue;
                    }
                    if (data.current_time_mls >= data.max_time_mls) {
                        data.fnc.accept(data.current_for);
                        data.current_for++;
                        data.current_time_mls = 0;
                    } else {
                        data.current_time_mls++;
                    }
                } else {
                    if (data.current_time_mls >= data.max_time_mls) {
                        data.fn.run();
                        data.current_time_mls = 0;
                    } else {
                        data.current_time_mls++;
                    }
                }
            }
        }
    }

    /**
     * return error = -1
     * return normal = 0
     */
    public int manualCallLater(String name) {
        final DataRunMap data = this.runMapLaterLocal.get(name);

        if (data != null) {
            data.fn.run();
            return 0;
        }
        return -1;
    }

    /**
     * return error = -1
     * return normal = 0
     */
    public int setCurrentSleepMlsLaterInRun(String name, int i) {
        final DataRunMap data = this.runMapLaterLocal.get(name);

        if (data != null) {
            data.current_time_mls = i;
            return 0;
        }
        return -1;
    }

    public void newLaterFor(String name, int max_time_mls, int for_ot, int for_do, Consumer<Integer> fn) {
        this.runMapLaterLocal.put(name, new DataRunMap(fn, max_time_mls, for_ot, for_do));
    }

    public void newLater(String name, int max_time_mls, Runnable fn) {
        this.runMapLaterLocal.put(name, new DataRunMap(fn, max_time_mls));
    }

    public void delLater(String name) {
        this.runMapLaterLocal.remove(name);
    }

    public String getNameCurrentProcess() {
        return nameProcess;
    }

    public int getOnfProcess() {
        return this.processonf;
    }

    public boolean getOnRoot() {
        return this.onRoot;
    }

    public TView[] getTView() {
        int j = 0;
        for (TView i : ThisView) {
            if (i instanceof CTView) {
                final CTView ctview = (CTView) i;
                if (ctview.getCollumn() == 0 && ctview.getRow() == 0) {
                    throw new RuntimeException("ERROR api <ConsoleApiClassMain> <getTView> : collumn == 0 | View[" + j + "]");
                }
            }
            j++;
        }
        return ThisView;
    }

    public ConsoleApiInterface api;
    public ConsoleApiInterfaceRoot apiRoot;

    public void init(byte[] byteArgs, Object[] args, ABSBashCommand bash, ListTc configList, ConsoleApiInterface ct, String nameProcess, interfaceAppMain app, ConsoleApiInterfaceRoot apiRoot, boolean onfRoot) {
        this.args = args;
        this.bashMain = bash;
        this.configList = configList;
        this.app = app;
        this.nameProcess = nameProcess;
        this.api = ct;
        this.apiRoot = apiRoot;
        this.onRoot = onfRoot;
        this.byteArgs = byteArgs;
        initSettingsPlugin();
    }
}