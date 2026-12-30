package org.example;

import jlti.app.interfaceAppMain;
import jlti.view.*;
import jlti.util.Color.colorANSI;
import jlti.util.Time;
import jlti.io.keyboardOutput.keyboardListener;
import jlti.io.keyboardOutput.keyboardCode;

import api.com.ConsoleApiClassMain;
import api.com.ConsoleApiInterface;
import api.com.ConsoleApiInterfaceRoot;
import api.io.keyboard.keyboardListenerApi;
import org.openDJC.DataProgramRunnable;
import org.openDJC.openJC;
import org.bash.bashCommand;
import org.annotation.meta.ConstMetaData;
import org.annotation.meta.ConstMetaInfoField;

import jtc.writer.instructions.saveInFile;
import jtc.writer.newFile;
import jtc.writer.saveFile;
import jtc.reader.readFile;
import jtc.reader.ListTc;

import java.util.Map;
import java.util.HashMap;

import cpwm.ControllerClassPower;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * © ReallocX686
 * <p>i539/i686 2026-2027</p>
 * <p>project all free</p>
 */
public final class Main extends pluginFn implements ConsoleApiInterface, ConsoleApiInterfaceRoot {
    /*
    later app in
        system later 32-63 (31)
            -later 32 = system for each list program process jar, while process  on / off ? [time sleep 10 ml/s]
            -later 33 = system time later [time sleep 1000 ml/s]
            -later 63 = system process in method this.ShutDownNow()
            -later 64 = system mode apls
            -later 65 = system later eventhandler program jar
     widget app in
        app widget 32 - 95 (64)
     */

    public static void main(String[] args) {
        Main m = new Main();
    }

    public Main() {
        super();

        String pathInStatic = null;
        try {
            Path codePath = Paths.get(
                    Main.class
                            .getProtectionDomain()
                            .getCodeSource()
                            .getLocation()
                            .toURI()
            );
            pathInStatic = (Files.isRegularFile(codePath) ? codePath.getParent() : codePath).toString();
        } catch (URISyntaxException e) {
            e.printStackTrace();
        }

        MainControllerPower = new ControllerClassPower("system/config/bin/0x0000.bin");
        MainControllerPower.writeConfigPower(ControllerClassPower.C_ON);

        try {
            ConfigFile = new readFile(standartPathConfigUI);
            ConfigList = new ListTc(ConfigFile);
        } catch (Exception e) {
            new newFile(standartPathConfigUI, saveInFile.STANDART);
            ConfigFile = new readFile(standartPathConfigUI);
            ConfigList = new ListTc(ConfigFile);
            ConfigList.newClass("resizes");
            ConfigList.saveInt("resizes", "minWidth", 120);
            ConfigList.saveInt("resizes", "minHeight", 30);
            ConfigList.saveBoolean("resizes", "onfResizeAuto", true);
            ConfigList.saveInt("resizes", "currentWidth", 80);
            ConfigList.saveInt("resizes", "currentHeight", 40);
            ConfigList.newClass("console");
            ConfigList.saveInt("console", "maxBufferConsole", 100);
            ConfigList.newClass("main");
            ConfigList.saveString("main", "dateCreate", dateCreate);
            ConfigList.saveString("main", "dateReliase", dateReriase);
            ConfigList.saveString("main", "versionProgram", versionProgram);
            ConfigList.saveInt("main", "build", buildStatic);
            ConfigList.newClass("pathConfig");
            ConfigList.saveBoolean("pathConfig", "autoGetPath", true);
            ConfigList.saveString("pathConfig", "path", "null");
            new saveFile(standartPathConfigUI, ConfigFile);
        }

        try {
            for (String i : ConfigList.listVar("resizes")) {
                System.out.printf("class resizes | %s | %s\n", i, ConfigList.readObject("resizes", i));
            }
            for (String i : ConfigList.listVar("console")) {
                System.out.printf("class console | %s | %s\n", i, ConfigList.readObject("console", i));
            }
            for (String i : ConfigList.listVar("main")) {
                System.out.printf("class main | %s | %s\n", i, ConfigList.readObject("main", i));
            }
            for (String i : ConfigList.listVar("pathConfig")) {
                System.out.printf("class pathConfig | %s | %s\n", i, ConfigList.readObject("pathConfig", i));
            }
        } catch (Exception e) {
            System.out.printf("Error Critical reader config in output print\nfor X 3\n Exception -> \n  %s\n", e.getMessage());
            System.exit(0);
        }
        maxBufferConsole = ConfigList.readInt("console", "maxBufferConsole");
        Time.sleepml(100);

        stack.put("onfModeApls", false);
        app = new interfaceAppMain();
        app.init(128, 1, interfaceAppMain.modeIO.GPM, new interfaceAppMain.resizeWindow(ConfigList.readBoolean("resizes", "onfResizeAuto"), ConfigList.readInt("resizes", "currentWidth"), ConfigList.readInt("resizes", "currentHeight")));
        app.setCursorCoordKeyboard(1, 0);
        JCProgram = new openJC(this, app, ProgramRunnable, ConfigList);
        bashMain = new bashCommand(bashMain, app, this, JCProgram, ProgramRunnable);
        if (ConfigList.readBoolean("pathConfig", "autoGetPath")) {
            pathMainIn = pathInStatic;
        } else {
            pathMainIn = ConfigList.readString("pathConfig", "path");
        }
        if (ConfigList.readBoolean("resizes", "onfResizeAuto")) {
            cWidth = app.getWidth();
            cHeight = app.getHeight();
        } else {
            cWidth = ConfigList.readInt("resizes", "currentWidth");
            cHeight = ConfigList.readInt("resizes", "currentHeight");
        }
        ccWidth = cWidth - 10;
        if (cWidth < minWidth || cHeight < minHeight) {
            ConsolePrintErr("load process error", "window < min resize");
            app.later(this::ShutDownNow, 100, 0, 63);
        }
        init(app);
        loadG();

        app.later(() -> {
            for (Map.Entry<String, DataProgramRunnable> i : ProgramRunnable.entrySet()) {
                DataProgramRunnable data = i.getValue();
                if (data.onfLoop) {
                    ConsoleApiClassMain api = data.program;
                    api.loop();
                }
            }
        }, 1, 65);

        bashMain.readFileBash("system/config/init/init.bash");
        app.run(2);
    }

