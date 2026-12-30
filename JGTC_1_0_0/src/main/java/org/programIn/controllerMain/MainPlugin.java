package org.programIn.controllerMain;

import org.programIn.controllerMain.SystemOsInfo;

import api.com.ConsoleApiClassMain;
import jlti.util.Color.colorANSI;
import jlti.util.text.CharLine;
import jlti.view.TButton;
import jlti.view.TLabel;
import jlti.view.TCanvas;
import jlti.view.TDropList;
import jlti.view.TEntryText;
import jlti.view.TView;
import jlti.util.Time;
import jlti.view.TEntry;
import jlti.view.TSwitchButton;
import jlti.meta.metaLibrary;

import org.example.Main;
import org.openDJC.DataProgramRunnable;
import org.openDJC.openJC;

import oshi.SystemInfo;
import oshi.hardware.*;
import oshi.util.FormatUtil;

import java.io.File;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

import static org.programIn.controllerMain.MainPluginOSHI.*;

public final class MainPlugin extends ConsoleApiClassMain {
    @Override
    public void initSettingsPlugin() {
        onfGraphics = true;
    }

    private volatile boolean onfWhileVirtualThread = true;

    private volatile int onfCurrentThread = 0;
    private volatile boolean once = false;
    private volatile String modeCurrent = null;

    volatile long outFreeRam = 0L;
    volatile double outCpuCurrentTemp = 0.0, outCurrentCpuFreq = 0.0, outTempDisk = 0.0;

    private volatile NetworkSpeed networkSpeed = new NetworkSpeed(0, 0);
    private volatile Map<String, DataProcessorInfoCurrent> infoCpusCurrent = new ConcurrentHashMap<>();

    private void createWindowCanvas(TCanvas canvas, int x, int y, int width, int height, colorANSI bg, colorANSI fg) {
        canvas.createTxLineH(x, y, width + 1, bg, fg, CharLine.Type.I);
        canvas.createTxLineH(x, y + height, width + 1, bg, fg, CharLine.Type.I);
        canvas.createTxLineV(x, y, height, bg, fg, CharLine.Type.I);
        canvas.createTxLineV(x + width, y, height, bg, fg, CharLine.Type.I);
        canvas.createText(x, y, String.valueOf(CharLine.LineYDR(CharLine.Type.I)), bg, fg);
        canvas.createText(x + width, y, String.valueOf(CharLine.LineYDL(CharLine.Type.I)), bg, fg);
        canvas.createText(x, y + height, String.valueOf(CharLine.LineYUR(CharLine.Type.I)), bg, fg);
        canvas.createText(x + width, y + height, String.valueOf(CharLine.LineYUL(CharLine.Type.I)), bg, fg);
    }

    private void closeMain() {
        delLater("later-out-info");
    }

