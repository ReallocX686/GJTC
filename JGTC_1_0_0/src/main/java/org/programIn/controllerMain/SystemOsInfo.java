package org.programIn.controllerMain;

import org.example.Main;

import jlti.view.TCanvas;
import jlti.util.Color.colorANSI;

import org.programIn.controllerMain.logo_os_3232.notos_logo_3232;
import org.programIn.controllerMain.logo_os_3232.android_logo_3232;
import org.programIn.controllerMain.logo_os_3232.linux_logo_3232;
import org.programIn.controllerMain.logo_os_3232.windows_logo_3232;

import java.io.Console;
import java.nio.charset.Charset;

public class SystemOsInfo {
    private final String os = System.getProperty("os.name").toLowerCase();
    private final String vm = System.getProperty("java.vm.name", "").toLowerCase();
    private final String osName = System.getProperty("os.name");
    private final String osVersion = System.getProperty("os.version");
    private final String osArch = System.getProperty("os.arch");
    private final String javaVersion = System.getProperty("java.version");
    private final String javaVmName = System.getProperty("java.vm.name");
    private final String versionJGTC;

    public SystemOsInfo() {
        this.versionJGTC = Main.versionProgram;
    }

    public static enum enumOs {
        OS_WINDOWS,
        OS_LINUX,
        OS_ANDROID,
        OS_NULL
    }

    public String getVersionJgtc() {
        return versionJGTC;
    }

    public String getOsName() {
        return osName;
    }

    public String getOsVersion() {
        return osVersion;
    }

    public String getOsArch() {
        return osArch;
    }

    public String getJavaVersion() {
        return javaVersion;
    }

    public String getJavaVmName() {
        return javaVmName;
    }

    public String getEncoding() {
        Console cs = System.console();
        if (cs != null) {
            Charset c = cs.charset();
            return c.name();
        } else {
            String c = System.getProperty("stdout.encoding", Charset.defaultCharset().name());
            return c;
        }
    }

    public String getAnsiBus() {
        if (System.getenv("NO_COLOR") != null) {
            return "error bus";
        }

        String colorTerm = System.getenv("COLORTERM");
        String term = System.getenv("TERM");
        String wtSession = System.getenv("WT_SESSION");
        String os = System.getProperty("os.name").toLowerCase();

        if ("truecolor".equalsIgnoreCase(colorTerm)
                || "24bit".equalsIgnoreCase(colorTerm)
                || wtSession != null) {
            return "24 bit";
        }
        else if (term != null && term.contains("256color")) {
            return "8 bit";
        }
        else if (term != null && (term.contains("color") || term.contains("xterm") || term.contains("ansi"))) {
            return "4 bit";
        }
        else if (os.contains("win") && System.console() != null) {
            return "win 16 bit";
        }
        else {
            return "1 bit";
        }
    }

    public enumOs getCurrentOs() {
        if (System.getenv("TERMUX_VERSION") != null || vm.contains("dalvik") || os.contains("android")) {
            return enumOs.OS_ANDROID;
        } else if (os.contains("win")) {
            return enumOs.OS_WINDOWS;
        } else if (os.contains("nux")) {
            return enumOs.OS_LINUX;
        } else {
            return enumOs.OS_NULL;
        }
    }

    public void setImageInTCnavas(TCanvas canvas, enumOs os) {
        final int[] pixels = switch (os) {
            case enumOs.OS_WINDOWS -> windows_logo_3232.ReadImage_windows_logo_3232();
            case enumOs.OS_ANDROID -> android_logo_3232.ReadImage_android_logo_3232();
            case enumOs.OS_LINUX -> linux_logo_3232.ReadImage_linux_logo_3232();
            case enumOs.OS_NULL -> notos_logo_3232.ReadImage_notos_logo_3232();
        };

        for (int i = 0; i < pixels.length; i += 5) {
            final int colorPixel = rgbToAnsi256(pixels[i + 2], pixels[i + 3], pixels[i + 4]);
            canvas.createPixel(pixels[i], pixels[i + 1], colorANSI.customColor.set(colorPixel));
        }
    }

    public static int rgbToAnsi256(int r, int g, int b) {
        if (r == g && g == b) {
            if (r < 8) {
                return 16;
            }
            if (r > 248) {
                return 231;
            }
            return Math.round(((r - 8) / 247.0f) * 24) + 232;
        }

        int rIndex = Math.round((r / 255.0f) * 5);
        int gIndex = Math.round((g / 255.0f) * 5);
        int bIndex = Math.round((b / 255.0f) * 5);

        return 16 + (36 * rIndex) + (6 * gIndex) + bIndex;
    }
}