    //const meta data
    @ConstMetaInfoField(gets = "Mian.java", info = "main var date created project", numberList = {1, 2, 3})
    @ConstMetaData(gets = "Main.java", numerate = 1)
    public static final int dataCreateDayStaticMain = 19;
    @ConstMetaData(gets = "Main.java", numerate = 2)
    public static final int dataCreateMonthStaticMain = 9;
    @ConstMetaData(gets = "Main.java", numerate = 3)
    public static final int dataCreateYearStaticMain = 2026;

    //build date time
    public static final int yearsStaticMain = 2026;
    public static final int monthStaticMain = 12;
    public static final int dayStaticMain = 30;
    public static final int numberVersion01 = 1;
    public static final int numberVersion02 = 0;
    public static final int numberVersion03 = 0;

    public static final String versionProgram = String.format("%d.%d.%d", numberVersion01, numberVersion02, numberVersion03);
    public static final String dateCreate = String.format("%02d.%02d.%02d", dataCreateDayStaticMain, dataCreateMonthStaticMain, dataCreateYearStaticMain);
    public static final String dateReriase = String.format("%02d.%02d.%02d", dayStaticMain, monthStaticMain, yearsStaticMain);
    public static final int buildStatic = (((539 + 686 + 16) + yearsStaticMain) + ((monthStaticMain * dayStaticMain) + (numberVersion01 + numberVersion02 + numberVersion03)));

    public static final String standartPathConfigUI = "system/config/conf/config.jtc";
    public final Map<String, Object> stack = new HashMap<>(8);

    public static final int minWidth = 20;
    public static final int minHeight = 20;
    public static int maxBufferConsole;
    public int cWidth, cHeight;
    public int ccWidth;

    public bashCommand bashMain;
    public final openJC JCProgram;
    public final interfaceAppMain app;
    public final Map<String, DataProgramRunnable> ProgramRunnable = new HashMap<>();
    public ListTc ConfigList;
    public readFile ConfigFile;
    public final ControllerClassPower MainControllerPower;
    public String pathMainIn;

    private int currentString = 0;

    @Override
    public synchronized void rebootResizesProgram() {
        app.RebootResizeInfo();
        cWidth = app.getWidth();
        cHeight = app.getHeight();
        app.setReset(2);
    }

