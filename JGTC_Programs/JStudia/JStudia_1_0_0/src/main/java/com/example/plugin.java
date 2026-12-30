package com.example;

import api.com.ConsoleApiClassMain;
import api.io.keyboard.keyboardListenerApi;

import jlti.util.text.CharLine;
import jlti.view.*;
import jlti.util.Color.colorANSI;
import jlti.io.keyboardOutput.keyboardCode;

import java.util.*;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * ThisView:
 *  59 - 63v = dialog window
 *  0 - fon
 *  1 - exit btn
 *  2 - reboot
 *  3 -
 *  4 -
 *  5 -
 *  6 -
 *  7 -
 *  8 -
 *  9 -
 *  10 - main entry
 *  11 -
 *  12 -
 *  13 -
 *  14 -
 *  15 - outPathFileList
 */

public final class plugin extends ConsoleApiClassMain {
    @Override
    public void initSettingsPlugin() {
        onfGraphics = true;
    }

    private volatile Consumer<dialogWindowCurrents> isPressedCancelDialogWindow = (i) -> {};
    private volatile Consumer<dialogWindowCurrents> isPressedNextDialogWindow = (i) -> {};
    private volatile boolean WindowDialogOpens = false;

    private enum dialogWindowCurrents {
        ONOFF,
        WARNING,
        INPUT,
        INPUT_TWO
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

    private void createWindowDialogONIOFF(String name, String textV) {
        if (!WindowDialogOpens) {
            final int oldCursorX = api.getCursorX();
            final int oldCursorY = api.getCursorY();

            final int srX = (api.ConsoleGetWidth() / 2) / 2;
            final int srY = (api.ConsoleGetHeight() / 2) / 2;

            apiRoot.ConsoleSetCoordinateCursorADM(101, 100);
            final TFrame window = new TFrame();
            window.setAll(name, srX, srY, colorANSI.BLUE, colorANSI.WHITE, 40, 10, TFrame.frameWindowOnf.windowAndText, TFrame.frameStyle.line);
            ThisView[60] = window;
            final TEntryText outText = new TEntryText();
            outText.setAll(textV, srX + 1, srY + 1, 100, 100, 39, 5, colorANSI.BLUE, colorANSI.WHITE);
            outText.setWriterViewOnf(false);
            ThisView[61] = outText;
            final TButton btnCancel = new TButton();
            btnCancel.setAll("cancel", srX + 5, srY + 8, 101, 100, 6, 1, colorANSI.BLUE, colorANSI.WHITE, -1);
            ThisView[62] = btnCancel;
            final TButton outYes = new TButton();
            outYes.setAll(" next ", srX + 28, srY + 8, 102, 100, 6, 1, colorANSI.BLUE, colorANSI.WHITE, -1);
            ThisView[63] = outYes;

            final Runnable closeDW = () -> {
                apiRoot.ConsoleSetCoordinateCursorADM(oldCursorX, oldCursorY);
                for (int i = 59; i < 64; i++) {
                    ThisView[i] = null;
                }
                WindowDialogOpens = false;
                api.resetSaveCurrentJC();
            };

            btnCancel.isPressedClick(() -> {
                isPressedCancelDialogWindow.accept(dialogWindowCurrents.ONOFF);
                isPressedCancelDialogWindow = (i) -> {};
                closeDW.run();
            });

            outYes.isPressedClick(() -> {
                isPressedNextDialogWindow.accept(dialogWindowCurrents.ONOFF);
                isPressedNextDialogWindow = (i) -> {};
                closeDW.run();
            });

            api.resetSaveCurrentJC();
            WindowDialogOpens = true;
        }
    }