    private void openMain(final TCanvas canvas) {
        createWindowCanvas(canvas, 0, 2, 13, 3, colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(1, 2, "[power jgtc]", colorANSI.BLUE, colorANSI.WHITE);

        final TButton btnexit = new TButton();
        btnexit.setAll("jgtc off", 2, 4, 0, 2, 12, 1, colorANSI.BLUE, colorANSI.RED, -1);
        btnexit.isPressedClick(apiRoot::ShutDownNow);
        ThisView[16] = btnexit;

        final TButton btnreboot = new TButton();
        btnreboot.setAll("jgtc reboot", 2, 5, 0, 3, 12, 1, colorANSI.BLUE, colorANSI.RED, -1);
        btnreboot.isPressedClick(apiRoot::Reboot);
        ThisView[17] = btnreboot;

        createWindowCanvas(canvas, 14, 2, 13, 3, colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(15, 2, "[ power os ]", colorANSI.BLUE, colorANSI.WHITE);

        final TButton btnshutdownos = new TButton();
        btnshutdownos.setAll("shutdown os", 16, 4, 1, 2, 12, 1, colorANSI.BLUE, colorANSI.RED, -1);
        btnshutdownos.isPressedClick(apiRoot::ShutDownNowOs);
        ThisView[18] = btnshutdownos;

        final TButton btnrebootos = new TButton();
        btnrebootos.setAll("reboot os", 16, 5, 1, 3, 12, 1, colorANSI.BLUE, colorANSI.RED, -1);
        btnrebootos.isPressedClick(apiRoot::RebootOs);
        ThisView[19] = btnrebootos;

        createWindowCanvas(canvas, 0, 6, 27, 7, colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(5, 6, "[ info config ui ]", colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(1, 7,  "width            = " + configList.readInt("resizes", "currentWidth"), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(1, 8,  "height           = " + configList.readInt("resizes", "currentHeight"), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(1, 9,  "min-width        = " + configList.readInt("resizes", "minWidth"), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(1, 10, "min-width        = " + configList.readInt("resizes", "minHeight"), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(1, 11, "onfResizeAuto    = " + configList.readBoolean("resizes", "onfResizeAuto"), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(1, 12, "maxBufferConsole = " + configList.readInt("console", "maxBufferConsole"), colorANSI.BLUE, colorANSI.WHITE);


        createWindowCanvas(canvas, 0, 14, 90, 12, colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(1, 15, "        [motherboard]", colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(32, 15, "        [ OS ]", colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(32, 18, "        [ NET ]", colorANSI.BLUE, colorANSI.WHITE);
        canvas.createTxLineV(30, 15, 12, colorANSI.BLUE, colorANSI.WHITE, CharLine.Type.I);
        canvas.createText(30, 14, String.valueOf(CharLine.LineHD(CharLine.Type.I)), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(30, 26, String.valueOf(CharLine.LineHU(CharLine.Type.I)), colorANSI.BLUE, colorANSI.WHITE);
        createWindowCanvas(canvas, 28, 2, 20, 11, colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(33, 2, "[info mem]", colorANSI.BLUE, colorANSI.WHITE);
        createWindowCanvas(canvas, 49, 2, 20, 11, colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(56, 2, "[ GPU ]", colorANSI.BLUE, colorANSI.WHITE);
        createWindowCanvas(canvas, 70, 2, 20, 11, colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(77, 2, "[ DISK ]", colorANSI.BLUE, colorANSI.WHITE);
        createWindowCanvas(canvas, 91, 2, 25, 11, colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(100, 2, "[ CPU ]", colorANSI.BLUE, colorANSI.WHITE);
        createWindowCanvas(canvas, 91, 14, 25, 12, colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(98, 14, "[ MONITOR ]", colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(75, 15, "[ JGTC ]", colorANSI.BLUE, colorANSI.WHITE);
        canvas.createTxLineV(67, 15, 12, colorANSI.BLUE, colorANSI.WHITE, CharLine.Type.I);
        canvas.createText(67, 14, String.valueOf(CharLine.LineHD(CharLine.Type.I)), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(67, 26, String.valueOf(CharLine.LineHU(CharLine.Type.I)), colorANSI.BLUE, colorANSI.WHITE);

        TEntryText outInfoJGTC = new TEntryText();
        outInfoJGTC.setAll(String.format("version - %s\nJLTI version - %s", MainClass.versionProgram, metaLibrary.version()), 69, 17, 2, 4, 20, 10, colorANSI.BLUE, colorANSI.WHITE);
        outInfoJGTC.setWriterViewOnf(false);
        ThisView[20] = outInfoJGTC;

        try {
            SystemInfo si = new SystemInfo();
            HardwareAbstractionLayer hal = si.getHardware();
            GlobalMemory memory = hal.getMemory();
            ComputerSystem computerSystem = hal.getComputerSystem();
            oshi.hardware.Firmware firmware = computerSystem.getFirmware();
            List<PhysicalMemory> physicalMemories = memory.getPhysicalMemory();

            final long uptimeSeconds = si.getOperatingSystem().getSystemUptime();
            final long days = uptimeSeconds / 86400;
            final long hrs = (uptimeSeconds % 86400) / 3600;
            final long mins = (uptimeSeconds % 3600) / 60;
            final long secs = uptimeSeconds % 60;
            canvas.createText(32, 16, "UpTimePc - " + String.format("%d / [%02d:%02d:%02d]", days, hrs, mins, secs), colorANSI.BLUE, colorANSI.WHITE);
            TEntry outInfoNameOs = new TEntry();
            outInfoNameOs.setAll("name os - " + si.getOperatingSystem().toString(), 33, 18, 1, 4, colorANSI.BLUE, colorANSI.WHITE, 22, -1);
            ThisView[21] = outInfoNameOs;

            TEntryText outInfoMotherboard = new TEntryText();
            outInfoMotherboard.setAll("", 2, 17, 0, 4, 29, 8, colorANSI.BLUE, colorANSI.WHITE);
            outInfoMotherboard.setWriterViewOnf(false);
            outInfoMotherboard.insertText("builder   - " + computerSystem.getManufacturer() + "\n");
            outInfoMotherboard.insertText("model     - " + computerSystem.getModel() + "\n");
            outInfoMotherboard.insertText("serialNM  - " + computerSystem.getSerialNumber() + "\n");
            outInfoMotherboard.insertText("           [BIOS]\n");
            outInfoMotherboard.insertText("creater BIOS  : " + firmware.getManufacturer() + '\n');
            outInfoMotherboard.insertText("name/version  : " + firmware.getName() + '\n');
            outInfoMotherboard.insertText("version build : " + firmware.getVersion() + '\n');
            outInfoMotherboard.insertText("date release  : " + (firmware.getReleaseDate() != null ? firmware.getReleaseDate() : "null") + '\n');
            ThisView[22] = outInfoMotherboard;

            TEntryText outInfoCurrentSOcketCPU = new TEntryText();
            outInfoCurrentSOcketCPU.setAll("null", 93, 8, 5, 4, 24, 6, colorANSI.BLUE, colorANSI.WHITE);
            outInfoCurrentSOcketCPU.setWriterViewOnf(false);
            ThisView[23] = outInfoCurrentSOcketCPU;

            TDropList dropListCPU = new TDropList();
            TDropList.createList listCPU;
            Map<String, DataProcessorInfo> mapInfoCPUSocket = getProcessorsMapNamed(si);
            if (mapInfoCPUSocket.isEmpty()) {
                listCPU = new TDropList.createList(1);
                listCPU.add("null", 0);
            } else {
                listCPU = new TDropList.createList(mapInfoCPUSocket.size());

                int j = 0;
                for (Map.Entry<String, DataProcessorInfo> i : mapInfoCPUSocket.entrySet()) {
                    listCPU.add(i.getKey(), j);
                    j++;
                }
            }

            dropListCPU.setAll(93, 4, 5, 2, 24, colorANSI.BLUE, colorANSI.WHITE, listCPU);
            dropListCPU.isPressedWhile(() -> {
                final String nameCurrentProcessor = dropListCPU.readPositionString();
                final DataProcessorInfo outInfoCPU = mapInfoCPUSocket.get(nameCurrentProcessor);

                if (outInfoCPU != null) {
                    outInfoCurrentSOcketCPU.setText(String.format("name       - %s\nMaxFreqMHz - %d\ncores      - %d\nthreads    - %d", outInfoCPU.name(), outInfoCPU.MaxFreqMHz(), outInfoCPU.cores(), outInfoCPU.threads()));
                } else {
                    outInfoCurrentSOcketCPU.setText("null info");
                }
            });
            dropListCPU.callEventFunctions(TDropList.modeEventFunction.isPressedWhile);

            ThisView[24] = dropListCPU;

            TEntryText outInfoCurrentProcessor = new TEntryText();
            outInfoCurrentProcessor.setAll("null", 93, 5, 5, 3, 24, 3, colorANSI.BLUE, colorANSI.WHITE);
            outInfoCurrentProcessor.setWriterViewOnf(false);
            ThisView[25] = outInfoCurrentProcessor;

            canvas.createText(29, 4, String.format("total - %d MB", (memory.getTotal() / (1024 * 1024))), colorANSI.BLUE, colorANSI.WHITE);
            TLabel outFreeMemory = new TLabel();
            outFreeMemory.setAll("-", 30, 6, colorANSI.BLUE, colorANSI.WHITE, 19, -1);
            ThisView[26] = outFreeMemory;

            TEntryText outDataSlotsMemory = new TEntryText();
            outDataSlotsMemory.setAll("", 30, 7, 2, 3, 19, 7, colorANSI.BLUE, colorANSI.WHITE);
            outDataSlotsMemory.setWriterViewOnf(false);
            ThisView[27] = outDataSlotsMemory;

            TDropList listSlotMemory = new TDropList();
            TDropList.createList listSlot;
            if (physicalMemories.size() < 1) {
                listSlot = new TDropList.createList(1);
                listSlot.add("null", 0);
            } else {
                listSlot = new TDropList.createList(physicalMemories.size());
                if (!physicalMemories.isEmpty()) {
                    for (int i = 0; i < physicalMemories.size(); i++) {
                        listSlot.add("slot-" + i, i);
                    }
                }
            }
            listSlotMemory.setAll(30, 4, 2, 2, 14, colorANSI.BLUE, colorANSI.WHITE, listSlot);

            if (!physicalMemories.isEmpty()) {
                List<PhysicalMemory> physicalMemory = memory.getPhysicalMemory();
                listSlotMemory.isPressedWhile(() -> {
                    final int slot = listSlotMemory.readPositionInt();
                    final PhysicalMemory ram = physicalMemory.get(slot);

                    try {
                        final long speedMhz = ram.getClockSpeed() / 1_000_000;
                        outDataSlotsMemory.setText(String.format("type - %s\ntotal - %d MB\nmax - %s\nbuilder - %s", ram.getMemoryType(), (ram.getCapacity() / (1024 * 1024)), (speedMhz > 0 ? speedMhz + " MHz" : "error read"), ram.getManufacturer()));
                    } catch (Exception e) {
                        outDataSlotsMemory.setText("null slot\n " + e.toString());
                    }
                });
                listSlotMemory.callEventFunctions(TDropList.modeEventFunction.isPressedWhile);
            }

            ThisView[28] = listSlotMemory;

            TEntryText outInfoGPU = new TEntryText();
            outInfoGPU.setAll("", 51, 6, 3, 3, 19, 7, colorANSI.BLUE, colorANSI.WHITE);
            outInfoGPU.setWriterViewOnf(false);
            ThisView[29] = outInfoGPU;

            TLabel outCurrentTempVDI = new TLabel();
            outCurrentTempVDI.setAll("temp - " + getGpuTemperature("video-1", si), 51, 5, colorANSI.BLUE, colorANSI.WHITE, 19, -1);
            ThisView[30] = outCurrentTempVDI;

            TDropList dropGPUList = new TDropList();
            final Map<String, String> MapGPUName = getGpuNamesMap(si);
            final Map<String, Map<String, String>> mapInfo = getGpuInfoMap();
            final int sizeListGpuName = MapGPUName.size();
            TDropList.createList listGPU;
            if (sizeListGpuName >= 1) {
                listGPU = new TDropList.createList(sizeListGpuName);
                int j = 0;
                for (Map.Entry<String, String> i : MapGPUName.entrySet()) {
                    listGPU.add(i.getKey(), j);
                    j++;
                }
            } else {
                listGPU = new TDropList.createList(1);
                listGPU.add("null", 0);
            }
            dropGPUList.setAll(51, 4, 3, 2, 19, colorANSI.BLUE, colorANSI.WHITE, listGPU);

            dropGPUList.isPressedWhile(() -> {
                final String slotN = dropGPUList.readPositionString();
                outInfoGPU.setText("");

                for (Map.Entry<String, String> i : mapInfo.get(slotN).entrySet()) {
                    outInfoGPU.insertText(i.getKey() + " - " + i.getValue() + "\n");
                }
            });
            dropGPUList.callEventFunctions(TDropList.modeEventFunction.isPressedWhile);

            ThisView[31] = dropGPUList;

            TEntryText outInfoDisk = new TEntryText();
            outInfoDisk.setAll("", 72, 6, 4, 3, 19, 7, colorANSI.BLUE, colorANSI.WHITE);
            outInfoDisk.setWriterViewOnf(false);
            ThisView[32] = outInfoDisk;

            TDropList dropListDisk = new TDropList();
            final Map<String, Map<String, String>> mapInfoDisk = getPhysicalDisksWithAllLetters(si);
            final int sizeMapInfoDisk = mapInfoDisk.size();
            TDropList.createList listInfoDisk;
            if (sizeMapInfoDisk >= 1) {
                listInfoDisk = new TDropList.createList(sizeMapInfoDisk);
                int j = 0;
                for (Map.Entry<String, Map<String, String>> i : mapInfoDisk.entrySet()) {
                    listInfoDisk.add(i.getKey(), j);
                    j++;
                }
            } else {
                listInfoDisk = new TDropList.createList(1);
                listInfoDisk.add("null", 0);
            }
            dropListDisk.setAll(72, 4, 4, 2, 19, colorANSI.BLUE, colorANSI.WHITE, listInfoDisk);

            dropListDisk.isPressedWhile(() -> {
                final String outn = dropListDisk.readPositionString();
                final Map<String, String> outmap = mapInfoDisk.get(outn);

                outInfoDisk.setText("");
                for (Map.Entry<String, String> i : outmap.entrySet()) {
                    outInfoDisk.insertText(i.getKey() + " - " + i.getValue() + "\n");
                }
            });
            dropListDisk.callEventFunctions(TDropList.modeEventFunction.isPressedWhile);

            ThisView[33] = dropListDisk;

            TLabel outInfoTempDisk = new TLabel();
            outInfoTempDisk.setAll("", 72, 5, colorANSI.BLUE, colorANSI.WHITE, 19, -1);
            ThisView[34] = outInfoTempDisk;

            TEntryText outInfoInet = new TEntryText();
            outInfoInet.setAll("", 33, 20, -10, -10, 20, 2, colorANSI.BLUE, colorANSI.WHITE);
            ThisView[35] = outInfoInet;

            NetworkIF activeNet = NetworkUtils.getActiveNetworkInterface(si);
            TEntryText outStaticInfoNet = new TEntryText();
            outStaticInfoNet.setAll(String.format("all adapters len - %d\n-CURRENT ACTIVE ADAPTER\nadapter net - %s\nIPv4 - %s\nIPv6 - %s", hal.getNetworkIFs().size(), NetworkUtils.getAdapterName(activeNet), NetworkUtils.getIPv4(activeNet), NetworkUtils.getIPv6(activeNet)), 33, 22, 1, 5, 25, 5, colorANSI.BLUE, colorANSI.WHITE);
            outStaticInfoNet.setWriterViewOnf(false);
            ThisView[36] = outStaticInfoNet;

            TEntryText outStaticInfoMonitor = new TEntryText();
            outStaticInfoMonitor.setAll("null", 93, 17, 5, 6, 24, 10, colorANSI.BLUE, colorANSI.WHITE);
            outStaticInfoMonitor.setWriterViewOnf(false);
            ThisView[37] = outStaticInfoMonitor;

            TDropList dropMonitorsInfo = new TDropList();
            TDropList.createList listMonitors;
            Map<String, Map<String, Object>> mapInfoMonitors = getAllMonitorsInfoMap(si);
            if (mapInfoMonitors.isEmpty()) {
                listMonitors = new TDropList.createList(1);
                listMonitors.add("null", 0);
            } else {
                listMonitors = new TDropList.createList(mapInfoMonitors.size());

                int j = 0;
                for (Map.Entry<String, Map<String, Object>> i : mapInfoMonitors.entrySet()) {
                    listMonitors.add(i.getKey(), j);
                    j++;
                }
            }
            dropMonitorsInfo.setAll(93, 16, 5, 5, 24, colorANSI.BLUE, colorANSI.WHITE, listMonitors);
            dropMonitorsInfo.isPressedWhile(() -> {
                final String outNameMonitorCurrent = dropMonitorsInfo.readPositionString();
                final Map<String, Object> outDataInfoMonitor = mapInfoMonitors.get(outNameMonitorCurrent);

                if (outDataInfoMonitor != null) {
                    outStaticInfoMonitor.setText("");
                    for (Map.Entry<String, Object> i : outDataInfoMonitor.entrySet()) {
                        outStaticInfoMonitor.insertText(i.getKey() + " - " + i.getValue() + '\n');
                    }
                }
            });
            dropMonitorsInfo.callEventFunctions(TDropList.modeEventFunction.isPressedWhile);
            ThisView[38]  = dropMonitorsInfo;

            Thread.startVirtualThread(() -> {
                while (onfWhileVirtualThread && onfCurrentThread == 0) {
                    networkSpeed = measureCurrentSpeed(si);
                    Time.sleepml(300);
                }
            });

            Thread.startVirtualThread(() -> {
                while (onfWhileVirtualThread && onfCurrentThread == 0) {
                    infoCpusCurrent = getProcessorCPuCurrentInfo(si);
                    Time.sleepml(300);
                }
            });

            newLater("later-out-info", 100, () -> {
                try {
                    final String readesDrop = dropGPUList.readPositionString();
                    Thread.startVirtualThread(() -> {
                        outFreeRam = (memory.getAvailable()) / (1024 * 1024);
                        outCpuCurrentTemp = getGpuTemperature(readesDrop, si);
                        outCurrentCpuFreq = Math.round(getCurrentCpuFrequencyGhz(si) * 100.0) / 100.0;
                        outTempDisk = getDiskTemperature(readesDrop, si);
                    });
                } catch (Exception e) {

                }

                final String nameCurrentOpenCPUInfo = dropListCPU.readPositionString();
                final DataProcessorInfoCurrent outCurrentInfoCpuData = infoCpusCurrent.get(nameCurrentOpenCPUInfo);
                if (outCurrentInfoCpuData != null) {
                    outInfoCurrentProcessor.setText(String.format("CurrentFreqMHz - %d\ncurrentProc - %d\ntemp - %d", outCurrentInfoCpuData.currentFreqMHz(), outCurrentInfoCpuData.currentProcUser(), outCurrentInfoCpuData.currentTemp()));
                }

                outFreeMemory.setText(String.format("free - %d MB", outFreeRam));
                outCurrentTempVDI.setText("temp - " + outCpuCurrentTemp);
                outInfoTempDisk.setText("temp - " + outTempDisk);

                outInfoInet.setText(String.format("In - %s\nOut - %s", networkSpeed.getDownloadFormatted(), networkSpeed.getUploadFormatted()));
            });
        } catch (Exception e) {
            if (!once) {
                once = true;
                api.ConsolePrintErr("Error controllerMain", "mode main", "error oshi, in out info pc", "<Exception>", "out e -> ", e.toString());
            }
        }
    }

    private List<String> getListJCProgramInFolder(String path) {
        final File folder = new File(path);
        final File[] files = folder.listFiles();
        List<String> out = new ArrayList<>();

        if (files != null) {
            for (File f : files) {
                if (f.isFile()) {
                    final String[] i1 = f.getName().split("\\.");
                    if ("jar".equals(i1[1])) {
                        out.add(i1[0]);
                    }
                }
            }
        }

        return out;
    }

    private void openJCController(final TCanvas canvas) {
        createWindowCanvas(canvas, 0, 2, 60, 8, colorANSI.BLUE, colorANSI.WHITE);
        canvas.createTxLineH(1, 4, 60, colorANSI.BLUE, colorANSI.WHITE, CharLine.Type.I);
        canvas.createText(0, 4, String.valueOf(CharLine.LineVR(CharLine.Type.I)), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(60, 4, String.valueOf(CharLine.LineVL(CharLine.Type.I)), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(25, 2, "[main jc]", colorANSI.BLUE, colorANSI.WHITE);

        TDropList listProgramJC = new TDropList();
        TDropList.createList listJC = new TDropList.createList(JCProgram.ProgramRunnable.size());
        int j = 0;
        for (Map.Entry<String, DataProgramRunnable> i : JCProgram.ProgramRunnable.entrySet()) {
            listJC.add(i.getKey(), j);
            j++;
        }
        listProgramJC.setAll(2, 4, 0, 2, 46, colorANSI.BLUE, colorANSI.WHITE, listJC);
        ThisView[16] = listProgramJC;

        canvas.createText(1, 5, "loop      - ", colorANSI.BLUE, colorANSI.WHITE);
        TSwitchButton switchLoop = new TSwitchButton();
        switchLoop.setAll(14, 6, 0, 3, colorANSI.BLUE, colorANSI.WHITE, 'I', 'O');
        switchLoop.isPressedClick(() -> {
            final String outn = listProgramJC.readPositionString();
            final DataProgramRunnable data = JCProgram.ProgramRunnable.get(outn);
            data.onfLoop = !switchLoop.readOnf();
            functionOutInfoCurrentRunJCProgramInTable();
        });
        switchLoop.isLeaveClick(() -> switchLoop.setBg(switchLoop.readOnf() ? colorANSI.GREEN : colorANSI.RED));
        ThisView[17] = switchLoop;

        canvas.createText(1, 6, "keyboard  - ", colorANSI.BLUE, colorANSI.WHITE);
        TSwitchButton switchKeyboard = new TSwitchButton();
        switchKeyboard.setAll(14, 7, 0, 4, colorANSI.BLUE, colorANSI.WHITE, 'I', 'O');
        switchKeyboard.isPressedClick(() -> {
            final String outn = listProgramJC.readPositionString();
            final DataProgramRunnable data = JCProgram.ProgramRunnable.get(outn);
            data.onReadKeyboard = !switchKeyboard.readOnf();
            functionOutInfoCurrentRunJCProgramInTable();
        });
        switchKeyboard.isLeaveClick(() -> switchKeyboard.setBg(switchKeyboard.readOnf() ? colorANSI.GREEN : colorANSI.RED));
        ThisView[18] = switchKeyboard;

        canvas.createText(1, 7, "keyTimeAl - ", colorANSI.BLUE, colorANSI.WHITE);
        TSwitchButton switchKeyboardAuto = new TSwitchButton();
        switchKeyboardAuto.setAll(14, 8, 0, 5, colorANSI.BLUE, colorANSI.WHITE, 'I', 'O');
        switchKeyboardAuto.isPressedClick(() -> {
            final String outn = listProgramJC.readPositionString();
            final DataProgramRunnable data = JCProgram.ProgramRunnable.get(outn);
            data.onfKeyboardMode = !switchKeyboardAuto.readOnf();
            functionOutInfoCurrentRunJCProgramInTable();
        });
        switchKeyboardAuto.isLeaveClick(() -> switchKeyboardAuto.setBg(switchKeyboardAuto.readOnf() ? colorANSI.GREEN : colorANSI.RED));
        ThisView[19] = switchKeyboardAuto;

        final String outn = listProgramJC.readPositionString();
        final DataProgramRunnable data = JCProgram.ProgramRunnable.get(outn);
        switchLoop.setTypeOnf(data.onfLoop);
        switchLoop.setBg(switchLoop.readOnf() ? colorANSI.GREEN : colorANSI.RED);
        switchKeyboard.setTypeOnf(data.onReadKeyboard);
        switchKeyboard.setBg(switchKeyboard.readOnf() ? colorANSI.GREEN : colorANSI.RED);
        switchKeyboardAuto.setTypeOnf(data.onfKeyboardMode);
        switchKeyboardAuto.setBg(data.onfKeyboardMode ? colorANSI.GREEN : colorANSI.RED);

        TButton btnStopProcess = new TButton();
        btnStopProcess.setAll("shutDownNow", 49, 4, 1, 2, 12, 1, colorANSI.BLUE, colorANSI.RED, -1);
        btnStopProcess.isPressedClick(() -> {
            final String out = listProgramJC.readPositionString();
            final DataProgramRunnable data1 = JCProgram.ProgramRunnable.get(out);
            if (data1 != null) {
                if (!"controllerMain".equals(data1.nameProcess)) {
                    final ConsoleApiClassMain plugin = data1.program;
                    if (plugin != null) {
                        plugin.onDisabled();
                        JCProgram.ProgramRunnable.remove(data1.nameProcess);
                    }
                    apiRoot.delFlagInDropList(data1.nameProcess);
                    apiRoot.setCurrentFlagIfIn("controllerMain");
                } else {
                    shutDownNow();
                    apiRoot.ConsoleSetCoordinateCursorADM(0, 0);
                }
            }

            final TButton btnReboot = (TButton) ThisView[49];
            btnReboot.Click();
        });
        ThisView[20] = btnStopProcess;

        canvas.createTxLineV(15, 5, 4, colorANSI.BLUE, colorANSI.WHITE, CharLine.Type.I);
        canvas.createTxLineH(1, 8, 60, colorANSI.BLUE, colorANSI.WHITE, CharLine.Type.I);
        canvas.createText(0, 8, String.valueOf(CharLine.LineVR(CharLine.Type.I)), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(60, 8 , String.valueOf(CharLine.LineVL(CharLine.Type.I)), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(15, 8, String.valueOf(CharLine.LineHU(CharLine.Type.I)), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(15, 4, String.valueOf(CharLine.LineHD(CharLine.Type.I)), colorANSI.BLUE, colorANSI.WHITE);
        TEntryText outStaticInfo = new TEntryText();
        outStaticInfo.setAll(String.format("time-s   > [%s] | [%s]\nroot-onf > %b", data.time_hms, data.time_dmy, data.onfRoot), 18, 6, 1, 3, 43, 2, colorANSI.BLUE, colorANSI.WHITE);
        outStaticInfo.setWriterViewOnf(false);
        ThisView[21] = outStaticInfo;

        listProgramJC.isLeaveIfExit(() -> {
            final String outName = listProgramJC.readPositionString();
            DataProgramRunnable outData = JCProgram.ProgramRunnable.get(outName);

            if (outData != null) {
                outStaticInfo.setText(String.format("time-s   > [%s] | [%s]\nroot-onf > %b", outData.time_hms, outData.time_dmy, outData.onfRoot));

                switchLoop.setTypeOnf(outData.onfLoop);
                switchLoop.setBg(switchLoop.readOnf() ? colorANSI.GREEN : colorANSI.RED);
                switchKeyboard.setTypeOnf(outData.onReadKeyboard);
                switchKeyboard.setBg(switchKeyboard.readOnf() ? colorANSI.GREEN : colorANSI.RED);
                switchKeyboardAuto.setTypeOnf(outData.onfKeyboardMode);
                switchKeyboardAuto.setBg(switchKeyboardAuto.readOnf() ? colorANSI.GREEN : colorANSI.RED);
            } else {
                callOpens(((TDropList)ThisView[47]), canvas);
            }
        });

        TEntry inputCommandInJC = new TEntry();
        inputCommandInJC.setAll("", 2, 10, 0, 6, colorANSI.BLACK, colorANSI.WHITE, 52, -1);
        ThisView[22] = inputCommandInJC;

        TButton btnEnterInputCommandJC = new TButton();
        btnEnterInputCommandJC.setAll("enter", 55, 10, 1, 6, 5, 1, colorANSI.GREEN, colorANSI.WHITE, -1);
        btnEnterInputCommandJC.isPressedClick(() -> {
            final String nameJC = listProgramJC.readPositionString();
            final DataProgramRunnable dataJC = JCProgram.ProgramRunnable.get(nameJC);

            if (dataJC != null) {
                dataJC.program.ConsoleCallCommand(inputCommandInJC.getText());
                inputCommandInJC.setText("");
                callOpens(((TDropList)ThisView[47]), canvas);
            } else {
                api.ConsolePrintErr("Error ControllerMain", "in openJCController", "in enter command", "dataJC == null");
            }
        });
        ThisView[23] = btnEnterInputCommandJC;

        createWindowCanvas(canvas, 61, 2, 55, 8, colorANSI.BLUE, colorANSI.WHITE);
        canvas.createTxLineH(62, 4, 55, colorANSI.BLUE, colorANSI.WHITE, CharLine.Type.I);
        canvas.createText(61, 4, String.valueOf(CharLine.LineVR(CharLine.Type.I)), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(116, 4, String.valueOf(CharLine.LineVL(CharLine.Type.I)), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createTxLineH(62, 7, 55, colorANSI.BLUE, colorANSI.WHITE, CharLine.Type.I);
        canvas.createText(61, 7, String.valueOf(CharLine.LineVR(CharLine.Type.I)), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(116, 7, String.valueOf(CharLine.LineVL(CharLine.Type.I)), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(76, 2, "[controller create process]", colorANSI.BLUE, colorANSI.WHITE);
        final List<String> listNameProgramJC = getListJCProgramInFolder("dir0/program");

        TDropList dropListJCProgramInFolder = new TDropList();
        TDropList.createList listJCProgramINFolder;
        if (listNameProgramJC.isEmpty()) {
            listJCProgramINFolder = new TDropList.createList(1);
            listJCProgramINFolder.add("null", 0);
        } else {
            listJCProgramINFolder = new TDropList.createList(listNameProgramJC.size());
            j = 0;
            for (String i : listNameProgramJC) {
                listJCProgramINFolder.add(i, j);
                j++;
            }
        }

        dropListJCProgramInFolder.setAll(63, 4, 2, 2, 54, colorANSI.BLUE, colorANSI.WHITE, listJCProgramINFolder);
        ThisView[24] = dropListJCProgramInFolder;

        canvas.createText(62, 6, "root        - ", colorANSI.BLUE, colorANSI.WHITE);
        TSwitchButton switchOnfRootProgramJC = new TSwitchButton();
        switchOnfRootProgramJC.setAll(77, 7, 2, 4, colorANSI.RED, colorANSI.WHITE, 'I', 'O');
        switchOnfRootProgramJC.isLeaveClick(() -> switchOnfRootProgramJC.setBg(switchOnfRootProgramJC.readOnf() ? colorANSI.GREEN : colorANSI.RED));
        ThisView[25] = switchOnfRootProgramJC;

        canvas.createText(62, 5, "NameProcess - ", colorANSI.BLUE, colorANSI.WHITE);
        TEntry nameProcessJCProgram = new TEntry();
        nameProcessJCProgram.setAll(dropListJCProgramInFolder.readPositionString(), 77, 6, 2, 3, colorANSI.BLUE, colorANSI.WHITE, 40, -1);
        ThisView[26] = nameProcessJCProgram;

        dropListJCProgramInFolder.isPressedWhile(() -> nameProcessJCProgram.setText(dropListJCProgramInFolder.readPositionString()));

        TButton btnRunProgramJC = new TButton();
        btnRunProgramJC.setAll("run", 63, 9 , 2, 5, 3, 1, colorANSI.GREEN, colorANSI.WHITE, -1);
        btnRunProgramJC.isPressedClick(() -> {
            if (!JCProgram.ProgramRunnable.containsKey(nameProcessJCProgram.getText())) {
                final String nameProgramJCRun = "dir0/program/" + dropListJCProgramInFolder.readPositionString() + ".jar";
                JCProgram.RunOpenJC(nameProcessJCProgram.getText(), nameProgramJCRun, switchOnfRootProgramJC.readOnf(), MainClass.app, MainClass.bashMain, new openJC.RunOpenJCRunType(openJC.RunOpenJCRunType.DISK), JCProgram);
                callOpens(((TDropList) ThisView[47]), canvas);
            } else {
                api.ConsolePrintErr("Error ControllerMain", "in openJCController", "current nameProcess in ProgramRunnabled", "rename on new name process");
            }
        });
        ThisView[27] = btnRunProgramJC;

        TButton deleteProgramJCFolder = new TButton();
        deleteProgramJCFolder.setAll("delete", 67, 9, 3, 5, 6, 1, colorANSI.RED, colorANSI.WHITE, -1);
        deleteProgramJCFolder.isPressedClick(() -> {
            File file = new File("dir0/program/" + dropListJCProgramInFolder.readPositionString() + ".jar");

            if (!file.delete()) {
                api.ConsolePrintErr("Error MainController", "in openJCController", "in deleteProgramJCFolder", "error delete file");
            } else {
                listJCProgramINFolder.delItems(dropListJCProgramInFolder.readPositionString());
                callOpens(((TDropList)ThisView[47]), canvas);
            }
        });
        ThisView[28] = deleteProgramJCFolder;

        createWindowCanvas(canvas, 0, 11, 116, 15, colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(21, 11, "[list current JC]", colorANSI.BLUE, colorANSI.WHITE);

        TEntryText outInfoCurrentRunJCProgram = new TEntryText();
        outInfoCurrentRunJCProgram.setAll("null", 2, 13, 0, 7, 115, 14, colorANSI.BLUE, colorANSI.WHITE);
        outInfoCurrentRunJCProgram.setWriterViewOnf(false);
        ThisView[29] = outInfoCurrentRunJCProgram; // WARNING: outInfoCurrentRunJCProgram USED in functionOutInfoCurrentRunJCProgramInTable
        functionOutInfoCurrentRunJCProgramInTable();
    }

    private void functionOutInfoCurrentRunJCProgramInTable() {
        final TView _outInfoCurrentRunJCProgram = ThisView[29];
        if (_outInfoCurrentRunJCProgram instanceof TEntryText) {
            final TEntryText outInfoCurrentRunJCProgram = (TEntryText) _outInfoCurrentRunJCProgram;

            int maxKey = "key".length();
            for (Map.Entry<String, DataProgramRunnable> i : JCProgram.ProgramRunnable.entrySet()) {
                String k = i.getKey();
                if (k != null && k.length() > maxKey) maxKey = k.length();
            }

            String fmt = "%-4s | %-" + maxKey + "s | %-10s | %-8s | %-5s | %-5s | %-5s%n";

            StringBuilder sb = new StringBuilder();
            sb.append(String.format(fmt, "nm", "key", "time-start", "keyboard", "root", "loop", "AutoKeyBoard"));
            sb.append("-".repeat(4)).append("-+-")
                    .append("-".repeat(maxKey)).append("-+-")
                    .append("-".repeat(10)).append("-+-")
                    .append("-".repeat(8)).append("-+-")
                    .append("-".repeat(5)).append("-+-")
                    .append("-".repeat(5)).append("-+-")
                    .append("-".repeat(12)).append('\n');

            int j = 0;
            for (Map.Entry<String, DataProgramRunnable> i : JCProgram.ProgramRunnable.entrySet()) {
                final String name = i.getKey();
                final DataProgramRunnable data = i.getValue();

                if (data != null) {
                    String key = name != null ? name : "";
                    if (key.length() > maxKey) key = key.substring(0, maxKey - 1) + "…";

                    sb.append(String.format(fmt,
                            j++,
                            key,
                            data.time_hms != null ? data.time_hms : "-",
                            data.onReadKeyboard ? "true" : "false",
                            data.onfRoot ? "true" : "false",
                            data.onfLoop ? "true" : "false",
                            data.onfKeyboardMode ? "true" : "false"));
                }
            }

            outInfoCurrentRunJCProgram.setText(sb.toString());
        } else {
            api.ConsolePrintErr("Error ControllerMain", "in JC controller", "in ThisView[29], functionOutInfoCurrentRunJCProgramInTable", "instanceof == false");
        }
    }

    private void closeJCController() {

    }

    private void openOs(final TCanvas canvas) {
        String nameProcessor = "null";
        long totalMem = 0;
        try {
            SystemInfo si = new SystemInfo();
            HardwareAbstractionLayer hd = si.getHardware();
            CentralProcessor processor = hd.getProcessor();
            nameProcessor = processor.getProcessorIdentifier().getName().trim();
            GlobalMemory mem = hd.getMemory();
            totalMem = mem.getTotal();
        } catch (Exception e) {

        }
        SystemOsInfo infoOs = new SystemOsInfo();

        createWindowCanvas(canvas, 36, 3, 79, 15, colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(70, 3, "[info arch os]", colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(37, 4, String.format("os               : %s / %s", infoOs.getOsName(), infoOs.getCurrentOs()), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(37, 5, String.format("os version       : %s", infoOs.getOsVersion()), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(37, 6, String.format("os arch          : %s", infoOs.getOsArch()), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(37, 6, String.format("processor        : %s", nameProcessor), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(37, 7, String.format("total memory     : %s", FormatUtil.formatBytes(totalMem)), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(36, 8, String.valueOf(CharLine.LineVR(CharLine.Type.I)), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(115, 8, String.valueOf(CharLine.LineVL(CharLine.Type.I)), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createTxLineH(37, 8, 79, colorANSI.BLUE, colorANSI.WHITE, CharLine.Type.I);
        canvas.createText(72, 8, "[programs]", colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(37, 9, String.format("java version     : %s", infoOs.getJavaVersion()), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(37, 10, String.format("java vm name     : %s", infoOs.getJavaVmName()), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(37, 11, String.format("encoding         : %s", infoOs.getEncoding()), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(37, 12, String.format("color bus width  : %s", infoOs.getAnsiBus()), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(37, 13, String.format("jgtc version     : %s", infoOs.getVersionJgtc()), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(37, 14, String.format("jgtc date create : %s", MainClass.ConfigList.readString("main", "dateCreate")), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(37, 15, String.format("jgtc realise out : %s", MainClass.ConfigList.readString("main", "dateReliase")), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(37, 16, String.format("jgtc build code  : %s", MainClass.ConfigList.readInt("main", "build")), colorANSI.BLUE, colorANSI.WHITE);
        canvas.createText(37, 17, "path in : ", colorANSI.BLUE, colorANSI.WHITE);
        TEntry outInfoPathApp = new TEntry();
        outInfoPathApp.setAll(api.getPathInApp(), 48, 18, 0, 2, colorANSI.BLUE, colorANSI.WHITE, 68, -1);
        outInfoPathApp.setWriterViewOnf(false);
        ThisView[16] = outInfoPathApp;

        canvas.createText(1, 21, "© ReallocX686 2026-2027", colorANSI.BLUE, colorANSI.WHITE);

        TCanvas canvasOutInfoLogoOs = new TCanvas();
        canvasOutInfoLogoOs.setAll("", 1, 3, colorANSI.BLACK, colorANSI.WHITE, 33, 17, TCanvas.canvasWindowOnf.window, TCanvas.canvasStyle.line);
        ThisView[17] = canvasOutInfoLogoOs;
        infoOs.setImageInTCnavas(canvasOutInfoLogoOs, infoOs.getCurrentOs());
    }

    private void closeOs() {

    }

    private void clearMemViewMode() {
        for (int i = 16; i < 47; i++) {
            ThisView[i] = null;
        }
    }

    private void callOpens(final TDropList dropListMode, final TCanvas canvasMain) {
        final String mode = dropListMode.readPositionString();
        onfCurrentThread = dropListMode.readPositionInt();
        clearMemViewMode();
        canvasMain.cleanCanvas();
        canvasMain.createTxLineH(0, 1, api.ConsoleGetWidth() + 3, colorANSI.BLUE, colorANSI.WHITE, CharLine.Type.I);

        if ("main".equals(modeCurrent)) {
            closeMain();
        } else if ("jc".equals(modeCurrent)) {
            closeJCController();
        } else if ("os".equals(modeCurrent)) {
            closeOs();
        }

        modeCurrent = mode;

        if ("main".equals(mode)) {
            openMain(canvasMain);
        } else if ("jc".equals(mode)) {
            openJCController(canvasMain);
        } else if ("os".equals(mode)) {
            openOs(canvasMain);
        }
        api.resetSaveCurrentJC();
    }

    private openJC JCProgram;
    private Main MainClass;

    @Override
    public void onEnabled() {
        api.ConsolePrintln("\033[92mrunnable controllerMain.java\033[0m");
        if (getOnRoot()) {
            api.ConsolePrintln("controllerMain > root true");

            try {
                if (args.length >= 2) {
                    if (args[0] instanceof openJC && args[1] instanceof Main) {
                        JCProgram = (openJC) args[0];
                        MainClass = (Main) args[1];
                    } else {
                        throw new IllegalArgumentException("error instanceof");
                    }
                } else {
                    throw new IllegalArgumentException("error args len");
                }
            } catch (IllegalArgumentException e) {
                api.ConsolePrintErr("Error ControllerMain", "[onEnabled]", "<IllegalAccessException>", "error load object args");
            }

            final TCanvas canvasMain = new TCanvas();
            canvasMain.setAll("-", 1, 1, colorANSI.BLUE, colorANSI.WHITE, api.ConsoleGetWidth() + 3, api.ConsoleGetHeight() + 2, TCanvas.canvasWindowOnf.off, TCanvas.canvasStyle.line);
            canvasMain.createTxLineH(0, 1, api.ConsoleGetWidth() + 3, colorANSI.BLUE, colorANSI.WHITE, CharLine.Type.I);
            ThisView[0] = canvasMain;

            openMain(canvasMain);
            modeCurrent = "main";

            // <= 15

            final TDropList dropListMode = new TDropList();
            final TDropList.createList listtd = new TDropList.createList(3);
            listtd.add("main", 0);
            listtd.add("jc", 1);
            listtd.add("os", 2);
            dropListMode.setAll(1, 1, 0, 1, 15, colorANSI.BLUE, colorANSI.WHITE, listtd);
            // 16 - 46
            dropListMode.isLeaveIfExit(() -> callOpens(dropListMode, canvasMain));

            // >= 47

            ThisView[47] = dropListMode; // WARNING: dropListMode USED in openJCController

            final TLabel timelbl = new TLabel();
            timelbl.setAll("| time - [00:00:00] | Date - [00:00:0000] | ", 16, 1, colorANSI.BLUE, colorANSI.WHITE, 40, -1);
            final int[] varAdds = new int[] {1};
            newLater("time-later", 100, () -> {
                timelbl.setText(String.format("| time - [%s] | Date - [%s] | \033[38;5;%d;48;5;%dm#\033[0m", Time.timeFormat("HH:mm:ss"), Time.timeFormat("dd.MM.yyyy"), varAdds[0], varAdds[0]));
                if (varAdds[0] == 4) varAdds[0] = 1;
                else varAdds[0] = 4;
            });
            ThisView[48] = timelbl;

            final TButton rebootCurrentOpens = new TButton();
            rebootCurrentOpens.setAll("R", api.ConsoleGetWidth(), 1, 1, 1, 1, 1, colorANSI.BLUE, colorANSI.WHITE, -1);
            rebootCurrentOpens.isPressedClick(() -> callOpens(dropListMode, canvasMain));
            ThisView[49] = rebootCurrentOpens;

            final TButton exitInProgram = new TButton();
            exitInProgram.setAll("X", api.ConsoleGetWidth() + 1, 1, 2, 1, 1, 1, colorANSI.BLUE, colorANSI.RED, 1);
            exitInProgram.isPressedClick(() -> {
                apiRoot.ConsoleSetCoordinateCursorADM(0, 0);
                shutDownNow();
            });
            ThisView[50] = exitInProgram;
        } else {
            api.ConsolePrintErr("ERROR controllerMian", "root == false");
            final TLabel errorlbl = new TLabel();
            errorlbl.setAll("ERROR root used", 5, 5, colorANSI.RED, colorANSI.WHITE, 15, -1);
            ThisView[0] = errorlbl;
        }
    }

    @Override
    public void onDisabled() {
        onfWhileVirtualThread = false;
        delLater("time-later");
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