    private void loadG() {
        TFrame mainFrame = new TFrame();
        mainFrame.setAll(" JGTC (JavaGraphicsTerminalCommand) v-" + versionProgram + " ", 0, 0, colorANSI.BLUE, colorANSI.WHITE, cWidth - 2, cHeight - 2, TFrame.frameWindowOnf.windowAndText, TFrame.frameStyle.line);
        app.add(mainFrame, 0);

        TEntryText Console = new TEntryText();
        Console.setAll("", 1, 1, -10, -10, cWidth - 4, cHeight - 4, colorANSI.BLACK, colorANSI.WHITE);
        app.add(Console, 1);

        TScrollBar scrollbarConsole = new TScrollBar();
        scrollbarConsole.setAll(Console.getWidth() + 1, 1, 3, 0, cHeight - 4, TScrollBar.TypeOrient.VERTICAL, colorANSI.BLACK, colorANSI.WHITE, 1);
        app.add(scrollbarConsole, 2);

        TEntry input = new TEntry();
        input.setAll("", 1, cHeight - 3, 1, 0, colorANSI.BLACK, colorANSI.WHITE, cWidth - 10, -1);
        app.add(input, 3);

        TButton enterButton = new TButton();
        enterButton.setAll(" enter", input.getWidth() + 1, cHeight - 3, 2, 0, 7, 1, colorANSI.GREEN, colorANSI.WHITE, -1);
        app.add(enterButton, 4);

        scrollbarConsole.isEnterClick(() -> Console.setOnfAutoDown(false));
        scrollbarConsole.isLeaveClick(() -> Console.setOnfAutoDown(true));
        scrollbarConsole.isPressedWhile(() -> Console.setPrintOtY(scrollbarConsole.getCurrentCursor()));

        enterButton.isPressedClick(() -> {
            ConsolePrintf("\033[92m[%s]\033[0m $ > %s", Time.timeFormat("HH:mm:ss"), input.getText());
            app.setCursorCoordKeyboard(1, 0);
            ConsoleCallCommandIN(input.getText());
            input.setText("");
        });

        TDropList listGraphicsProgram = new TDropList();
        TDropList.createList listDrop = new TDropList.createList(1);
        listDrop.add("tml", 0);
        listGraphicsProgram.setAll(2, 0, 0, 0, 15, colorANSI.BLUE, colorANSI.WHITE, listDrop);
        listGraphicsProgram.isLeaveIfExit(this::resetNewCurrentWidget);
        app.add(listGraphicsProgram, 5);

        TLabel lblDateTimeOut = new TLabel();
        lblDateTimeOut.setAll("[--.--.-- | --:--:--]", 2, cHeight - 2, colorANSI.BLUE, colorANSI.WHITE, 23, -1);
        app.add(lblDateTimeOut, 6);
        app.later(() -> lblDateTimeOut.setText(String.format("[%s]", Time.timeFormat("dd.MM.yyyy | HH:mm:ss"))), 100, 33);

        keyboardListener key = new keyboardListener() {
            @Override
            public void PressedDoView(int[] code) {
                if (keyboardCode.equals(code, keyboardCode.F1)) {
                    ShutDownNow();
                } else if (keyboardCode.equals(code, keyboardCode.F2)) {
                    Reboot();
                } else if (keyboardCode.equals(code, keyboardCode.F3)) {
                    rebootResizesProgram();
                }

                for (Map.Entry<String, DataProgramRunnable> i : ProgramRunnable.entrySet()) {
                    final DataProgramRunnable data = i.getValue();
                    if (data != null) {
                        if (data.onReadKeyboard) {
                            if (data.argsByte[0] == (byte)1 || data.onfKeyboardMode) {
                                final keyboardListenerApi k = data.program.getKeyboardListenerApi();
                                if (k != null) {
                                    k.isPressed(code);
                                }
                            }
                        }
                    }
                }
            }

            @Override
            public void PressedEndView(int[] code) {

            }

            @Override
            public void WhileDoView(int[] code) {
                final String nameCurrentOpenGraphics = listGraphicsProgram.readPositionString();
                if (nameCurrentOpenGraphics != null) {
                    if (!nameCurrentOpenGraphics.equals("tml")) {
                        for (Map.Entry<String, DataProgramRunnable> i : ProgramRunnable.entrySet()) {
                            if (i.getKey().equals(nameCurrentOpenGraphics)) {
                                i.getValue().argsByte[0] = (byte) 1;
                            } else {
                                i.getValue().argsByte[0] = (byte) 0;
                            }
                        }
                    }
                }
            }

            @Override
            public void WhileEndView(int[] code) {

            }
        };
        this.app.setKeyboardListener(key);

        ConsoleClear();
        ConsolePrintln(String.format("console JGTC (JavaGraphicsTerminalCommand) - %sv", versionProgram));
        ConsoleNewString();
        if (cWidth < 80 || cHeight < 24) {
            ConsolePrintErr("JGTC", "error resizes terminal window", "min width = 80", "min height = 24");
        }
    }