    private void createWindowDialogWarning(String name, String textV) {
        if (!WindowDialogOpens) {
            final int oldCursorX = api.getCursorX();
            final int oldCursorY = api.getCursorY();

            final int srX = (api.ConsoleGetWidth() / 2) / 2;
            final int srY = (api.ConsoleGetHeight() / 2) / 2;

            apiRoot.ConsoleSetCoordinateCursorADM(101, 100);
            final TFrame window = new TFrame();
            window.setAll(name, srX, srY, colorANSI.BLUE, colorANSI.WHITE, 40, 10, TFrame.frameWindowOnf.windowAndText, TFrame.frameStyle.line);
            ThisView[60] = window;
            final TEntryText outText = new TEntryText();
            outText.setAll(textV, srX + 1, srY + 1, 100, 100, 39, 5, colorANSI.BLUE, colorANSI.WHITE);
            outText.setWriterViewOnf(false);
            ThisView[61] = outText;
            final TButton outYes = new TButton();
            outYes.setAll(" next ", srX + 19, srY + 8, 101, 100, 6, 1, colorANSI.BLUE, colorANSI.WHITE, -1);
            ThisView[63] = outYes;

            final Runnable closeDW = () -> {
                apiRoot.ConsoleSetCoordinateCursorADM(oldCursorX, oldCursorY);
                for (int i = 59; i < 64; i++) {
                    ThisView[i] = null;
                }
                WindowDialogOpens = false;
                api.resetSaveCurrentJC();
            };

            outYes.isPressedClick(() -> {
                isPressedNextDialogWindow.accept(dialogWindowCurrents.WARNING);
                isPressedNextDialogWindow = (i) -> {};
                closeDW.run();
            });

            api.resetSaveCurrentJC();
            WindowDialogOpens = true;
        }
    }

    private void createWindowDialogInput(String name, String textV) {
        if (!WindowDialogOpens) {
            final int oldCursorX = api.getCursorX();
            final int oldCursorY = api.getCursorY();

            final int srX = (api.ConsoleGetWidth() / 2) / 2;
            final int srY = (api.ConsoleGetHeight() / 2) / 2;

            apiRoot.ConsoleSetCoordinateCursorADM(100, 100);
            final TFrame window = new TFrame();
            window.setAll(name, srX, srY, colorANSI.BLUE, colorANSI.WHITE, 40, 10, TFrame.frameWindowOnf.windowAndText, TFrame.frameStyle.line);
            ThisView[60] = window;
            final TEntry outText = new TEntry();
            outText.setAll(textV, srX + 1, srY + 1, 100, 100, colorANSI.BLUE, colorANSI.WHITE, 39, -1);
            ThisView[61] = outText;
            final TButton btnCancel = new TButton();
            btnCancel.setAll("cancel", srX + 5, srY + 8, 101, 100, 6, 1, colorANSI.BLUE, colorANSI.WHITE, -1);
            ThisView[62] = btnCancel;
            final TButton outYes = new TButton();
            outYes.setAll(" next ", srX + 28, srY + 8, 102, 100, 6, 1, colorANSI.BLUE, colorANSI.WHITE, -1);
            ThisView[63] = outYes;

            final Runnable closeDW = () -> {
                apiRoot.ConsoleSetCoordinateCursorADM(oldCursorX, oldCursorY);
                for (int i = 59; i < 64; i++) {
                    ThisView[i] = null;
                }
                WindowDialogOpens = false;
                api.resetSaveCurrentJC();
            };

            btnCancel.isPressedClick(() -> {
                isPressedCancelDialogWindow.accept(dialogWindowCurrents.INPUT);
                isPressedCancelDialogWindow = (i) -> {};
                closeDW.run();
            });

            outYes.isPressedClick(() -> {
                isPressedNextDialogWindow.accept(dialogWindowCurrents.INPUT);
                isPressedNextDialogWindow = (i) -> {};
                closeDW.run();
            });

            api.resetSaveCurrentJC();
            WindowDialogOpens = true;
        }
    }

