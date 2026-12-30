package org.bash;

import jlti.view.TDropList;
import org.example.Main;
import jlti.app.interfaceAppMain;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.IOException;

import org.openDJC.DataProgramRunnable;
import org.openDJC.openJC;

import jsee.SEE_10;

public class bashCommand extends ABSBashCommand {
    public final interfaceAppMain app;
    public final Main mainClass;
    public final openJC JCProgram;
    public final Map<String, DataProgramRunnable> ProgramRunnable;
    public final bashCommand bashMain;

    public bashCommand(bashCommand bashMain, interfaceAppMain app, Main mainClass, openJC JCProgram, Map<String, DataProgramRunnable> ProgramRunnable) {
        this.app = app;
        this.mainClass = mainClass;
        this.JCProgram = JCProgram;
        this.ProgramRunnable = ProgramRunnable;
        this.bashMain = bashMain;
    }

    @Override
    public synchronized void commandReader(String command) {
        final String[] com = command.split(" ");

        try {
            if ("shutDownNow".equals(com[0])) {
                this.mainClass.ShutDownNow();
            } else if ("reboot".equals(com[0])) {
                this.mainClass.rebootResizesProgram();
            } else if ("clear".equals(com[0])) {
                this.mainClass.ConsoleClear();
            } else if ("print".equals(com[0])) {
                final String textout = SEE_10.see10Ic200(command, 0);
                this.mainClass.ConsolePrintln(textout);
            } else if ("bash-s".equals(com[0])) {
                this.readFileBash(com[1]);
            } else if ("sleep".equals(com[0])) {
                try {
                    TimeUnit.MILLISECONDS.sleep(Long.parseLong(com[1]));
                } catch (InterruptedException e) {
                    this.mainClass.ConsolePrintErr("bash error", "<sleep>", "<InterruptedException>", e.toString());
                } catch (NumberFormatException e) {
                    this.mainClass.ConsolePrintErr("bash error", "<sleep>", "<NumberFormatException>", e.toString());
                } catch (Exception e) {
                    this.mainClass.ConsolePrintErr("bash error", "<sleep>", "<Exception>", e.toString());
                }
            } else if ("test".equals(com[0])) {
                if ("1".equals(com[1])) {
                    this.mainClass.test_1(Integer.parseInt(com[2]));
                } else if ("2".equals(com[1])) {
                    this.mainClass.ConsolePrintMenu001("test 2", new String[]{"text 1", "text 2", " ", "..."});
                }
            } else if ("apls".equals(com[0])) {
                final boolean onf = Boolean.parseBoolean(com[1]);
                this.mainClass.onfModeApls(onf, Integer.parseInt(com[2]));
            } else if ("help".equals(com[0])) {
                this.mainClass.OutHelpInfo();
            } else if ("jc".equals(com[0])) {
                if ("run-d".equals(com[1])) {
                    //jgtc jc [new name process] [path jar] [root true/false]
                    JCProgram.RunOpenJC(com[2], "dir0/program/" + com[3], Boolean.parseBoolean(com[4]), app, bashMain, new openJC.RunOpenJCRunType(openJC.RunOpenJCRunType.DISK), JCProgram);
                } else if ("run-i".equals(com[1])) {
                    JCProgram.RunOpenJC(com[2], com[2], true, app, bashMain, new openJC.RunOpenJCRunType(openJC.RunOpenJCRunType.IN), JCProgram);
                } else if ("ljc".equals(com[1])) {
                    //out list
                    //jgtc ljc
                    JCProgram.forEachListJC();
                } else if ("cjc".equals(com[1])) {
                    //jgtc cjc [name process] [command]
                    JCProgram.outCommandIn(com[2], com, this.ProgramRunnable);
                } else if ("hjc".equals(com[1])) {
                    //out info pro jc
                    JCProgram.outHelpJc();
                } else if ("sdjc".equals(com[1])) {
                    //shutdown process sdjc [name]
                    JCProgram.ShutDownNowJC(com[2], this.ProgramRunnable);
                } else if ("kjc".equals(com[1])) {
                    //set onf read keyboard a process
                    JCProgram.setONFReadKeyBoardJC(Boolean.parseBoolean(com[3]), com[2]);
                } else if ("kajc".equals(com[1])) {
                    //set onf auto read keyboard or all time read
                    JCProgram.setONFAutoReadKeyboard(Boolean.parseBoolean(com[3]), com[2]);
                } else if ("psjc".equals(com[1])) {
                    final TDropList listGraphicsProgram = (TDropList) app.getClass(5);
                    final TDropList.createList listGP = (TDropList.createList) listGraphicsProgram.getArgs()[3];
                    Map<String, Integer> listIINGP = new HashMap<>();
                    Integer j = 0;
                    for (String i : listGP.readList()) {
                        listIINGP.put(i, j);
                        j++;
                    }
                    if (listIINGP.containsKey(com[2])) {
                        listGraphicsProgram.setPositionString(com[2]);
                        this.mainClass.app.setCursorCoordKeyboard(0, 0);
                        this.mainClass.resetNewCurrentWidget();
                    } else {
                        this.mainClass.ConsolePrintErr("command jgtc JC", "error psjc", "for 2 args");
                    }
                } else if ("ehjc".equals(com[1])) {
                    JCProgram.setOnfLoopEventHandler(com[2], Boolean.parseBoolean(com[3]));
                } else {
                    this.mainClass.ConsolePrintErr("command jgtc JC", "not command", com.toString(), "", "write command [jc hjc]");
                }
            } else if ("".equals(com[0])) {

            } else {
                this.mainClass.ConsolePrintErr("command jgtc", "not command", com.toString(), "", "write command [jgtc help]");
            }
        } catch (ArrayIndexOutOfBoundsException e) {
            this.mainClass.ConsolePrintErr("command jgtc", "eventCommand <0>", "error conf command", "<ArrayIndexOutOfBoundsException>", "out e > ", e.toString());
        } catch (Exception e) {
            this.mainClass.ConsolePrintErr("command jgtc", "<Exception>", "out e > ", e.toString());
        }
    }

    @Override
    public synchronized void commandListReader(String[] list) {
        for (String i : list) {
            commandReader(i);
        }
    }

    @Override
    public synchronized void readFileBash(String path) {
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;

            while ((line = reader.readLine()) != null) {
                commandReader(line);
            }
        } catch (IOException e) {
            this.mainClass.ConsolePrintErr("bash error", "readFileCommand", "<IOException>", e.toString());
        } catch (Exception e) {
            this.mainClass.ConsolePrintErr("bash error", "readFileCommand", "<Exception>", e.toString());
        }
    }
}