    @Override
    public synchronized void resetSaveCurrentJC() {
        final TDropList listGraphicsProgram =(TDropList) app.getClass(5);
        final int out = listGraphicsProgram.readPositionInt();
        final String outName = listGraphicsProgram.readPositionString();

        if (out != 0) {
            if (ProgramRunnable.containsKey(outName)) {
                final DataProgramRunnable pluginDataRunnable = ProgramRunnable.get(outName);
                final ConsoleApiClassMain plugin = pluginDataRunnable.program;

                if (plugin.onfGraphics) {
                    final TView[] pluginWidget = plugin.getTView();

                    for (int i = 0; i < pluginWidget.length; i++) {
                        final TView widget = pluginWidget[i];
                        if (widget != null) {
                            app.add(widget, i + 31);
                        } else {
                            app.del(i + 31);
                        }
                    }
                }
            } else {
                ConsolePrintErr("jgtc event", "not program in window mode", "name > " + outName);
            }
        }
        app.setReset(2);
    }

    @Override
    public synchronized String getPathInApp() {
        return pathMainIn;
    }

    @Override
    public synchronized void resetNewCurrentWidget() {
        final TDropList listGraphicsProgram = (TDropList) app.getClass(5);
        final int out = listGraphicsProgram.readPositionInt();
        final String outName = listGraphicsProgram.readPositionString();

        if (out != 0) {
            terminalOnfUI(false);
            if (ProgramRunnable.containsKey(outName)) {
                final DataProgramRunnable pluginDataRunnable = ProgramRunnable.get(outName);
                final ConsoleApiClassMain plugin = pluginDataRunnable.program;

                if (plugin.onfGraphics) {
                    final TView[] pluginWidget = plugin.getTView();

                    for (int i = 0; i < pluginWidget.length; i++) {
                        final TView widget = pluginWidget[i];
                        if (widget != null) {
                            app.add(widget, i + 31);
                        } else {
                            app.del(i + 31);
                        }
                    }
                }
            } else {
                ConsolePrintErr("jgtc event", "not program in window mode", "name > " + outName);
            }
        } else {
            for (int i = 0; i < 64; i++) {
                app.del(i + 31);
            }
            terminalOnfUI(true);
        }
        app.setReset(2);
    }

    @Override
    public synchronized void ConsoleSetCoordinateCursorADM(int x, int y) {
        app.setCursorCoordKeyboardADM(x, y);
    }

    @Override
    public synchronized void ConsoleSetCoordinateCursor(int x, int y) {
        app.setCursorCoordKeyboard(x, y);
    }

    @Override
    public synchronized int getCursorX() {
        return app.returnCollumn();
    }

    @Override
    public synchronized int getCursorY() {
        return app.returnRow();
    }

    @Override
    public synchronized void terminalOnfUI(boolean i) {
        final TEntryText terminalEntryText = (TEntryText) app.getClass(1);
        final TScrollBar terminalScrollBar = (TScrollBar) app.getClass(2);
        final TEntry terminalEntryIn = (TEntry) app.getClass(3);
        final TButton terminalButtonEnter = (TButton) app.getClass(4);

        terminalEntryText.setOnfMain(i);
        terminalScrollBar.setOnfMain(i);
        terminalEntryIn.setOnfMain(i);
        terminalButtonEnter.setOnfMain(i);

        app.setOnfView(i, terminalEntryIn);
        app.setOnfView(i, terminalButtonEnter);
        app.setOnfView(i, terminalScrollBar);
    }

    @Override
    public synchronized void onfModeApls(boolean onf, int tms) {
        if (onf) {
            if (!(boolean)this.stack.get("onfModeApls")) {
                app.later(() -> {
                    for (TView i : app.entity) {
                        if (i != null) {
                            int bg = colorANSI.customColor.randomColor().readColor();
                            int fg = (colorANSI.customColor.randomColor().readColor() + 1) % 7;
                            i.setBg(colorANSI.customColor.set(bg));
                            i.setFg(colorANSI.customColor.set(fg));
                        }
                    }
                }, tms, 64);
            }
        } else {
            if ((boolean)this.stack.get("onfModeApls")) {
                app.laterDel(64);
            }
        }
        this.stack.put("onfModeApls", onf);
    }

