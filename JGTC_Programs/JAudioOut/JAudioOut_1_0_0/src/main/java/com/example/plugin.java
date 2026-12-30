package com.example;

import api.com.ConsoleApiClassMain;
import api.io.keyboard.keyboardListenerApi;

import com.audio.AudioController;

import jlti.util.Color.colorANSI;
import jlti.util.text.CharLine;
import jlti.view.*;
import jlti.io.keyboardOutput.keyboardCode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Deque;
import java.util.ArrayDeque;
import java.util.concurrent.atomic.AtomicBoolean;

public final class plugin extends ConsoleApiClassMain {
    @Override
    public void initSettingsPlugin() {
        onfGraphics = true;
    }

    private enum CurrentRunnableAudio {
        RUN,
        STOP,
        PAUSE
    }

    private List<String> readListFiles(String path) {
        Path dir = Paths.get(path);
        List<String> files = null;

        try (Stream<Path> stream = Files.list(dir)) {
            files = stream
                    .filter(Files::isRegularFile)
                    .map(Path::toString)
                    .map(s -> {
                        final String[] sp = s.replace("\\", "/").split("/");
                        final int lensp = sp.length - 1;
                        return sp[lensp];
                    })
                    .toList();

            if (!onfInInfoAllFiles) {
                files = files.stream()
                        .filter(a -> {
                            final String[] namef = a.split("\\.");
                            final int sizem = namef.length - 1;
                            for (String format : AudioController.listFormatAudio) {
                                if (format.equals(namef[sizem])) {
                                    return true;
                                }
                            }
                            return false;
                        })
                        .toList();
            }
        } catch (IOException e) {
            api.ConsolePrintErr("Error AudioOut", "process -> " + getNameCurrentProcess(), "error in readListFiles", "<IOException>", "e -> " + e.getMessage());
        }

        return files;
    }

    private record ToastStructData(String text, colorANSI bg, colorANSI fg) {}

    public enum ToastStatusOut {
        ERROR,
        DONE,
        WARNING,
        DEFAULT
    }

    public synchronized void outTextToast(String text, ToastStatusOut i) {
        listErrorToast.add(switch (i) {
            case ERROR -> new ToastStructData("ERROR : " + text, colorANSI.RED, colorANSI.WHITE);
            case WARNING -> new ToastStructData("WARNING : " + text, colorANSI.YELLOW, colorANSI.BLACK);
            case DONE -> new ToastStructData("DONE : " + text, colorANSI.GREEN, colorANSI.WHITE);
            case DEFAULT -> new ToastStructData(text, colorANSI.BLUE, colorANSI.WHITE);
        });
        final boolean oldIfNullPrintOut = ifNullPrintOut.get();
        ifNullPrintOut.set(true);
        if (!oldIfNullPrintOut) {
            manualCallLater("later-out-toast-info");
        }
    }

    private boolean onfMainKeyboard = true;
    private boolean isFilesNull = false;
    private boolean onfInInfoAllFiles = false;
    private boolean onfInInfoAllFilesModeOnCall = true;
    private AudioController audioControllerMain;
    private CurrentRunnableAudio currentRunnableAudio = CurrentRunnableAudio.STOP;
    private Deque<ToastStructData> listErrorToast = new ArrayDeque<>();
    private AtomicBoolean ifNullPrintOut = new AtomicBoolean(true);
    private AtomicBoolean onfAudio = new AtomicBoolean(false);
    private AtomicBoolean onfWhileAudio = new AtomicBoolean(false);
    private AtomicBoolean clikedOnfWhileAudio = new AtomicBoolean(false);

    private TButton btnStart, btnStop, btnPause, btnUnPause, btnFileDo, btnFileP, btnWhile;
    private TScrollBar scrollBarVolume;
    private TDropList dropListAudio;
    private TEntry pathMainAudio;
    private TSwitchButton btnSwitchOnfAllFormatFiles;

    public synchronized void callIfAUXNull() {
        btnStop.callEventFunctions(TButton.modeEventFunction.isPressedClick);
        if (onfWhileAudio.get()) {

        }
    }