    private void createWindowDialogInputTwo(String name, String textV, String textV2) {
        if (!WindowDialogOpens) {
            final int oldCursorX = api.getCursorX();
            final int oldCursorY = api.getCursorY();

            final int srX = (api.ConsoleGetWidth() / 2) / 2;
            final int srY = (api.ConsoleGetHeight() / 2) / 2;

            apiRoot.ConsoleSetCoordinateCursorADM(100, 100);
            final TFrame window = new TFrame();
            window.setAll(name, srX, srY, colorANSI.BLUE, colorANSI.WHITE, 40, 10, TFrame.frameWindowOnf.windowAndText, TFrame.frameStyle.line);
            ThisView[59] = window;
            final TEntry outText = new TEntry();
            outText.setAll(textV, srX + 1, srY + 1, 100, 100, colorANSI.BLUE, colorANSI.WHITE, 39, -1);
            ThisView[60] = outText;
            final TEntry outText2 = new TEntry();
            outText2.setAll(textV2, srX + 1, srY + 2, 101, 100, colorANSI.BLUE, colorANSI.WHITE, 39, -1);
            ThisView[61] = outText2;
            final TButton btnCancel = new TButton();
            btnCancel.setAll("cancel", srX + 5, srY + 8, 102, 100, 6, 1, colorANSI.BLUE, colorANSI.WHITE, -1);
            ThisView[62] = btnCancel;
            final TButton outYes = new TButton();
            outYes.setAll(" next ", srX + 28, srY + 8, 103, 100, 6, 1, colorANSI.BLUE, colorANSI.WHITE, -1);
            ThisView[63] = outYes;

            final Runnable closeDW = () -> {
                apiRoot.ConsoleSetCoordinateCursorADM(oldCursorX, oldCursorY);
                for (int i = 59; i < 64; i++) {
                    ThisView[i] = null;
                }
                WindowDialogOpens = false;
                api.resetSaveCurrentJC();
            };

            btnCancel.isPressedClick(() -> {
                isPressedCancelDialogWindow.accept(dialogWindowCurrents.INPUT_TWO);
                isPressedCancelDialogWindow = (i) -> {};
                closeDW.run();
            });

            outYes.isPressedClick(() -> {
                isPressedNextDialogWindow.accept(dialogWindowCurrents.INPUT_TWO);
                isPressedNextDialogWindow = (i) -> {};
                closeDW.run();
            });

            api.resetSaveCurrentJC();
            WindowDialogOpens = true;
        }
    }

    private class DataConfigFile {
        public OpenInType typeInOpen;
        public String path;
        public String name;
        public TEntryText widgetText;

        public enum OpenInType {
            SAVE,
            NOT_SAVE
        }

        public DataConfigFile(String path) {
            final String[] rl1 = path.replace('\\', '/').split("/");
            this.path = path;
            this.name = rl1[rl1.length - 1];
            TEntryText text = new TEntryText();
            text.setAll(" ", 18, 2, 1, 1, Width - 17, Height - 3, colorANSI.BLACK, colorANSI.WHITE);
            widgetText = text;
            typeInOpen = OpenInType.NOT_SAVE;
        }
    }

    private void dropNew(String name) {
        final TView view = ThisView[3]; //WARNING: used ID [3] dropList
        if (view instanceof TDropList drop) {
            final TDropList.createList list = drop.getCreateListTDropList();
            final int newSize = list.readList().length + 1;
            list.realloc(newSize);
            list.add(name, newSize - 1);
            drop.setPositionString(name);
        } else {
            api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error on private fn dropList", "id [3] != TDropList");
        }
    }

    private void openFileData(String dt) {
        final DataConfigFile confOut = new DataConfigFile(dt);
        final TEntryText text = confOut.widgetText;
        confOut.typeInOpen = DataConfigFile.OpenInType.SAVE;
        text.setText("");
        try (BufferedReader reader = new BufferedReader(new FileReader(dt))) {
            String line;
            while ((line = reader.readLine()) != null) {
                text.insertText(line + '\n');
            }

            if (MapDataFileWindow.containsKey(confOut.name)) {
                closeDataConfig(confOut.name, false);
            }

            dropNew(confOut.name);
            MapDataFileWindow.put(confOut.name, confOut);
            openDataConfig(confOut.name);
            outTextInfo("open file done", colorANSI.GREEN, colorANSI.BLACK);
        } catch (IOException e) {
            outTextInfo("error open file", colorANSI.RED, colorANSI.BLACK);
            api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error in openFile", "file not or error open or path not");
        }
    }

    private void newFile(String dt) {
        final DataConfigFile confOut = new DataConfigFile(pathMain + dt);
        confOut.typeInOpen = DataConfigFile.OpenInType.NOT_SAVE;
        dropNew(confOut.name);
        MapDataFileWindow.put(confOut.name, confOut);
        openDataConfig(confOut.name);
    }

    private void openDataConfig(String dt) {
        final DataConfigFile data = MapDataFileWindow.get(dt);

        if (data != null) {
            final TEntryText text = data.widgetText;

            ThisView[10] = text;//WARNING: used ID [10]
            api.resetSaveCurrentJC();
        } else {
            api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error in openConfigFile", "data == null");
        }
    }

