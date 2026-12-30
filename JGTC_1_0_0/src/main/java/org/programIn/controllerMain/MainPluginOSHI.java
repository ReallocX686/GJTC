package org.programIn.controllerMain;

import oshi.SystemInfo;
import oshi.hardware.*;
import oshi.util.EdidUtil;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class MainPluginOSHI {
    public static Map<String, String> getGpuNamesMap(SystemInfo si) {
        Map<String, String> gpuMap = new HashMap<>();

        List<GraphicsCard> cards = si.getHardware().getGraphicsCards();

        for (int i = 0; i < cards.size(); i++) {
            String gpuId = "video-" + (i + 1);
            String gpuName = cards.get(i).getName();
            gpuMap.put(gpuId, gpuName);
        }

        return gpuMap;
    }

    public static double getGpuTemperature(String videoId, SystemInfo si) {
        List<GraphicsCard> cards = si.getHardware().getGraphicsCards();

        int index = Integer.parseInt(videoId.replaceAll("\\D+", "")) - 1;

        if (index < 0 || index >= cards.size()) return 0.0;

        String cardName = cards.get(index).getName().toLowerCase();
        String os = System.getProperty("os.name").toLowerCase();

        if (cardName.contains("nvidia")) {
            try {
                String cmd = os.contains("win")
                        ? "cmd.exe /c nvidia-smi --query-gpu=temperature.gpu --format=csv,noheader,nounits"
                        : "nvidia-smi --query-gpu=temperature.gpu --format=csv,noheader,nounits";

                Process p = Runtime.getRuntime().exec(cmd);
                BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
                String line = r.readLine();

                if (line != null && !line.trim().isEmpty()) {
                    int currentLine = 0;
                    while (line != null) {
                        if (currentLine == index) {
                            return Double.parseDouble(line.trim());
                        }
                        line = r.readLine();
                        currentLine++;
                    }
                }
            } catch (Exception ignored) {}
        }
        else if ((cardName.contains("amd") || cardName.contains("radeon")) && os.contains("win")) {
            try {
                String cmdTemp = "powershell -Command \"(Get-CimInstance -Namespace root\\wmi -ClassName MSAcpi_ThermalZoneTemperature).CurrentTemperature\"";
                Process pTemp = Runtime.getRuntime().exec(cmdTemp);
                String tempLine = new BufferedReader(new InputStreamReader(pTemp.getInputStream())).readLine();
                if (tempLine != null && !tempLine.trim().isEmpty()) {
                    return (Double.parseDouble(tempLine.trim()) - 2732) / 10.0;
                }
            } catch (Exception ignored) {}
        }

        double fallback = si.getHardware().getSensors().getCpuTemperature();
        return fallback > 0 ? fallback : 0.0;
    }

    public static Map<String, Map<String, String>> getGpuInfoMap() {
        Map<String, Map<String, String>> mainMap = new HashMap<>();
        SystemInfo si = new SystemInfo();
        Sensors sensors = si.getHardware().getSensors();
        String os = System.getProperty("os.name").toLowerCase();

        int cardIndex = 1;

        for (GraphicsCard card : si.getHardware().getGraphicsCards()) {
            Map<String, String> gpuDetails = new HashMap<>();
            String cardName = card.getName();

            gpuDetails.put("model", cardName);
            gpuDetails.put("vendor", card.getVendor());
            gpuDetails.put("vram", (card.getVRam() / (1024 * 1024)) + " MB");

            String lowerName = cardName.toLowerCase();

            if (lowerName.contains("nvidia")) {
                try {
                    String cmd = os.contains("win")
                            ? "cmd.exe /c nvidia-smi --query-gpu=clocks.max.graphics,clocks.max.memory,temperature.gpu --format=csv,noheader,nounits"
                            : "nvidia-smi --query-gpu=clocks.max.graphics,clocks.max.memory,temperature.gpu --format=csv,noheader,nounits";
                    Process p = Runtime.getRuntime().exec(cmd);
                    BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
                    String line = r.readLine();
                    if (line != null && !line.trim().isEmpty()) {
                        String[] params = line.split(", ");
                        if (params.length >= 3) {
                            gpuDetails.put("core_clock_max", params[0] + " MHz");
                            gpuDetails.put("memory_clock_max", params[1] + " MHz");
                            gpuDetails.put("temperature", params[2] + " °C");
                        }
                    }
                } catch (Exception e) {
                    gpuDetails.put("status", "NVIDIA SMI error");
                }
            }
            else if (lowerName.contains("amd") || lowerName.contains("radeon")) {
                try {
                    if (os.contains("win")) {
                        String cmdFreq = "powershell -Command \"(Get-Counter '\\GPU Engine(*)\\Core Clock').CounterSamples.CookedValue\"";
                        Process pFreq = Runtime.getRuntime().exec(cmdFreq);
                        String freqLine = new BufferedReader(new InputStreamReader(pFreq.getInputStream())).readLine();
                        if (freqLine != null && !freqLine.trim().isEmpty()) {
                            gpuDetails.put("core_clock_current", String.format("%.0f", Double.parseDouble(freqLine.trim())) + " MHz");
                        }

                        String cmdTemp = "powershell -Command \"(Get-CimInstance -Namespace root\\wmi -ClassName MSAcpi_ThermalZoneTemperature).CurrentTemperature\"";
                        Process pTemp = Runtime.getRuntime().exec(cmdTemp);
                        String tempLine = new BufferedReader(new InputStreamReader(pTemp.getInputStream())).readLine();
                        if (tempLine != null && !tempLine.trim().isEmpty()) {
                            double tempC = (Double.parseDouble(tempLine.trim()) - 2732) / 10.0;
                            gpuDetails.put("temperature", String.format("%.1f", tempC) + " °C");
                        } else {
                            double fallback = sensors.getCpuTemperature();
                            if (fallback > 0) gpuDetails.put("temperature", fallback + " °C (CPU zone)");
                        }
                    } else {
                        gpuDetails.put("status", "Linux AMD needs rocm-smi");
                    }
                } catch (Exception e) {
                    gpuDetails.put("status", "AMD metrics error");
                }
            }
            else {
                gpuDetails.put("type", "integrated");
                double cpuTemp = sensors.getCpuTemperature();
                if (cpuTemp > 0) gpuDetails.put("temperature", cpuTemp + " °C");
            }
            mainMap.put("video-" + cardIndex++, gpuDetails);
        }
        return mainMap;
    }

    public static double getCurrentCpuFrequencyGhz(SystemInfo si) {
        String os = System.getProperty("os.name").toLowerCase();

        if (os.contains("win")) {
            try {
                String cmd = "powershell -Command \"(Get-Counter '\\Processor Information(_Total)\\Processor Frequency').CounterSamples.CookedValue\"";
                Process p = Runtime.getRuntime().exec(cmd);
                BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
                String line = r.readLine();

                if (line != null && !line.trim().isEmpty()) {
                    double freqMhz = Double.parseDouble(line.trim().replace(",", "."));

                    if (freqMhz > 0) {
                        return freqMhz / 1000.0;
                    }
                }
            } catch (Exception ignored) {}
        }

        try {
            long[] freqsHz = si.getHardware().getProcessor().getCurrentFreq();
            if (freqsHz != null && freqsHz.length > 0 && freqsHz[0] > 0) {
                long sum = 0;
                for (long freq : freqsHz) {
                    sum += freq;
                }
                return ((double) sum / freqsHz.length) / 1_000_000_000.0;
            }
        } catch (Exception ignored) {}

        return (double) si.getHardware().getProcessor().getProcessorIdentifier().getVendorFreq() / 1_000_000_000.0;
    }

    public static Map<String, Map<String, String>> getPhysicalDisksWithAllLetters(SystemInfo si) {
        Map<String, Map<String, String>> disksMap = new LinkedHashMap<>();
        List<HWDiskStore> diskStores = si.getHardware().getDiskStores();

        int diskIndex = 1;
        for (HWDiskStore disk : diskStores) {
            Map<String, String> details = new LinkedHashMap<>();
            List<String> letters = new ArrayList<>();

            long totalUsableSpaceBytes = 0;
            long totalFreeSpaceBytes = 0;

            for (HWPartition partition : disk.getPartitions()) {
                String mountPoint = partition.getMountPoint();

                if (mountPoint != null && !mountPoint.isEmpty()) {
                    String cleanLetter = mountPoint.replaceAll("[^a-zA-Z]", "");
                    if (!cleanLetter.isEmpty()) {
                        letters.add(cleanLetter);
                    }

                    try {
                        File file = new File(mountPoint);
                        if (file.exists()) {
                            totalUsableSpaceBytes += file.getTotalSpace();
                            totalFreeSpaceBytes += file.getFreeSpace();
                        }
                    } catch (Exception ignored) {

                    }
                }
            }

            String lettersString = letters.isEmpty() ? "None" : String.join(", ", letters);

            long totalGb = totalUsableSpaceBytes / (1024 * 1024 * 1024);
            long freeGb = totalFreeSpaceBytes / (1024 * 1024 * 1024);
            long usedGb = totalGb - freeGb;

            details.put("model", disk.getModel());
            details.put("letters", lettersString);

            details.put("hardware_size", (disk.getSize() / (1024 * 1024 * 1024)) + " GB");

            details.put("total_space", totalGb + " GB");
            details.put("free_space", freeGb + " GB");
            details.put("used_space", usedGb + " GB");
            details.put("serial", disk.getSerial().trim());

            disksMap.put("drive-" + diskIndex++, details);
        }
        return disksMap;
    }

    public static double getDiskTemperature(String driveId, SystemInfo si) {
        List<HWDiskStore> diskStores = si.getHardware().getDiskStores();
        int index = Integer.parseInt(driveId.replaceAll("\\D+", "")) - 1;
        if (index < 0 || index >= diskStores.size()) return 0.0;
        String os = System.getProperty("os.name").toLowerCase();

        if (os.contains("win")) {
            try {
                String cmd = "powershell -Command \"(Get-CimInstance -Namespace root\\wmi -ClassName MSStorageDriver_FailurePredictStatus).InstanceName\"";
                String tCmd = "powershell -Command \"(Get-StorageReliabilityCounter -PhysicalDisk (Get-PhysicalDisk)[" + index + "]).Temperature\"";

                Process p = Runtime.getRuntime().exec(tCmd);
                BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
                String line = r.readLine();

                if (line != null && !line.trim().isEmpty()) {
                    double temp = Double.parseDouble(line.trim().replace(",", "."));
                    if (temp > 0) return temp;
                }
            } catch (Exception ignored) {}
        }
        else if (os.contains("nix") || os.contains("nux")) {
            try {
                String lCmd = "cat /sys/class/hwmon/hwmon" + index + "/temp1_input";
                Process p = Runtime.getRuntime().exec(lCmd);
                BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
                String line = r.readLine();

                if (line != null && !line.trim().isEmpty()) {
                    return Double.parseDouble(line.trim()) / 1000.0;
                }
            } catch (Exception ignored) {}
        }

        return 0.0;
    }


    public static Map<String, String> getCpuCoresCurrentFrequencyMap(SystemInfo si) {
        Map<String, String> coreFreqs = new LinkedHashMap<>();
        String os = System.getProperty("os.name").toLowerCase();

        if (os.contains("win")) {
            try {
                String cmd = "powershell -Command \"(Get-Counter '\\Processor Information(*)\\Processor Frequency').CounterSamples | Where-Object {$_.InstanceName -ne '_Total'} | ForEach-Object { $_.InstanceName + ':' + $_.CookedValue }\"";

                Process p = Runtime.getRuntime().exec(cmd);
                BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
                String line;

                while ((line = r.readLine()) != null) {
                    if (line.contains(":")) {
                        String[] parts = line.split(":");
                        String coreName = parts[0].trim();

                        try {
                            double freqMhz = Double.parseDouble(parts[1].trim().replace(",", "."));
                            if (freqMhz > 0) {
                                coreFreqs.put("core-" + coreName, String.format("%.2f GHz", freqMhz / 1000.0));
                            }
                        } catch (Exception ignored) {}
                    }
                }
            } catch (Exception ignored) {}
        }

        if (coreFreqs.isEmpty()) {
            try {
                long[] freqsHz = si.getHardware().getProcessor().getCurrentFreq();
                for (int i = 0; i < freqsHz.length; i++) {
                    double ghz = freqsHz[i] / 1_000_000_000.0;
                    if (ghz <= 0) {
                        ghz = si.getHardware().getProcessor().getProcessorIdentifier().getVendorFreq() / 1_000_000_000.0;
                    }
                    coreFreqs.put("core-" + i, String.format("%.2f GHz", ghz));
                }
            } catch (Exception ignored) {}
        }

        return coreFreqs;
    }

    public static class NetworkSpeed {
        public final double downloadBytesPerSec;
        public final double uploadBytesPerSec;

        public NetworkSpeed(double downloadBytesPerSec, double uploadBytesPerSec) {
            this.downloadBytesPerSec = downloadBytesPerSec;
            this.uploadBytesPerSec = uploadBytesPerSec;
        }

        public String formatSpeed(double bytesPerSec) {
            if (bytesPerSec < 1024) {
                return String.format("%.0f Б/с", bytesPerSec);
            }
            double kb = bytesPerSec / 1024.0;
            if (kb < 1024) {
                return String.format("%.2f КБ/с", kb);
            }
            double mb = kb / 1024.0;
            if (mb < 1024) {
                return String.format("%.2f МБ/с", mb);
            }
            double gb = mb / 1024.0;
            return String.format("%.2f ГБ/с", gb);
        }

        public String getDownloadFormatted() {
            return formatSpeed(downloadBytesPerSec);
        }

        public String getUploadFormatted() {
            return formatSpeed(uploadBytesPerSec);
        }
    }

    public static NetworkSpeed measureCurrentSpeed(SystemInfo si) {
        HardwareAbstractionLayer hal = si.getHardware();
        List<NetworkIF> networkIFs = hal.getNetworkIFs();

        long startRecv = networkIFs.stream().mapToLong(NetworkIF::getBytesRecv).sum();
        long startSent = networkIFs.stream().mapToLong(NetworkIF::getBytesSent).sum();
        long startTime = System.currentTimeMillis();

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        for (NetworkIF net : networkIFs) {
            net.updateAttributes();
        }

        long endRecv = networkIFs.stream().mapToLong(NetworkIF::getBytesRecv).sum();
        long endSent = networkIFs.stream().mapToLong(NetworkIF::getBytesSent).sum();
        long endTime = System.currentTimeMillis();

        double timeDeltaSec = (endTime - startTime) / 1000.0;
        if (timeDeltaSec <= 0) timeDeltaSec = 1.0;
        double downloadBytesPerSec = (endRecv - startRecv) / timeDeltaSec;
        double uploadBytesPerSec = (endSent - startSent) / timeDeltaSec;

        if (downloadBytesPerSec < 0) downloadBytesPerSec = 0;
        if (uploadBytesPerSec < 0) uploadBytesPerSec = 0;

        return new NetworkSpeed(downloadBytesPerSec, uploadBytesPerSec);
    }

    public static class NetworkUtils {
        public static NetworkIF getActiveNetworkInterface(SystemInfo si) {
            String mainLocalIP = "";
            try (DatagramSocket socket = new DatagramSocket()) {
                socket.connect(InetAddress.getByName("8.8.8.8"), 10002);
                mainLocalIP = socket.getLocalAddress().getHostAddress();
            } catch (Exception e) {
                return null;
            }

            List<NetworkIF> networkIFs = si.getHardware().getNetworkIFs();

            for (NetworkIF net : networkIFs) {
                for (String ip : net.getIPv4addr()) {
                    if (ip.equals(mainLocalIP)) {
                        return net;
                    }
                }
            }
            return null;
        }


        public static String getAdapterName(NetworkIF net) {
            if (net == null) return "none";
            return net.getDisplayName();
        }

        public static String getIPv4(NetworkIF net) {
            if (net == null || net.getIPv4addr().length == 0) {
                return "not";
            }
            return net.getIPv4addr()[0];
        }

        public static String getIPv6(NetworkIF net) {
            if (net == null || net.getIPv6addr().length == 0) {
                return "not";
            }
            return net.getIPv6addr()[0];
        }
    }

    public record DataProcessorInfo(String name, int cores, int threads, int MaxFreqMHz) {}
    public record DataProcessorInfoCurrent(String name, int currentFreqMHz, int currentProcUser, int currentTemp) {}

    public static ConcurrentHashMap<String, DataProcessorInfo> getProcessorsMapNamed(SystemInfo si) {
        ConcurrentHashMap<String, DataProcessorInfo> result = new ConcurrentHashMap<>();
        CentralProcessor processor = si.getHardware().getProcessor();

        String cpuName = processor.getProcessorIdentifier().getName().trim();
        int nameCode = cpuName.hashCode();

        long vendorFreqHz = processor.getProcessorIdentifier().getVendorFreq();
        int maxFreqMHz = 0;

        if (vendorFreqHz > 0) {
            maxFreqMHz = (int) (vendorFreqHz / 1_000_000);
        } else {
            long maxFreqHz = processor.getMaxFreq();
            maxFreqMHz = maxFreqHz > 0 ? (int) (maxFreqHz / 1_000_000) : 0;
        }

        List<CentralProcessor.LogicalProcessor> allThreads = processor.getLogicalProcessors();
        Map<Integer, int[]> socketDataMap = new HashMap<>();
        Map<Integer, boolean[]> countedCoresPerSocket = new HashMap<>();

        for (CentralProcessor.LogicalProcessor thread : allThreads) {
            int rawSocketId = thread.getPhysicalPackageNumber();
            int socketId = rawSocketId < 0 ? 0 : rawSocketId;

            socketDataMap.putIfAbsent(socketId, new int[2]);
            countedCoresPerSocket.putIfAbsent(socketId, new boolean[512]);

            int[] stats = socketDataMap.get(socketId);
            boolean[] countedCores = countedCoresPerSocket.get(socketId);

            stats[1]++;

            int coreId = thread.getPhysicalProcessorNumber();
            int safeCoreId = coreId < 0 ? 0 : coreId;

            if (safeCoreId < countedCores.length && !countedCores[safeCoreId]) {
                countedCores[safeCoreId] = true;
                stats[0]++;
            }
        }

        for (Map.Entry<Integer, int[]> entry : socketDataMap.entrySet()) {
            int socketId = entry.getKey();
            int[] stats = entry.getValue();

            DataProcessorInfo cpuData = new DataProcessorInfo(cpuName, stats[0], stats[1], maxFreqMHz);
            result.put("cpu-" + socketId, cpuData);
        }

        if (result.isEmpty()) {
            DataProcessorInfo cpuData = new DataProcessorInfo(cpuName, Math.max(1, processor.getPhysicalProcessorCount()), Math.max(1, processor.getLogicalProcessorCount()), maxFreqMHz);
            result.put("cpu-0", cpuData);
        }

        return result;
    }

    public static Map<String, DataProcessorInfoCurrent> getProcessorCPuCurrentInfo(SystemInfo si) {
        Map<String, DataProcessorInfoCurrent> result = new ConcurrentHashMap<>();
        CentralProcessor processor = si.getHardware().getProcessor();

        String cpuName = processor.getProcessorIdentifier().getName().trim();
        List<CentralProcessor.LogicalProcessor> allThreads = processor.getLogicalProcessors();

        double rawTemp = si.getHardware().getSensors().getCpuTemperature();
        int currentTemp = rawTemp > 0 ? (int) Math.round(rawTemp) : 0;
        int systemLoadPercentage = (int) Math.round(processor.getSystemCpuLoad(300) * 100.0);
        systemLoadPercentage = Math.max(0, Math.min(100, systemLoadPercentage));

        long[] currentFreqsHz = processor.getCurrentFreq();

        long vendorFreqHz = processor.getProcessorIdentifier().getVendorFreq();
        if (vendorFreqHz <= 0) {
            vendorFreqHz = processor.getMaxFreq();
        }

        Map<Integer, Long> socketFreqSumMap = new HashMap<>();
        Map<Integer, Integer> socketThreadCountMap = new HashMap<>();

        for (CentralProcessor.LogicalProcessor thread : allThreads) {
            int rawSocketId = thread.getPhysicalPackageNumber();
            int socketId = rawSocketId < 0 ? 0 : rawSocketId;
            int globalIndex = thread.getProcessorNumber();

            if (currentFreqsHz != null && globalIndex >= 0 && globalIndex < currentFreqsHz.length && currentFreqsHz[globalIndex] > 0) {
                socketFreqSumMap.put(socketId, socketFreqSumMap.getOrDefault(socketId, 0L) + currentFreqsHz[globalIndex]);
            } else {
                socketFreqSumMap.put(socketId, socketFreqSumMap.getOrDefault(socketId, 0L) + vendorFreqHz);
            }
            socketThreadCountMap.put(socketId, socketThreadCountMap.getOrDefault(socketId, 0) + 1);
        }

        for (int socketId : socketThreadCountMap.keySet()) {
            int threadsCount = socketThreadCountMap.get(socketId);
            int avgFreqMHz = threadsCount > 0 ? (int) ((socketFreqSumMap.get(socketId) / threadsCount) / 1_000_000) : 0;

            DataProcessorInfoCurrent outData = new DataProcessorInfoCurrent(
                    cpuName,
                    avgFreqMHz,
                    systemLoadPercentage,
                    currentTemp
            );
            result.put("cpu-" + socketId, outData);
        }

        if (result.isEmpty()) {
            int fallbackFreqMHz = (int) (vendorFreqHz / 1_000_000);
            result.put("cpu-0", new DataProcessorInfoCurrent(cpuName, fallbackFreqMHz, systemLoadPercentage, currentTemp));
        }

        return result;
    }

    public static Map<String, Map<String, Object>> getAllMonitorsInfoMap(SystemInfo si) {
        Map<String, Map<String, Object>> allMonitorsMap = new LinkedHashMap<>();
        List<Display> displays = si.getHardware().getDisplays();

        int index = 1;
        for (Display display : displays) {
            byte[] edid = display.getEdid();
            Map<String, Object> monitorDetails = new LinkedHashMap<>();

            String fullDump = display.toString();

            if (edid == null || edid.length < 128) {
                monitorDetails.put("status", "unknown / no EDID data");
                allMonitorsMap.put(String.valueOf(index++), monitorDetails);
                continue;
            }

            try {
                monitorDetails.put("vendor_id", EdidUtil.getManufacturerID(edid));

                String serialNum = EdidUtil.getSerialNo(edid).trim();

                monitorDetails.put("manufacture_year", EdidUtil.getYear(edid));
                monitorDetails.put("manufacture_week", EdidUtil.getWeek(edid));
                monitorDetails.put("edid_version", EdidUtil.getVersion(edid));

                String modelName = "Generic Monitor";
                for (String line : fullDump.split("\n")) {
                    if (line.toLowerCase().contains("name:")) {
                        modelName = line.substring(line.indexOf(":") + 1).trim();
                        break;
                    }
                }
                monitorDetails.put("model", modelName);

                int hSizeCm = EdidUtil.getHcm(edid);
                int vSizeCm = EdidUtil.getVcm(edid);
                monitorDetails.put("width_cm", hSizeCm);
                monitorDetails.put("height_cm", vSizeCm);

                double diagonalInches = 0.0;
                if (hSizeCm > 0 && vSizeCm > 0) {
                    diagonalInches = Math.sqrt((hSizeCm * hSizeCm) + (vSizeCm * vSizeCm)) / 2.54;
                }
                monitorDetails.put("diagonal_inches", Math.round(diagonalInches * 10.0) / 10.0);

                monitorDetails.put("is_digital_signal", EdidUtil.isDigital(edid));

                int nativeWidth = ((edid[56] & 0xF0) << 4) | (edid[54] & 0xFF);
                int nativeHeight = ((edid[59] & 0xF0) << 4) | (edid[57] & 0xFF);

                monitorDetails.put("native_width", nativeWidth);
                monitorDetails.put("native_height", nativeHeight);
                monitorDetails.put("native_resolution", (nativeWidth > 0 && nativeHeight > 0) ? nativeWidth + "x" + nativeHeight : "unknown");

                monitorDetails.put("status", "ok");
            } catch (Exception e) {
                monitorDetails.put("status", "error during parsing: " + e.getMessage());
            }

            allMonitorsMap.put("monitor-" + String.valueOf(index), monitorDetails);
            index++;
        }

        if (allMonitorsMap.isEmpty()) {
            Map<String, Object> fallback = new LinkedHashMap<>();
            fallback.put("status", "no_displays_found");
            fallback.put("model", "None / Headless OS");
            allMonitorsMap.put("monitor-1", fallback);
        }

        return allMonitorsMap;
    }
}