    @Override
    public void onEnabled() {
        api.ConsolePrintln("\033[92mloading AudioOutput program\033[0m");

        audioControllerMain = new AudioController(this, api, null);

        TCanvas canvas = new TCanvas();
        canvas.setAll("[Audio Output]", 1, 1, colorANSI.BLUE, colorANSI.WHITE, api.ConsoleGetWidth() + 1, api.ConsoleGetHeight() + 1, TCanvas.canvasWindowOnf.windowAndText, TCanvas.canvasStyle.line);
        ThisView[0] = canvas;

        TLabel outInfoMain = new TLabel();
        outInfoMain.setAll("-", 2, api.ConsoleGetHeight() + 1, colorANSI.BLUE, colorANSI.WHITE, api.ConsoleGetWidth(), -1);
        ThisView[1] = outInfoMain;

        TButton exitBtn = new TButton();
        exitBtn.setAll("X", api.ConsoleGetWidth(), 1, 1, 0, 1, 1, colorANSI.BLUE, colorANSI.RED, -1);
        exitBtn.isPressedClick(this::shutDownNow);
        ThisView[2] = exitBtn;

        pathMainAudio = new TEntry();
        pathMainAudio.setAll(api.getPathInApp(), 2, 2, 0, 1, colorANSI.BLUE, colorANSI.WHITE, api.ConsoleGetWidth(), -1);
        pathMainAudio.isEnterClick(() -> {onfMainKeyboard = true;});
        pathMainAudio.isLeaveClick(() -> {onfMainKeyboard = false;});
        ThisView[3] = pathMainAudio;
        String[] pathOld = {pathMainAudio.getText()};

        canvas.createText(0, 2, "filter audio files - ", colorANSI.BLUE, colorANSI.WHITE);
        canvas.createTxLineH(0, 3, api.ConsoleGetWidth() + 1, colorANSI.BLUE, colorANSI.WHITE, CharLine.Type.I);
        btnSwitchOnfAllFormatFiles = new TSwitchButton();
        btnSwitchOnfAllFormatFiles.setAll(23, 4, 0, 3, colorANSI.GREEN, colorANSI.WHITE, 'I', 'O');
        btnSwitchOnfAllFormatFiles.setTypeOnf(true);
        btnSwitchOnfAllFormatFiles.isLeaveClick(() -> btnSwitchOnfAllFormatFiles.setBg(btnSwitchOnfAllFormatFiles.readOnf() ? colorANSI.GREEN : colorANSI.RED));
        ThisView[4] = btnSwitchOnfAllFormatFiles;

        dropListAudio = new TDropList();
        List<String> listFiles = readListFiles(pathMainAudio.getText());
        final boolean listOnfZero = listFiles.isEmpty();
        TDropList.createList listAudio = new TDropList.createList(listOnfZero ? 1 : listFiles.size());
        if (listOnfZero) {
            listAudio.add("null", 0);
            isFilesNull = true;
        }
        AtomicInteger counterListAudio = new AtomicInteger(0);
        listFiles.forEach(s -> listAudio.add(s, counterListAudio.getAndIncrement()));
        dropListAudio.setAll(2, 3, 0, 2, api.ConsoleGetWidth(), colorANSI.BLUE, colorANSI.WHITE, listAudio);
        ThisView[5] = dropListAudio;

        btnSwitchOnfAllFormatFiles.isPressedClick(() -> {
            isFilesNull = false;
            onfInInfoAllFiles = onfInInfoAllFilesModeOnCall == btnSwitchOnfAllFormatFiles.readOnf();
            List<String> listFilesLm = readListFiles(pathMainAudio.getText());
            if (listFilesLm != null) {
                dropListAudio.setCurrentCursor(0);
                final boolean listOnfZeroLm = listFilesLm.isEmpty();
                TDropList.createList listAudioLm = dropListAudio.getCreateListTDropList();
                listAudioLm.realloc(listOnfZeroLm ? 1 : listFilesLm.size());
                if (listOnfZeroLm) {
                    listAudioLm.add("null", 0);
                    isFilesNull = true;
                }
                AtomicInteger counterListAudioLm = new AtomicInteger(0);
                listFilesLm.forEach(s -> listAudioLm.add(s, counterListAudioLm.getAndIncrement()));
                dropListAudio.setRes(true);
            } else {
                api.ConsolePrintErr("Error AudioOut", "process -> " + getNameCurrentProcess(), "error in btnSwitchOnfAllFormatFiles.isPressedClick", "listFilesLm == null", "ERROR Out : path not in system");
                outTextToast("path not in system", ToastStatusOut.ERROR);
            }
        });

        pathMainAudio.isLeaveClick(() -> {
            if (!pathOld[0].equals(pathMainAudio.getText())) {
                pathOld[0] = pathMainAudio.getText();
                onfInInfoAllFilesModeOnCall = false;
                btnSwitchOnfAllFormatFiles.callEventFunctions(TSwitchButton.modeEventFunction.isPressedClick);
                onfInInfoAllFilesModeOnCall = true;
            }
        });

        canvas.createWindowSloi(canvas, 0, 4, 40, 10, colorANSI.BLUE, colorANSI.WHITE);
        canvas.createWindowSloi(canvas, 40, 4, 74, 10, colorANSI.BLUE, colorANSI.WHITE);
        canvas.createWindowSloi(canvas, 0, 14, 114, 9, colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(40, 4, String.valueOf(CharLine.LineHD(CharLine.Type.I)), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(40, 14, String.valueOf(CharLine.LineHU(CharLine.Type.I)), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(0, 14, String.valueOf(CharLine.LineVR(CharLine.Type.I)), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(114, 14, String.valueOf(CharLine.LineVL(CharLine.Type.I)), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(15, 4, "[current]", colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(70, 4, "[controller]", colorANSI.BLUE, colorANSI.WHITE);

        TEntry outCurrentRunnabledFile = new TEntry();
        outCurrentRunnabledFile.setAll("name   : null", 3, 7, -10, -10, colorANSI.BLUE, colorANSI.WHITE, 35, -1);
        outCurrentRunnabledFile.setWriterViewOnf(false);
        ThisView[6] = outCurrentRunnabledFile;

        TLabel outCurrentInfoKHz = new TLabel();
        outCurrentInfoKHz.setAll("KHz    : 0", 3, 8, colorANSI.BLUE, colorANSI.WHITE, 30, -1);
        ThisView[7] = outCurrentInfoKHz;

        TLabel outCurrentBitFile = new TLabel();
        outCurrentBitFile.setAll("bit    : 0", 3, 9, colorANSI.BLUE, colorANSI.WHITE, 30, -1);
        ThisView[8] = outCurrentBitFile;

        TLabel outOutputAudio = new TLabel();
        outOutputAudio.setAll("out as : null", 3, 10, colorANSI.BLUE, colorANSI.WHITE, 30, -1);
        ThisView[9] = outOutputAudio;

        TLabel outSizeFile = new TLabel();
        outSizeFile.setAll("size   : 0 b", 3, 11, colorANSI.BLUE, colorANSI.WHITE, 30, -1);
        ThisView[10] = outSizeFile;

        TLabel outSizeTimeFile = new TLabel();
        outSizeTimeFile.setAll("size-t : 00:00:00 [h:m:s]", 3, 12, colorANSI.BLUE, colorANSI.WHITE, 30, -1);
        ThisView[11] = outSizeTimeFile;

        TLabel outStatusRunnable = new TLabel();
        outStatusRunnable.setAll("status : stop", 3, 13, colorANSI.RED, colorANSI.WHITE, 16, -1);
        ThisView[12] = outStatusRunnable;

        TLabel outNumberDb = new TLabel();
        outNumberDb.setAll("0 db", 4, 18, colorANSI.BLUE, colorANSI.WHITE, 7, -1);
        ThisView[13] = outNumberDb;

        TScrollBar outGraphicsDb = new TScrollBar();
        outGraphicsDb.setAll(12, 18, -100, -100, 103, TScrollBar.TypeOrient.HORIZONTAL, colorANSI.GREEN, colorANSI.BLACK, 100);
        ThisView[14] = outGraphicsDb;

        TLabel outProgressBarCursorNumber = new TLabel();
        outProgressBarCursorNumber.setAll("[00:00:00/00:00:00]", 4, 20, colorANSI.BLUE, colorANSI.WHITE, 21, -1);
        ThisView[15] = outProgressBarCursorNumber;

        TScrollBar outProgressBarCursorGraphics = new TScrollBar();
        outProgressBarCursorGraphics.setAll(24, 20, -100, -100, 91, TScrollBar.TypeOrient.HORIZONTAL, colorANSI.BLUE, colorANSI.WHITE, 100);
        ThisView[16] = outProgressBarCursorGraphics;

        btnStart = new TButton();
        btnStart.setAll("[run]", 43, 7, 0, 4, 5, 1, colorANSI.GREEN, colorANSI.WHITE, -1);
        btnStart.isPressedClick(() -> {
            if ((!isFilesNull && !onfWhileAudio.get()) || clikedOnfWhileAudio.get()) {
                clikedOnfWhileAudio.set(false);
                final String paths = Paths.get(pathMainAudio.getText(), dropListAudio.readPositionString()).toString();
                final String name = dropListAudio.readPositionString();

                if (currentRunnableAudio == CurrentRunnableAudio.STOP) {
                    audioControllerMain.start(paths);
                    onfAudio.set(true);

                    outCurrentRunnabledFile.setText("name   : " + name);
                    outCurrentInfoKHz.setText("KHz    : " + audioControllerMain.getCurrentKHz());
                    outCurrentBitFile.setText("bit    : " + audioControllerMain.getCurrentBit());
                    outOutputAudio.setText("out as : " + audioControllerMain.getCurrentOutputAudio());
                    outSizeFile.setText("size   : " + (audioControllerMain.getCurrentFileSizeKb() >= 1000 ? audioControllerMain.getCurrentFileSizeMb() + "Mb" : audioControllerMain.getCurrentFileSizeKb() + "Kb"));
                    outSizeTimeFile.setText("size-t : " + audioControllerMain.getTotalTime() + "[h:m:s] / [m:s]");
                    outStatusRunnable.setText("status : run");
                    outStatusRunnable.setBg(colorANSI.GREEN);
                    currentRunnableAudio = CurrentRunnableAudio.RUN;
                }
            }
        });
        ThisView[17] = btnStart;

        btnStop = new TButton();
        btnStop.setAll("[stop]", 49, 7, 1, 4, 6, 1, colorANSI.RED, colorANSI.WHITE, -1);
        btnStop.isPressedClick(() -> {
            if (!onfWhileAudio.get() || clikedOnfWhileAudio.get()) {
                clikedOnfWhileAudio.set(false);
                if (currentRunnableAudio == CurrentRunnableAudio.RUN || currentRunnableAudio == CurrentRunnableAudio.PAUSE) {
                    onfAudio.set(false);
                    audioControllerMain.stop();
                    outCurrentRunnabledFile.setText("name   : null");
                    outCurrentInfoKHz.setText("KHz    : 0");
                    outCurrentBitFile.setText("bit    : 0");
                    outOutputAudio.setText("out as : null");
                    outSizeFile.setText("size   : 0 b");
                    outSizeTimeFile.setText("size-t : 00:00:00 [h:m:s]");
                    outStatusRunnable.setText("status : stop");
                    outProgressBarCursorGraphics.setCurrentCursor(0);
                    outProgressBarCursorNumber.setText("[00:00:00/00:00:00]");
                    outGraphicsDb.setBg(colorANSI.BLUE);
                    outGraphicsDb.setCurrentCursor(0);
                    outNumberDb.setText("[0 db]");
                    outStatusRunnable.setBg(colorANSI.RED);
                    currentRunnableAudio = CurrentRunnableAudio.STOP;
                }
            }
        });
        ThisView[18] = btnStop;

        btnPause = new TButton();
        btnPause.setAll("[pause]", 56, 7, 2, 4, 7, 1, colorANSI.BLUE, colorANSI.WHITE, -1);
        btnPause.isPressedClick(() -> {
            if (currentRunnableAudio == CurrentRunnableAudio.RUN) {
                audioControllerMain.pause();
                outStatusRunnable.setText("status : pause");
                outStatusRunnable.setBg(colorANSI.YELLOW);
                outStatusRunnable.setFg(colorANSI.BLACK);
                currentRunnableAudio = CurrentRunnableAudio.PAUSE;
            }
        });
        ThisView[19] = btnPause;

        btnUnPause = new TButton();
        btnUnPause.setAll("[unpause]", 64, 7, 3, 4, 9, 1, colorANSI.BLUE, colorANSI.WHITE, -1);
        btnUnPause.isPressedClick(() -> {
            if (currentRunnableAudio == CurrentRunnableAudio.PAUSE) {
                audioControllerMain.unpause();
                outStatusRunnable.setText("status : run");
                outStatusRunnable.setBg(colorANSI.GREEN);
                outStatusRunnable.setFg(colorANSI.WHITE);
                currentRunnableAudio = CurrentRunnableAudio.RUN;
            }
        });
        ThisView[20] = btnUnPause;

        btnFileDo = new TButton();
        btnFileDo.setAll("[<<<]", 82, 7, 5, 4, 5, 1, colorANSI.BLUE, colorANSI.WHITE, -1);
        btnFileDo.isPressedClick(() -> {
            List<String> thisListFiles = readListFiles(pathMainAudio.getText());
            if (!isFilesNull && thisListFiles != null) {
                if (!thisListFiles.isEmpty()) {
                    final int currentAudio = dropListAudio.readPositionInt();

                    final int newPositon;
                    if (0 <= currentAudio - 1) {
                        newPositon = currentAudio - 1;
                    } else {
                        newPositon = thisListFiles.size() - 1;
                    }

                    dropListAudio.setCurrentCursor(newPositon);
                    api.resetSaveCurrentJC();

                    final boolean oldOnfWhileAudio = onfWhileAudio.get();

                    if (oldOnfWhileAudio) onfWhileAudio.set(false);
                    clikedOnfWhileAudio.set(true);
                    btnStop.callEventFunctions(TButton.modeEventFunction.isPressedClick);
                    clikedOnfWhileAudio.set(true);
                    btnStart.callEventFunctions(TButton.modeEventFunction.isPressedClick);
                    if (oldOnfWhileAudio) onfWhileAudio.set(true);
                }
            }
        });
        ThisView[21] = btnFileDo;

        btnFileP = new TButton();
        btnFileP.setAll("[>>>]", 88, 7, 6, 4, 5, 1, colorANSI.BLUE, colorANSI.WHITE, -1);
        btnFileP.isPressedClick(() -> {
            List<String> thisListFiles = readListFiles(pathMainAudio.getText());
            if (!isFilesNull && thisListFiles != null) {
                if (!thisListFiles.isEmpty()) {
                    final int currentAudio = dropListAudio.readPositionInt();

                    final int newPositon;
                    if (currentAudio + 1 < thisListFiles.size()) {
                        newPositon = currentAudio + 1;
                    } else if (currentAudio + 1 >= thisListFiles.size()) {
                        newPositon = 0;
                    } else {
                        newPositon = 0;
                    }

                    dropListAudio.setCurrentCursor(newPositon);
                    api.resetSaveCurrentJC();

                    final boolean oldOnfWhileAudio = onfWhileAudio.get();

                    if (oldOnfWhileAudio) onfWhileAudio.set(false);
                    clikedOnfWhileAudio.set(true);
                    btnStop.callEventFunctions(TButton.modeEventFunction.isPressedClick);
                    clikedOnfWhileAudio.set(true);
                    btnStart.callEventFunctions(TButton.modeEventFunction.isPressedClick);
                    if (oldOnfWhileAudio) onfWhileAudio.set(true);
                }
            }
        });
        ThisView[22] = btnFileP;

        btnWhile = new TButton();
        btnWhile.setAll("[while]", 74, 7, 4, 4, 7, 1, colorANSI.RED, colorANSI.BLACK, -1);
        btnWhile.isPressedClick(() -> {
            if (!onfWhileAudio.get()) {
                onfWhileAudio.set(true);
                btnStart.setBg(colorANSI.customColor.set(245));
                btnStop.setBg(colorANSI.customColor.set(245));
                clikedOnfWhileAudio.set(true);
                btnStart.callEventFunctions(TButton.modeEventFunction.isPressedClick);
            } else {
                onfWhileAudio.set(false);
                btnStart.setBg(colorANSI.GREEN);
                btnStop.setBg(colorANSI.RED);
                clikedOnfWhileAudio.set(true);
                btnStop.callEventFunctions(TButton.modeEventFunction.isPressedClick);
            }
        });
        btnWhile.isLeaveClick(() -> {
            if (onfWhileAudio.get()) {
                btnWhile.setBg(colorANSI.GREEN);
            } else {
                btnWhile.setBg(colorANSI.RED);
            }
        });
        ThisView[23] = btnWhile;

        canvas.createText(72, 7, "[volume]", colorANSI.BLUE, colorANSI.WHITE);

        TLabel outNumberVolume = new TLabel();
        outNumberVolume.setAll("50 %", 108, 10, colorANSI.BLUE, colorANSI.WHITE, 7, -1);
        ThisView[24] = outNumberVolume;

        scrollBarVolume = new TScrollBar();
        scrollBarVolume.setAll(44, 10, 0, 5, 62, TScrollBar.TypeOrient.HORIZONTAL, colorANSI.LIGHT_BLUE, colorANSI.WHITE, 100);
        scrollBarVolume.setCurrentCursor(50);
        scrollBarVolume.isPressedWhile(() -> {
            final double volumeCurrent = scrollBarVolume.getCurrentCursor();
            outNumberVolume.setText((int)volumeCurrent + " %");
            audioControllerMain.setVolume(volumeCurrent / 100);
        });
        ThisView[25] = scrollBarVolume;

        audioControllerMain.setLambdaEnd(() -> {
            synchronized (this) {
                outCurrentRunnabledFile.setText("name   : null");
                outCurrentInfoKHz.setText("KHz    : 0");
                outCurrentBitFile.setText("bit    : 0");
                outOutputAudio.setText("out as : null");
                outSizeFile.setText("size   : 0 b");
                outSizeTimeFile.setText("size-t : 00:00:00 [h:m:s]");
                outStatusRunnable.setText("status : stop");
                outProgressBarCursorGraphics.setCurrentCursor(0);
                outProgressBarCursorNumber.setText("[00:00:00/00:00:00]");
                outGraphicsDb.setBg(colorANSI.BLUE);
                outGraphicsDb.setCurrentCursor(0);
                outNumberDb.setText("[0 db]");
                outStatusRunnable.setBg(colorANSI.RED);
                currentRunnableAudio = CurrentRunnableAudio.STOP;

                if (onfWhileAudio.get()) {
                    clikedOnfWhileAudio.set(true);
                    btnFileP.callEventFunctions(TButton.modeEventFunction.isPressedClick);
                }
            }
        });

        audioControllerMain.setLambda((i) -> {
            synchronized (this) {
                if (getOnfCurrentGraphics() && onfAudio.get()) {
                    final int db = i.intValue();
                    outGraphicsDb.setCurrentCursor(db);
                    outNumberDb.setText("[" + db + " db]");

                    final colorANSI outColorDb;
                    if (0 <= db && db < 80)
                        outColorDb = colorANSI.GREEN;
                    else if (80 <= db && db < 90)
                        outColorDb = colorANSI.YELLOW;
                    else if (db >= 90)
                        outColorDb = colorANSI.RED;
                    else
                        outColorDb = colorANSI.BLUE;

                    outGraphicsDb.setBg(outColorDb);

                    outProgressBarCursorGraphics.setCurrentCursor((int)audioControllerMain.getPlaybackProgress());
                    outProgressBarCursorNumber.setText("[" + audioControllerMain.getTotalTime() + "/" + audioControllerMain.getCurrentTime() + "]");
                }
            }
        });

        newLater("later-out-toast-info", 500, () -> {
            if (getOnfCurrentGraphics()) {
                if (ifNullPrintOut.get()) {
                    if (listErrorToast.isEmpty()) {
                        outInfoMain.setText("");
                        outInfoMain.setFg(colorANSI.WHITE);
                        outInfoMain.setBg(colorANSI.BLUE);
                        ifNullPrintOut.set(false);
                    } else {
                        final ToastStructData data = listErrorToast.poll();
                        outInfoMain.setText(data.text);
                        outInfoMain.setBg(data.bg);
                        outInfoMain.setFg(data.fg);
                    }
                }
            }
        });

        keyboardListenerApi key = new keyboardListenerApi() {
            @Override
            public void isPressed(int[] ints) {
                if (getOnfCurrentGraphics() && onfMainKeyboard) {
                    if (keyboardCode.equals(keyboardCode.setChar('q'), ints)) {
                        shutDownNow();
                    } else if (keyboardCode.equals(keyboardCode.setChar('t'), ints)) {
                        outTextToast("test toast 1 500/2000", ToastStatusOut.ERROR);
                        outTextToast("test toast 2 1000/2000", ToastStatusOut.WARNING);
                        outTextToast("test toast 3 1500/2000", ToastStatusOut.DONE);
                        outTextToast("test toast 4 2000/2000", ToastStatusOut.DEFAULT);
                    } else if (keyboardCode.equals(keyboardCode.setChar('r'), ints)) {
                        btnStart.callEventFunctions(TButton.modeEventFunction.isPressedClick);
                        outTextToast("START audio > " + dropListAudio.readPositionString(), ToastStatusOut.DONE);
                    } else if (keyboardCode.equals(keyboardCode.setChar('s'), ints)) {
                        btnStop.callEventFunctions(TButton.modeEventFunction.isPressedClick);
                        outTextToast("STOP audio > " + dropListAudio.readPositionString(), ToastStatusOut.DONE);
                    } else if (keyboardCode.equals(keyboardCode.setChar('p'), ints)) {
                        btnPause.callEventFunctions(TButton.modeEventFunction.isPressedClick);
                        outTextToast("PAUSE audio > " + dropListAudio.readPositionString(), ToastStatusOut.DONE);
                    } else if (keyboardCode.equals(keyboardCode.setChar('u'), ints)) {
                        btnUnPause.callEventFunctions(TButton.modeEventFunction.isPressedClick);
                        outTextToast("UNPAUSE audio > " + dropListAudio.readPositionString(), ToastStatusOut.DONE);
                    } else if (keyboardCode.equals(keyboardCode.setChar('c'), ints)) {
                        btnFileDo.callEventFunctions(TButton.modeEventFunction.isPressedClick);
                        outTextToast("[<<<] LEFT audio", ToastStatusOut.DONE);
                    } else if (keyboardCode.equals(keyboardCode.setChar('v'), ints)) {
                        btnFileP.callEventFunctions(TButton.modeEventFunction.isPressedClick);
                        outTextToast("[>>>] RIGHT audio", ToastStatusOut.DONE);
                    } else if (keyboardCode.equals(keyboardCode.setChar('w'), ints)) {
                        api.ConsoleSetCoordinateCursor(0, 1);
                        newLaterFor("later-on-start-audio-button-keybopard", 1, 0, 3, (i) -> {
                            if (i == 2) {
                                btnWhile.callEventFunctions(TButton.modeEventFunction.isPressedClick);
                                if (onfWhileAudio.get()) {
                                    btnWhile.setBg(colorANSI.GREEN);
                                } else {
                                    btnWhile.setBg(colorANSI.RED);
                                }
                            }
                        });
                        outTextToast("WHILE audio > " + onfWhileAudio.get(), ToastStatusOut.DONE);
                    } else if (keyboardCode.equals(keyboardCode.setChar('+'), ints)) {
                        final int newVolumeNm = scrollBarVolume.readPosition() < 100 ? scrollBarVolume.readPosition() + 1 : 100;
                        scrollBarVolume.setCurrentCursor(newVolumeNm);
                        scrollBarVolume.callEventFunctions(TScrollBar.modeEventFunction.isPressedWhile);
                        //outTextToast("VOLUME audio > PLUS [" + outNumberVolume.getText() + " %]", ToastStatusOut.DONE);
                    } else if (keyboardCode.equals(keyboardCode.setChar('-'), ints)) {
                        final int newVolumeNm = scrollBarVolume.readPosition() > 0 ? scrollBarVolume.readPosition() - 1 : 0;
                        scrollBarVolume.setCurrentCursor(newVolumeNm);
                        scrollBarVolume.callEventFunctions(TScrollBar.modeEventFunction.isPressedWhile);
                        //outTextToast("VOLUME audio > MINUS [" + outNumberVolume.getText() + " %]", ToastStatusOut.DONE);
                    } else if (keyboardCode.equals(keyboardCode.setChar('i'), ints)) {

                    }
                }
            }
        };
        setKeyboardListener(key);

        outTextToast("for read info click button 'i'", ToastStatusOut.DEFAULT);
    }

    private static String getTextInSc(String textin) {
        StringBuilder out = new StringBuilder();
        boolean d1 = false;
        for (char i : textin.toCharArray()) {
            if (i == ']') break;
            if (d1) {
                out.append(i);
            }
            if (i == '[') d1 = true;
        }

        return out.toString();
    }

    @Override
    public void onDisabled() {
        api.ConsolePrintln("\033[91m exit is prgram jar \033[0m");
    }

    /**
     * command list:
     *   |1  - set audio path            = set path [path]
     *   |2  - set audio name            = set name [name.pm3]
     *   |3  - set volume                = set volume 0..100
     *   |3  - start audio               = run
     *   |4  - stop audio                = stop
     *   |5  - pause                     = pause
     *   |6  - unpause                   = pause
     *   |7  - audio right              = right
     *   |8  - audio left               = left
     *   |9 - while all audio           = while [true/false]
     * @param com command
     */
    @Override
    public void ConsoleCallCommand(String com) {
        final String[] comm = com.split(" ");

        try {
            if ("set".equals(comm[0])) {
                if ("path".equals(comm[1])) {
                    pathMainAudio.setText(getTextInSc(comm[2]));
                } else if ("name".equals(comm[1])) {
                    final List<String> listFilesAll = readListFiles(pathMainAudio.getText());
                    if (listFilesAll != null) {
                        if (!listFilesAll.isEmpty()) {
                            final String outName = getTextInSc(comm[2]);
                            if (listFilesAll.contains(outName)) {
                                dropListAudio.setPositionString(getTextInSc(comm[2]));
                            } else {
                                api.ConsolePrintErr("Error JAudioOut", "process -> " + getNameCurrentProcess(), "error in call command [set name]", "name not in path list");
                            }
                        } else {
                            api.ConsolePrintErr("Error JAudioOut", "process -> " + getNameCurrentProcess(), "error in call command [set name], path void");
                        }
                    }
                } else if ("volume".equals(comm[1])) {
                    final int getVolumeInt = Integer.parseInt(comm[2]);
                    if (getVolumeInt < 0 || getVolumeInt > 100) {
                        api.ConsolePrintErr("Error JAudioOut", "process -> " + getNameCurrentProcess(), "error in call command [set volume]", "if (volume < 0 || volume > 100) -> error set (0..100)");
                    } else {
                        scrollBarVolume.setCurrentCursor(getVolumeInt);
                        scrollBarVolume.callEventFunctions(TScrollBar.modeEventFunction.isPressedWhile);
                    }
                }
                api.resetSaveCurrentJC();
            } else if ("run".equals(comm[0])) {
                btnStart.callEventFunctions(TButton.modeEventFunction.isPressedClick);
            } else if ("stop".equals(comm[0])) {
                btnStop.callEventFunctions(TButton.modeEventFunction.isPressedClick);
            } else if ("pause".equals(comm[0])) {
                btnPause.callEventFunctions(TButton.modeEventFunction.isPressedClick);
            } else if ("unpause".equals(comm[0])) {
                btnUnPause.callEventFunctions(TButton.modeEventFunction.isPressedClick);
            } else if ("left".equals(comm[0])) {
                btnFileDo.callEventFunctions(TButton.modeEventFunction.isPressedClick);
            } else if ("right".equals(comm[0])) {
                btnFileP.callEventFunctions(TButton.modeEventFunction.isPressedClick);
            } else if ("while".equals(comm[0])) {
                final boolean currentOnfWhile = Boolean.parseBoolean(comm[1]);
                onfWhileAudio.set(!currentOnfWhile);
                btnWhile.callEventFunctions(TButton.modeEventFunction.isPressedClick);
                if (currentOnfWhile) {
                    btnWhile.setBg(colorANSI.GREEN);
                } else {
                    btnWhile.setBg(colorANSI.RED);
                }
            } else {
                api.ConsolePrintErr("Error JAudioOut", "process -> " + getNameCurrentProcess(), "error in command", "not command > " + com + " <");
            }
        } catch (Exception e) {
            api.ConsolePrintErr("Error AudioOut", "process -> " + getNameCurrentProcess(), "error command", "<Exception>", " e -> " + e.getMessage());
        }
    }

    @Override
    public void loop() {
        super.loop();
    }
}