    private void closeDataConfig(String dt, boolean pr) {
        final TView view = ThisView[3];
        if (view instanceof TDropList drop) {
            final TDropList.createList list = drop.getCreateListTDropList();
            final int newSize = (list.readList().length - 1 > 0 ? list.readList().length - 1 : 0);
            final DataConfigFile data = MapDataFileWindow.get(dt);

            isPressedNextDialogWindow = (i) -> {
                if (i == dialogWindowCurrents.ONOFF) {
                    if (newSize >= 1) {
                        list.delItems(dt);
                        list.clearList();
                        drop.setCurrentCursor(0);
                        MapDataFileWindow.remove(dt);
                        drop.setRes(true);
                        ThisView[10] = null;
                    } else {
                        ThisView[10] = null;
                        list.add("-----", 0);
                        drop.setCurrentCursor(0);
                        drop.setRes(true);
                    }
                }
                api.resetSaveCurrentJC();
            };

            if (data.typeInOpen == DataConfigFile.OpenInType.NOT_SAVE && pr) {
                createWindowDialogONIOFF("[close]", "current file not save\nkeep or close");
            } else {
                isPressedNextDialogWindow.accept(dialogWindowCurrents.ONOFF);
                outTextInfo("close file done", colorANSI.GREEN, colorANSI.BLACK);
            }
        } else {
            api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error in private closeDataConfig", "view != TDropList");
        }
    }