    public DataProgramRunnable setProgramRunnable(String name, ConsoleApiClassMain i, boolean root) {
        this.ProgramRunnable.put(name, new DataProgramRunnable(false, root, i, true, name, true, Time.timeFormat("HH:mm:ss"), Time.timeFormat("dd.MM.yyyy")));
        return this.ProgramRunnable.get(name);
    }

    public void delProgramRunnable(String name) {
        this.ProgramRunnable.remove(name);
    }

    private void ConsoleCallCommandIN(String com) {
        bashMain.commandReader(com);
    }

    @Override
    public synchronized void newFlagInDropList(String name) {
        final TDropList graphicsDropList = (TDropList) app.getClass(5);
        final Object[] argsList = graphicsDropList.getArgs();
        final TDropList.createList dropList = (TDropList.createList) argsList[3];
        final int in = dropList.readList().length + 1;
        dropList.realloc(in);
        dropList.add(name, in - 1);
    }

    @Override
    public synchronized void delFlagInDropList(String name) {
        final TDropList graphicsDropList = (TDropList) app.getClass(5);
        final Object[] argsList = graphicsDropList.getArgs();
        final TDropList.createList dropList = (TDropList.createList) argsList[3];
        graphicsDropList.setCurrentCursor(0);
        dropList.delItems(name);
        dropList.clearList();
        graphicsDropList.setRes(true);
    }

    @Override
    public synchronized int setCurrentFlagIfIn(String name) {
        final TDropList graphicsDropList = (TDropList) app.getClass(5);
        final Object[] argsList = graphicsDropList.getArgs();
        final TDropList.createList dropList = (TDropList.createList) argsList[3];

        int j = -1;
        for (int i = 0; i < dropList.readList().length; i++) {
            if (name.equals(dropList.list[i])) {
                j = i;
                break;
            }
        }
        if (j == -1) return -1;
        graphicsDropList.setCurrentCursor(j);

        return 0;
    }

    private void printlnS(Object t) {
        System.out.println("\033[2J\033[H");
        System.out.println(t);
    }

    private void printlnSE(Object t) {
        System.out.println("\033[2J\033[H");
        System.out.println(t);
        System.exit(0);
    }

    @Override
    public synchronized String CurrentVersion() {
        return versionProgram;
    }

    @Override
    public synchronized void ConsoleEntryInputType(char c) {
        final TEntry input = (TEntry) app.getClass(3);
        input.setCharInputOut(c);
    }

    @Override
    public synchronized void ConsolePrintMenu001(String name, String[] list) {
        ConsoleNewString();

        ConsolePrintf("+%s+", "-".repeat(ccWidth));
        ConsolePrintf("|%s%s|", name, " ".repeat(ccWidth - name.length()));
        ConsolePrintf("+%s+", "-".repeat(ccWidth));
        for (String i : list) {
            if (i == null) i = "null";
            ConsolePrintf("|%s|", i);
        }
        ConsolePrintf("+%s+", "-".repeat(ccWidth));

        ConsoleNewString();
    }

    @Override
    public synchronized void ConsolePrintErr(String errnm, String... text) {
        ConsoleNewString();
        ConsolePrintln("\033[95m ERROR > " + errnm + " < \033[91m");
        for (final String i : text) {
            ConsolePrintln("     > " + i + " < ");
        }
        ConsolePrintln("\033[95m ERROR Endl");
        ConsolePrintln("\033[0m");
    }

    @Override
    public synchronized void ConsolePrintf(String text, Object... obj) {
        ConsolePrintln(String.format(text, obj));
    }

