package org.openDJC;

import api.com.ConsoleApiClassMain;
import jlti.annotation.Overload;
import jlti.app.interfaceAppMain;
import jlti.util.Time;
import jlti.view.TDropList;
import jlti.view.TView;
import jtc.reader.ListTc;
import org.example.Main;
import org.bash.bashCommand;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;

public final class openJC {
    private final interfaceAppMain app;
    private final Main This;
    public final Map<String, DataProgramRunnable> ProgramRunnable;
    private final ListTc ConfigList;
    private final Object MainClassSync;

    public openJC(Object MainClassSync, interfaceAppMain app, Map<String, DataProgramRunnable> ProgramRunnable, ListTc ConfigList) {
        this.MainClassSync = MainClassSync;
        this.app = app;
        this.This = (Main) MainClassSync;
        this.ProgramRunnable = ProgramRunnable;
        this.ConfigList = ConfigList;
        this.load();
    }

    private void load() {
        this.app.later(() -> {
            boolean ifControllerMain = false;
            if (ProgramRunnable.containsKey("controllerMain")) {
                final String nameN = ((TDropList)app.getClass(5)).readPositionString();
                if ("controllerMain".equals(nameN)) {
                    ifControllerMain = true;
                }
            }

            for (Map.Entry<String, DataProgramRunnable> i : ProgramRunnable.entrySet()) {
                if (i.getValue() != null) {
                    final DataProgramRunnable data = i.getValue();
                    final ConsoleApiClassMain plugin = data.program;
                    if (plugin != null) {
                        if (plugin.getOnfProcess() == 0) {
                            plugin.onDisabled();
                            This.delProgramRunnable(data.nameProcess);

                            if (plugin.onfGraphics) {
                                This.delFlagInDropList(data.nameProcess);
                                This.terminalOnfUI(true);
                            }

                            for (int j = 31; j < 96; j++) {
                                app.del(j);
                            }

                            if (ifControllerMain) {
                                final TDropList listProgramJC = (TDropList) app.getClass(5);
                                listProgramJC.setPositionString("controllerMain");
                            }
                            app.setReset(2);

                            break;
                        }
                    }
                }
            }
        }, 10, 32);
    }

    /**
     *
     * @param n name
     * @param i boolean
     * @return if all on to 0 else -1
     */
    public synchronized int setOnfLoopEventHandler(String n, boolean i) {
        if (ProgramRunnable.containsKey(n)) {
            final DataProgramRunnable data = ProgramRunnable.get(n);
            if (data != null) {
                data.onfLoop = i;
            } else {
                This.ConsolePrintErr("Error openJC", "setOnfLoopEventHandler", "not process > " + n);
                return -1;
            }
        } else {
            return -1;
        }
        return 0;
    }

    public synchronized void outHelpJc() {
        String[] listout = new String[JCHelpList.jchelp.length + 2];
        int edi = 2;

        listout[0] = "nm | key | readKeyboard";
        listout[1] = "-".repeat(This.ccWidth);

        for (String i : JCHelpList.jchelp) {
            listout[edi] = i;
            edi++;
        }

        this.This.ConsolePrintMenu001("JC info", listout);
    }

    public synchronized void ShutDownNowJC(String name, Map<String, DataProgramRunnable> list) {
        final DataProgramRunnable i = list.get(name);
        if (i != null) {
            i.program.shutDownNow();
        } else {
            This.ConsolePrintErr("Error openJC", "ShutDownNowJC", "not process > " + name);
        }
    }

    public synchronized void outCommandIn(String name, String[] command, Map<String, DataProgramRunnable> list) {
        StringBuilder out = new StringBuilder();
        for (int j = bashCommand.getOtKeyBoard(command, "cjc") + 2; j < command.length; j++) {
            out.append(command[j]).append(' ');
        }
        final DataProgramRunnable i = list.get(name);
        if (i != null) {
            i.program.ConsoleCallCommand(out.toString());
        } else {
            This.ConsolePrintErr("Error openJC", "outCommandIn", "not process > " + name);
        }
    }