    private void saveFile(String dt) {
        final DataConfigFile data = MapDataFileWindow.get(dt);

        if (data != null) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(data.path))) {
                writer.write(data.widgetText.getText());
                outTextInfo("save file done", colorANSI.GREEN, colorANSI.BLACK);
            } catch (IOException e) {
                outTextInfo("error save file <IOException>", colorANSI.RED, colorANSI.BLACK);
                api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error in private saveFile", "IOException", e.toString());
            }
        } else {
            api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error in private saveFile", "data == null");
        }
    }

    private void saveAsFile(String dt, String newName) {
        final DataConfigFile data = MapDataFileWindow.get(dt);

        if (data != null) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(newName))) {
                writer.write(data.widgetText.getText());
                outTextInfo("save as file done", colorANSI.GREEN, colorANSI.BLACK);
            } catch (IOException e) {
                outTextInfo("error save as file <IOException>", colorANSI.RED, colorANSI.BLACK);
                api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error in private saveFile", "IOException", e.getMessage());
            }
        } else {
            api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error in private saveFile", "data == null");
        }
    }

    private void rebootFile(String dt) {
        final DataConfigFile data = MapDataFileWindow.get(dt);

        if (data != null) {
            final TEntryText text = data.widgetText;
            text.setText("");

            try (BufferedReader reader = new BufferedReader(new FileReader(data.path))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    text.insertText(line + '\n');
                }
                outTextInfo("reboot text in file done", colorANSI.GREEN, colorANSI.BLACK);
            } catch (IOException e) {
                outTextInfo("error reboot text in file <IOException>", colorANSI.RED, colorANSI.BLACK);
                api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error in rebootFile", "IOException", e.getMessage());
            }
        } else {
            api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error in private rebootFile", "data == null");
        }
    }

    private void closeAndDeleteFile(String dt) {
        final DataConfigFile data = MapDataFileWindow.get(dt);

        if (data != null) {
            if (MapDataFileWindow.containsKey(data.name)) {
                closeDataConfig(data.name, false);
            }
            Path path = Paths.get(data.path);

            try {
                if (!Files.deleteIfExists(path)) {
                    api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error close and delete file", "file not");
                }
                outTextInfo("close and delete file done", colorANSI.GREEN, colorANSI.BLACK);
            } catch (IOException e) {
                outTextInfo("error close and delete file <IOException>", colorANSI.RED, colorANSI.BLACK);
                api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error close and delete file", "IOException", e.getMessage());
            }
        } else {
            api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error in private closeAndDeleteFile", "data == null");
        }
    }

    private void deleteFile(String p) {
        Path path = Paths.get(p);

        try {
            if (!Files.deleteIfExists(path)) {
                api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error delete file", "file not");
            }
            outTextInfo("delete file done", colorANSI.GREEN, colorANSI.BLACK);
        } catch (IOException e) {
            outTextInfo("error delete file <IOException>", colorANSI.RED, colorANSI.BLACK);
            api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error delete file", "IOException", e.getMessage());
        }
    }

    private void renameFile(String dt, String newName) {
        final DataConfigFile data = MapDataFileWindow.get(dt);

        if (data != null) {
            if (data.typeInOpen == DataConfigFile.OpenInType.SAVE) {
                Path oldf = Paths.get(data.path);
                Path newf = oldf.resolveSibling(newName);
                try {
                    Files.move(oldf, newf, StandardCopyOption.REPLACE_EXISTING);
                    data.path = newf.toString();
                    outTextInfo("rename file done", colorANSI.GREEN, colorANSI.BLACK);
                } catch (IOException e) {
                    outTextInfo("error rename file <IOException>", colorANSI.RED, colorANSI.BLACK);
                    api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error in renameFile", "IOException", e.getMessage());
                    return;
                }
            } else {
                data.path = pathMain + newName;
            }

            MapDataFileWindow.remove(dt);
            data.name = newName;
            MapDataFileWindow.put(newName, data);

            final TView view = ThisView[3];
            if (view instanceof TDropList drop) {
                final TDropList.createList list = drop.getCreateListTDropList();
                final String[] items = list.readList();
                for (int i = 0; i < items.length; i++) {
                    if (items[i].equals(dt)) {
                        list.add(newName, i);
                        drop.setCurrentCursor(i);
                        break;
                    }
                }
                drop.setPositionString(newName);
                openDataConfig(newName);
            } else {
                api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error in renameFile", "private TDropList view id [3] != TDropList widget");
            }
        } else {
            api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error in private renameFile", "data == null");
        }
    }

    private void rebootOutListPathInfo() {
        if (ThisView[17] instanceof TEntryText entry) {
            entry.setText("");

            try (var st = Files.list(Path.of(pathMain))) {
                List<String> files = st
                        .map(Path::toString)
                        .map(s -> {
                            final String[] l = s.replace('\\', '/').split("/");
                            return l[l.length - 1];
                        })
                        .collect(Collectors.toList());
                int j = 0;
                for (String i : files) {
                    entry.insertText(j + " | " + i + '\n');
                    j++;
                }
                outTextInfo("reboot info text list path done", colorANSI.GREEN, colorANSI.BLACK);
            } catch (IOException e) {
                outTextInfo("error reboot info text list path <IOException>", colorANSI.RED, colorANSI.BLACK);
                api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error in private rebootOutListPathInfo", "error IOException", e.getMessage());
            }
        } else {
            api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error id [15] != TEntryText", "error in private rebootOutListPathInfo");
        }
    }

    private record DataOutInfoText(String text, colorANSI bg, colorANSI fg) {}
    private volatile boolean outTextOnf1 = true;

    private void outTextInfo(String text, colorANSI bg, colorANSI fg) {
        OutTextInfo.add(new DataOutInfoText(text, bg, fg));
        if (outTextOnf1) {
            manualCallLater("later-text-out-info");
            setCurrentSleepMlsLaterInRun("later-text-out-info", 0);
            outTextOnf1 = false;
        }
    }

    private String pathMain;

    private int Width;
    private int Height;

    private Map<String, DataConfigFile> MapDataFileWindow;
    private Deque<DataOutInfoText> OutTextInfo;
    private DataOutInfoText OutTextAll = new DataOutInfoText(pathMain, colorANSI.BLACK, colorANSI.WHITE);

    @Override
    public void onEnabled() {
        pathMain = api.getPathInApp() + '\\';
        api.ConsolePrintln("\033[92mLoading JStudia\033[0m");
        this.Width = api.ConsoleGetWidth() + 1;
        this.Height = api.ConsoleGetHeight() + 1;
        MapDataFileWindow = new HashMap<>(16);
        OutTextInfo = new ArrayDeque<>();

        if (getOnRoot()) {
            keyboardListenerApi key = new keyboardListenerApi() {
                @Override
                public void isPressed(int[] code) {
                    if (keyboardCode.equals(keyboardCode.mixChar(keyboardCode.TAB ,keyboardCode.setChar('x')), code)) {
                        shutDownNow();
                    } else if (keyboardCode.equals(keyboardCode.mixChar(keyboardCode.TAB, keyboardCode.setChar('q')), code)) {
                        createWindowDialogONIOFF("[controller power]", "exit?");
                        isPressedNextDialogWindow = (i) -> {
                            if (i == dialogWindowCurrents.ONOFF) {
                                shutDownNow();
                            }
                        };
                    } else if (keyboardCode.equals(keyboardCode.mixChar(keyboardCode.TAB, keyboardCode.setChar('t')), code)) {
                        outTextInfo("text 1 test", colorANSI.GREEN, colorANSI.WHITE);
                        outTextInfo("text 2 test", colorANSI.RED, colorANSI.WHITE);
                        outTextInfo("text 3 test", colorANSI.BLUE, colorANSI.WHITE);
                    }
                }
            };

            setKeyboardListener(key);

            TCanvas fon = new TCanvas();
            fon.setAll("[JStudia - v1.0.0]", 1, 1, colorANSI.BLACK, colorANSI.WHITE,  Width, Height, TCanvas.canvasWindowOnf.windowAndText, TCanvas.canvasStyle.line);
            ThisView[0] = fon;
            ThisView[10] = null; // WARNING: Main TEntryText widget edition
            fon.createTxLineV(15, 0, Height, colorANSI.BLACK, colorANSI.WHITE, CharLine.Type.I);
            fon.createTxLineH(0, Height - 3, Width, colorANSI.BLACK, colorANSI.WHITE, CharLine.Type.I);
            fon.createText(15, Height - 3, String.valueOf(CharLine.LineA(CharLine.Type.I)), colorANSI.BLACK, colorANSI.WHITE);

            TButton exitBtn = new TButton();
            exitBtn.setAll("X", Width - 1, 1, 1, 0, 1, 1, colorANSI.RED, colorANSI.BLACK, 1);
            exitBtn.isPressedClick(this::shutDownNow);
            ThisView[1] = exitBtn;

            TDropList listFileOpen = new TDropList();
            TDropList.createList listFileOpens = new TDropList.createList(1);
            listFileOpens.add("-----", 0);
            listFileOpen.setAll(2, 2, 0, 1, 15, colorANSI.BLUE, colorANSI.WHITE, listFileOpens);
            listFileOpen.isEnterIfExit(() -> {
                listFileOpen.setWidth(Width - 2);
            });
            listFileOpen.isLeaveIfExit(() -> {
                listFileOpen.setWidth(15);
                final String outCurrent = listFileOpen.readPositionString();
                if (listFileOpen.readPositionInt() == 0) {
                    ThisView[10] = null;
                } else {
                    openDataConfig(outCurrent);
                }
                api.resetSaveCurrentJC();
            });
            ThisView[3] = listFileOpen; //WARNING: the id 3 used DROPLIST

            TButton btnSave = new TButton();
            btnSave.setAll("save", 2, 3, 0, 2, 15, 1, colorANSI.BLUE, colorANSI.WHITE, -1);
            btnSave.isPressedClick(() -> {
                if (listFileOpen.readPositionInt() != 0) {
                    saveFile(listFileOpen.readPositionString());
                    rebootOutListPathInfo();
                }
            });
            ThisView[4] = btnSave;

            TButton btnAsSave = new TButton();
            btnAsSave.setAll("as save", 2, 4, 0, 3, 15, 1, colorANSI.BLUE, colorANSI.WHITE, -1);
            btnAsSave.isPressedClick(() -> {
                if (listFileOpen.readPositionInt() != 0) {
                    createWindowDialogInput("[save as file]", pathMain);
                    isPressedNextDialogWindow = (i) -> {
                        if (i == dialogWindowCurrents.INPUT) {
                            final TView view = ThisView[61];
                            if (view instanceof TEntry entry) {
                                saveAsFile(listFileOpen.readPositionString(), entry.getText());
                                rebootOutListPathInfo();
                            } else {
                                api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error in saveAsFile", "private TEntry view id [61] != TEntry widget");
                                outTextInfo("error save as file | in system", colorANSI.RED, colorANSI.BLACK);
                            }
                        }
                    };
                }
            });
            ThisView[5] = btnAsSave;

            TButton btnOpen = new TButton();
            btnOpen.setAll("open", 2, 5, 0, 4, 15, 1, colorANSI.BLUE, colorANSI.WHITE, -1);
            btnOpen.isPressedClick(() -> {
                createWindowDialogInput("[open file]", pathMain);
                isPressedNextDialogWindow = (i) -> {
                    if (i == dialogWindowCurrents.INPUT) {
                        final TView view = ThisView[61];
                        if (view instanceof TEntry entry) {
                            openFileData(entry.getText());
                            rebootOutListPathInfo();
                        } else {
                            api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error in openFile", "private TEntry view id [61] != TEntry widget");
                            outTextInfo("error open file | in system", colorANSI.RED, colorANSI.BLACK);
                        }
                    }
                };
            });
            ThisView[6] = btnOpen;

            TButton btnRename = new TButton();
            btnRename.setAll("rename file", 2, 6, 0, 5, 15, 1, colorANSI.BLUE, colorANSI.WHITE, -1);
            btnRename.isPressedClick(() -> {
                if (listFileOpen.readPositionInt() != 0) {
                    createWindowDialogInputTwo("[rename file]", listFileOpen.readPositionString(), "");
                    isPressedNextDialogWindow = (i) -> {
                        if (i == dialogWindowCurrents.INPUT_TWO) {
                            final TView view1 = ThisView[60];
                            final TView view2 = ThisView[61];
                            if (view1 instanceof TEntry entry1 && view2 instanceof TEntry entry2) {
                                entry2.setText("new_");
                                renameFile(entry1.getText(), entry2.getText());
                                rebootOutListPathInfo();
                            } else {
                                api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error in renameFile", "private TEntry view id [60] or [61] != TEntry widget");
                                outTextInfo("error rename file | in system", colorANSI.RED, colorANSI.BLACK);
                            }
                        }
                    };
                }
            });
            ThisView[7] = btnRename;

            TButton newFile = new TButton();
            newFile.setAll("new", 2, 7, 0, 6, 15, 1, colorANSI.BLUE, colorANSI.WHITE, -1);
            newFile.isPressedClick(() -> {
                createWindowDialogInput("[new text (name)]", "new.txt");
                isPressedNextDialogWindow = (i) -> {
                    if (i == dialogWindowCurrents.INPUT) {
                        final TView view = ThisView[61];
                        if (view instanceof TEntry entry) {
                            newFile(entry.getText());
                            rebootOutListPathInfo();
                        } else {
                            api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error in new", "private TEntry view id [61] != TEntry widget");
                            outTextInfo("error new file | in system", colorANSI.RED, colorANSI.BLACK);
                        }
                    }
                };
            });
            ThisView[8] = newFile;

            TButton btnCloseFile = new TButton();
            btnCloseFile.setAll("close", 2, 8, 0, 7, 15, 1, colorANSI.BLUE, colorANSI.WHITE, -1);
            btnCloseFile.isPressedClick(() -> {
                if (listFileOpen.readPositionInt() != 0) {
                    closeDataConfig(listFileOpen.readPositionString(), true);
                    rebootOutListPathInfo();
                }
            });
            ThisView[9] = btnCloseFile;


            TButton btnRebootFile = new TButton();
            btnRebootFile.setAll("reboot", 2, 9, 0, 8, 15, 1, colorANSI.BLUE, colorANSI.WHITE, -1);
            btnRebootFile.isPressedClick(() -> {
                if (listFileOpen.readPositionInt() != 0) {
                    rebootFile(listFileOpen.readPositionString());
                    rebootOutListPathInfo();
                }
            });
            ThisView[11] = btnRebootFile;

            TButton btnsetDir = new TButton();
            btnsetDir.setAll("set dir", 2, 10, 0, 9, 15, 1, colorANSI.BLUE, colorANSI.WHITE, -1);
            btnsetDir.isPressedClick(() -> {
                createWindowDialogInput("[set dir]", pathMain);
                isPressedNextDialogWindow = (i) -> {
                    if (i == dialogWindowCurrents.INPUT) {
                        if (ThisView[61] instanceof TEntry entry) {
                            pathMain = entry.getText();
                            OutTextAll = new DataOutInfoText(pathMain, colorANSI.BLACK, colorANSI.WHITE);
                            rebootOutListPathInfo();
                        } else {
                            api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error in set dir", "private TEntry view id [61] != TEntry widget");
                            outTextInfo("error set dir | in system", colorANSI.RED, colorANSI.BLACK);
                        }
                    }
                };
            });
            ThisView[12] = btnsetDir;

            TButton btnCloseAndDeleteFile = new TButton();
            btnCloseAndDeleteFile.setAll("close and del", 2, 11, 0, 10, 15, 1, colorANSI.RED, colorANSI.WHITE, -1);
            btnCloseAndDeleteFile.isPressedClick(() -> {
                if (listFileOpen.readPositionInt() != 0) {
                    createWindowDialogONIOFF("[close and delete file]", "close and delete current file");
                    isPressedNextDialogWindow = (i) -> {
                        if (i == dialogWindowCurrents.ONOFF) {
                            closeAndDeleteFile(listFileOpen.readPositionString());
                            rebootOutListPathInfo();
                        }
                    };
                }
            });
            ThisView[13] = btnCloseAndDeleteFile;

            TButton btnDeleteFile = new TButton();
            btnDeleteFile.setAll("delete", 2, 12, 0, 11, 15, 1, colorANSI.RED, colorANSI.WHITE, -1);
            btnDeleteFile.isPressedClick(() -> {
                createWindowDialogInput("[delete file]", pathMain);
                isPressedNextDialogWindow = (i) -> {
                    if (i == dialogWindowCurrents.INPUT) {
                        if (ThisView[61] instanceof TEntry entry) {
                            deleteFile(entry.getText());
                            rebootOutListPathInfo();
                        } else {
                            api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error in delete file", "private TEntry view id [61] != TEntry widget");
                            outTextInfo("error delete file | in system", colorANSI.RED, colorANSI.BLACK);
                        }
                    } else {
                        api.ConsolePrintErr("JStudia", "process - " + getNameCurrentProcess(), "error in delete file", "private TEntry view id [61] != TEntry widget");
                        outTextInfo("error delete file | in system", colorANSI.RED, colorANSI.BLACK);
                    }
                };
            });
            ThisView[14] = btnDeleteFile;

            TLabel outBarCoordinateCursor = new TLabel();
            outBarCoordinateCursor.setAll("-_-", 2, Height, colorANSI.BLACK, colorANSI.WHITE, 15, -1);
            ThisView[15] = outBarCoordinateCursor;

            TLabel outBarText = new TLabel();
            outBarText.setAll("-".repeat(10), 18, Height, colorANSI.BLACK, colorANSI.WHITE, Width - 17, -1);
            ThisView[16] = outBarText;

            TEntryText outPathListFile = new TEntryText();
            outPathListFile.setAll("", 2, 13, 0, 12, 15, Height - 14, colorANSI.BLACK, colorANSI.WHITE);
            outPathListFile.setWriterViewOnf(false);
            outPathListFile.isEnterClick(() -> outPathListFile.setWidth(Width - 2));
            outPathListFile.isLeaveClick(() -> {
                outPathListFile.setWidth(15);
                api.resetSaveCurrentJC();
            });
            ThisView[17] = outPathListFile; //WARNING: used id in rebootOutListPathInfo
            rebootOutListPathInfo();

            newLater("later-text-out-info-coordinate-cursor", 100, () -> {
                if (getOnfCurrentGraphics()) {
                    int cursorCurrentX = -1;
                    int cursorCurrentY = -1;

                    if (ThisView[10] instanceof TEntryText entry) {
                        cursorCurrentX = entry.getPositionCursorX();
                        cursorCurrentY = entry.getPositionCursorY();
                    }

                    outBarCoordinateCursor.setText(String.format("%d_%d", cursorCurrentX, cursorCurrentY));
                }
            });

            newLater("later-text-out-info", 500, () -> {
                if (getOnfCurrentGraphics()) {
                    String currentOutInfo = "null";

                    if (listFileOpen.readPositionInt() == 0) {
                        ThisView[10] = null;
                    }

                    if (!OutTextInfo.isEmpty()) {
                        final DataOutInfoText data = OutTextInfo.poll();
                        currentOutInfo = data.text;
                        outBarText.setBg(data.bg);
                        outBarText.setFg(data.fg);
                    } else {
                        currentOutInfo = OutTextAll.text;
                        outBarText.setBg(OutTextAll.bg);
                        outBarText.setFg(OutTextAll.fg);
                        outTextOnf1 = true;
                    }

                    outBarText.setText(String.format("%s", currentOutInfo));
                }
            });

        } else {
            api.ConsolePrintErr("Program JStudia", "process - " + getNameCurrentProcess(), "not root", "root == false");
        }
    }

    @Override
    public void onDisabled() {
        api.ConsolePrintln("\033[91m exit is prgram jar \033[0m");
    }

    @Override
    public void ConsoleCallCommand(String com) {

    }

    @Override
    public void loop() {
        super.loop();
    }
}