    @Override
    public synchronized void ConsolePrintln(String text) {
        final TEntryText tEntryText = (TEntryText) app.getClass(1);
        final TScrollBar scrollBarConsole = (TScrollBar) app.getClass(2);
        if (currentString >= tEntryText.getHeight() - 2 && currentString < maxBufferConsole) {
            scrollBarConsole.setDo(currentString - tEntryText.getHeight() + 2);
            scrollBarConsole.setCurrentCursor(currentString - tEntryText.getHeight() + 2);
        } else if (currentString >= maxBufferConsole) {
            scrollBarConsole.setDo(maxBufferConsole);
            scrollBarConsole.setCurrentCursor(maxBufferConsole);
        }
        currentString++;
        tEntryText.setOnfAutoDown(false);
        StringBuilder out = new StringBuilder(text);
        out.setLength(tEntryText.getWidth());
        tEntryText.insertTextAndDel(out.toString() + '\n', maxBufferConsole);
        if (text.length() > tEntryText.getWidth()) {
            out = new StringBuilder(text);
            out.delete(0, tEntryText.getWidth());
            ConsolePrintln(out.toString());
        }
        tEntryText.setOnfAutoDown(true);
    }

    @Override
    public synchronized void ConsoleClear() {
        final TEntryText tEntryText = (TEntryText) app.getClass(1);
        final TScrollBar scrollBarConsole = (TScrollBar) app.getClass(2);
        tEntryText.setText("");
        scrollBarConsole.setCurrentCursor(0);
        scrollBarConsole.setDo(1);
        currentString = 0;
    }

    @Override
    public synchronized void ConsoleNewString() {
        ConsolePrintln("");
    }

    @Override
    public synchronized void ShutDownNow() {
        ConsolePrintf("\033[95m shutDownNow [%s] \033[0m", Time.timeFormat("HH:mm:ss"));
        MainControllerPower.writeConfigPower(ControllerClassPower.C_OFF);

        for (Map.Entry<String, DataProgramRunnable> i : ProgramRunnable.entrySet()) {
            final DataProgramRunnable data = i.getValue();
            if (data != null) {
                ConsolePrintf("shutDownNow Process -> %s", i.getKey());
                data.program.shutDownNow();
            }
        }
        app.later(this.app::shutDownNow, 100, 0, 63);
    }

    @Override
    public synchronized void Reboot() {
        ConsolePrintf("\033[95m Reboot [%s] \033[0m", Time.timeFormat("HH:mm:ss"));
        MainControllerPower.writeConfigPower(ControllerClassPower.C_REBOOT);

        for (Map.Entry<String, DataProgramRunnable> i : ProgramRunnable.entrySet()) {
            final DataProgramRunnable data = i.getValue();
            if (data != null) {
                ConsolePrintf("Reboot Process -> %s", i.getKey());
                data.program.shutDownNow();
            }
        }
        app.later(this.app::shutDownNow, 100, 0, 63);
    }

    @Override
    public synchronized void ShutDownNowOs() {
        ConsolePrintf("\033[95m shutDownNow OS [%s] \033[0m", Time.timeFormat("HH:mm:ss"));
        MainControllerPower.writeConfigPower(ControllerClassPower.C_SHUTDOWN_OS);

        for (Map.Entry<String, DataProgramRunnable> i : ProgramRunnable.entrySet()) {
            final DataProgramRunnable data = i.getValue();
            if (data != null) {
                ConsolePrintf("shutDownNow OS Process -> %s", i.getKey());
                data.program.shutDownNow();
            }
        }
        app.later(this.app::shutDownNow, 100, 0, 63);
    }

    @Override
    public synchronized void RebootOs() {
        ConsolePrintf("\033[95m Reboot OS [%s] \033[0m", Time.timeFormat("HH:mm:ss"));
        MainControllerPower.writeConfigPower(ControllerClassPower.C_REBOOT_OS);

        for (Map.Entry<String, DataProgramRunnable> i : ProgramRunnable.entrySet()) {
            final DataProgramRunnable data = i.getValue();
            if (data != null) {
                ConsolePrintf("Reboot OS Process -> %s", i.getKey());
                data.program.shutDownNow();
            }
        }
        app.later(this.app::shutDownNow, 100, 0, 63);
    }

    public void OutHelpInfo() {
        final String[] out = new String[] {
                "nm | command   | runnable",
                "-".repeat(ccWidth),
                "1  | exit      | shutDownNow",
                "2  | reboot    | reboot UI",
                "3  | test [n]  | run test",
                "4  | JC in hjc | out help JC",
                "5  | info [n]  | out info"
        };

        ConsolePrintMenu001("help info jgtc command", out);
    }

    //test console

    public void test_1(int max) {
        int[] i = {0, max};
        app.later(() -> {
            ConsolePrintln(String.format("st - %d", i[0]));
            i[0]++;
            if (i[0] == i[1]) {
                app.laterDel(0);
            }
        }, 10, 0);
    }
}