    public synchronized void forEachListJC() {
        String[] listout = new String[this.ProgramRunnable.size() + 2];
        int edi = 2;

        listout[0] = "nm | key | time-start | readKeyboard | root  | loop | AutoKeyBoard ";
        listout[1] = "-".repeat(This.ccWidth);

        int nm = 0;
        for (Map.Entry<String, DataProgramRunnable> i : this.ProgramRunnable.entrySet()) {
            final DataProgramRunnable data = i.getValue();
            if (data != null) {
                listout[edi] = String.format("%d  | %s | [%s] | %b | %b | %b | %b", nm, i.getKey(), data.time_hms, data.onReadKeyboard, data.onfRoot, data.onfLoop, data.onfKeyboardMode);
                nm++;
                edi++;
            }
        }

        this.This.ConsolePrintMenu001("Info Program JC", listout);
    }

    public synchronized void setONFReadKeyBoardJC(boolean onf, String name) {
        final DataProgramRunnable i = this.ProgramRunnable.get(name);
        if (i != null) {
            i.onReadKeyboard = onf;
        } else {
            This.ConsolePrintErr("Error openJC", "setONFReadKeyBoardJC", "not process > " + name);
        }
    }

    public synchronized void setONFAutoReadKeyboard(boolean onf, String name) {
        final DataProgramRunnable i = this.ProgramRunnable.get(name);
        if (i != null) {
            i.onfKeyboardMode = onf;
        } else {
            This.ConsolePrintErr("Error openJC", "setONFAutoReadKeyboard", "not process > " + name);
        }
    }

    public static class RunOpenJCRunType {
        public final static int IN = 0;
        public final static int DISK = 1;

        protected final int typeOnf;

        public RunOpenJCRunType(int typeOnf) {
            this.typeOnf = typeOnf;
        }
    }

    public synchronized void RunOpenJC(String nameProcess, String path, final boolean onfSudo, interfaceAppMain app, bashCommand bashMain, RunOpenJCRunType typeRun, openJC JCProgram) {
        try {
            final Class<?> loadedClass;
            if (typeRun.typeOnf == RunOpenJCRunType.DISK) {
                File file = new File(path);
                URLClassLoader classLoader = new URLClassLoader(new URL[]{file.toURI().toURL()});

                loadedClass = classLoader.loadClass("com.example.plugin");
            } else if (typeRun.typeOnf == RunOpenJCRunType.IN) {
                if (This.ProgramRunnable.containsKey(nameProcess)) {
                    This.ConsolePrintErr("openJC", "error in create process run-in program", "critical runnable one time two process");
                    return;
                }
                loadedClass = Class.forName(String.format("org.programIn.%s.MainPlugin", nameProcess));
            } else {
                this.This.ConsolePrintErr("Error openJC", "RunOpenJC", "typeRun.typeOnf != In and DISK", "return -1");
                return;
            }
            if (ConsoleApiClassMain.class.isAssignableFrom(loadedClass)) {
                final ConsoleApiClassMain plugin = (ConsoleApiClassMain) loadedClass.getDeclaredConstructor().newInstance();

                final DataProgramRunnable data = This.setProgramRunnable(nameProcess, plugin, onfSudo);
                if (onfSudo) {
                    plugin.init(data.argsByte, new Object[] {JCProgram, MainClassSync}, bashMain, ConfigList, This, nameProcess, app, This, true);
                } else {
                    plugin.init(data.argsByte, new Object[] {0}, null, null, This, nameProcess, null, null, false);
                }
                plugin.onEnabled();

                if (plugin.onfGraphics) {
                    this.This.newFlagInDropList(plugin.getNameCurrentProcess());
                }
            } else {
                This.ConsolePrintErr("openJC", "error struct program jar", "error in not abstract class in main class");
            }
        } catch (IOException e) {
            This.ConsolePrintErr("openJC", "error open jar program", "out e >", e.toString());
        } catch (ClassNotFoundException e) {
            This.ConsolePrintErr("openJC", "error struct program jar", "out e >", e.toString());
        } catch (NoSuchMethodException | SecurityException e) {
            This.ConsolePrintErr("openJC", "error in java", "<NoSuchMethodException>", "<SecurityException>", "out e > ", e.toString());
        } catch (InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException e) {
            This.ConsolePrintErr("openJC", "error in java", "<InstantiationException>", "<IllegalAccessException>", "<IllegalArgumentException>", "<InvocationTargetException>", "out e > ", e.toString());
        } catch (Exception e) {
            This.ConsolePrintErr("openJC", "out Exception Error", "<Exception>", "out e >", e.toString());
        }
    }
}
