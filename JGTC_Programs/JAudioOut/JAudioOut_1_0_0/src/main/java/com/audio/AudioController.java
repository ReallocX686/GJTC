package com.audio;

import com.example.plugin;

import java.io.*;
import javax.sound.sampled.*;
import java.util.function.Consumer;

import api.com.ConsoleApiInterface;
import ws.schild.jave.MultimediaObject;
import ws.schild.jave.info.AudioInfo;
import ws.schild.jave.info.MultimediaInfo;

public class AudioController {
    public final static String[] listFormatAudio = {
            "aac", "m4a", "opus", "mp3", "ogg", "flac",
            "alac", "dsf", "dff", "wav", "aiff", "bwf",
            "ec3", "thd", "mlp", "dts", "awb", "arm"
    };

    private SourceDataLine soundLine;
    private Process ffmpegProcess;
    private volatile double volume = 0.5;
    private volatile boolean onfWhile = true;
    private volatile boolean onfAudio = false;
    private Consumer<Double> lambda;
    private Runnable lambdaEnd;
    private Thread threadWhile;

    private long infoFileSize = 0L;
    private int infoBit = 0;
    private int infoOutAudio = 0;
    private float infoKHz = 0;

    private volatile String totalTime = "00:00";
    private volatile String currentTime = "00:00";
    private volatile long totalDurationMicros = 0L;

    private ConsoleApiInterface api;
    private plugin pl;

    private String getFFmpegPath() {
        String os = System.getProperty("os.name").toLowerCase();
        File binFile = os.contains("win")
                ? new File("lib_ffmpeg/windows_ffmpeg/bin/ffmpeg.exe")
                : new File("lib_ffmpeg/linux_ffmpeg/bin/ffmpeg");

        if (!os.contains("win") && binFile.exists() && !binFile.canExecute()) {
            binFile.setExecutable(true);
        }
        return binFile.getAbsolutePath();
    }

    public AudioController(plugin pl, ConsoleApiInterface api, Consumer<Double> lambda) {
        this.lambda = lambda;
        this.api = api;
        this.pl = pl;
    }

    public void setLambda(Consumer<Double> lambda) {
        this.lambda = lambda;
    }

    public void setLambdaEnd(Runnable lambdaEnd) {
        this.lambdaEnd = lambdaEnd;
    }

    public int start(String path) {
        if (onfAudio) {
            return -1;
        }
        onfWhile = true;
        onfAudio = true;
        totalTime = "00:00";
        currentTime = "00:00";

        try {
            File file = new File(path);
            String ffmpegPath = getFFmpegPath();
            MultimediaObject obj = new MultimediaObject(file, () -> ffmpegPath);
            MultimediaInfo info = obj.getInfo();
            AudioInfo audio = info.getAudio();

            infoFileSize = file.length();
            infoKHz = audio.getSamplingRate() / 1000f;
            infoOutAudio = audio.getChannels();
            infoBit = audio.getBitRate() / 1000;

            if (info.getDuration() > 0) {
                totalDurationMicros = info.getDuration() * 1000L;
                totalTime = formatTime(info.getDuration() / 1000L);
            } else {
                totalDurationMicros = 0L;
            }

        } catch (Exception e) {
            onfAudio = false;
            api.ConsolePrintErr("Error AudioOut", "process -> " + pl.getNameCurrentProcess(), "error in readListFiles in AudioController class", "<Exception>", "e -> " + e.getMessage());
            return - 2;
        }

        threadWhile = new Thread(() -> {
            try {
                String ffmpegPath = getFFmpegPath();
                ProcessBuilder pb = new ProcessBuilder(
                        ffmpegPath, "-loglevel", "quiet",
                        "-i", path,
                        "-f", "s16le", "-acodec", "pcm_s16le",
                        "-ar", "44100", "-ac", "2", "-"
                );
                pb.redirectError(ProcessBuilder.Redirect.DISCARD);
                ffmpegProcess = pb.start();

                AudioFormat format = new AudioFormat(44100, 16, 2, true, false);
                soundLine = AudioSystem.getSourceDataLine(format);
                soundLine.open(format);
                soundLine.start();

                InputStream audioStream = ffmpegProcess.getInputStream();
                byte[] buffer = new byte[4096];
                int bytesRead;

                while ((bytesRead = audioStream.read(buffer)) != -1) {
                    while (!onfWhile) {
                        if (!onfAudio) {
                            break;
                        }
                        try {
                            Thread.sleep(10);
                        } catch (InterruptedException e) {
                            //e.printStackTrace();
                        }
                    }

                    double sumSquares = 0;
                    int samples = bytesRead / 2;
                    double gain = volume * volume;

                    for (int i = 0; i < bytesRead - 1; i += 2) {
                        short sample = (short) ((buffer[i + 1] << 8) | (buffer[i] & 0xFF));
                        short scaledSample = (short) (sample * gain);

                        double norm = scaledSample / 32768.0;
                        sumSquares += norm * norm;

                        buffer[i] = (byte) (scaledSample & 0xFF);
                        buffer[i + 1] = (byte) ((scaledSample >> 8) & 0xFF);
                    }

                    soundLine.write(buffer, 0, bytesRead);

                    currentTime = formatTime(soundLine.getMicrosecondPosition() / 1_000_000L);

                    double rms = Math.sqrt(sumSquares / samples);
                    double db = (rms > 0) ? Math.max(0.0, 20 * Math.log10(rms) + 100.0) : 0.0;
                    if (lambda != null) {
                        lambda.accept(db);
                    }
                }
                soundLine.drain();
                soundLine.close();

                if (onfAudio && lambdaEnd != null) {
                    onfAudio = false;
                    lambdaEnd.run();
                }
            } catch (Exception e) {
                if (onfAudio) {
                    api.ConsolePrintErr("Error AudioOut", "process -> " + pl.getNameCurrentProcess(), "error in Thread", "e -> " + e.getMessage());
                    pl.outTextToast(" AudioOut driver, error in thread, ERROR : not audio system AUX", plugin.ToastStatusOut.ERROR);
                    pl.callIfAUXNull();
                }
            } finally {
                if (Thread.currentThread() == threadWhile) {
                    onfAudio = false;
                }
            }
        });
        threadWhile.start();
        return 0;
    }

    private String formatTime(long totalSeconds) {
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        if (hours > 0) {
            return String.format("%02d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%02d:%02d", minutes, seconds);
    }

    public String getTotalTime() {
        return totalTime;
    }

    public String getCurrentTime() {
        return currentTime;
    }

    public void stop() {
        totalDurationMicros = 0L;
        onfAudio = false;
        if (ffmpegProcess != null) {
            ffmpegProcess.destroy();
        }
        if (soundLine != null) {
            soundLine.close();
        }
    }

    public void pause() {
        onfWhile = false;
        if (soundLine != null && soundLine.isRunning()) {
            soundLine.stop();
        }
    }

    public void unpause() {
        onfWhile = true;
        if (soundLine != null && !soundLine.isRunning()) {
            soundLine.start();
        }
    }

    public void setVolume(double i) {
        volume = Math.max(0.0, Math.min(1.0, i));
    }

    public float getCurrentKHz() {
        return infoKHz;
    }

    public long getCurrentFileSizeKb() {
        return infoFileSize / 1024;
    }

    public long getCurrentFileSizeMb() {
        return infoFileSize / 1024 / 1024;
    }

    public enum OutputAudioCn {
        None(0),
        mono(1),
        stereo(2);

        private final int out;
        OutputAudioCn(int i) {
            out = i;
        }

        public int readInt() {
            return out;
        }
    }

    public OutputAudioCn getCurrentOutputAudio() {
        return switch (infoOutAudio) {
            case 1 -> OutputAudioCn.mono;
            case 2 -> OutputAudioCn.stereo;
            default -> OutputAudioCn.None;
        };
    }

    public int getCurrentBit() {
        return infoBit;
    }

    public double getPlaybackProgress() {
        if (!onfAudio || soundLine == null || totalDurationMicros <= 0) {
            return 0.0;
        }
        long currentMicros = soundLine.getMicrosecondPosition();
        double percent = (currentMicros * 100.0) / totalDurationMicros;
        return Math.max(0.0, Math.min(100.0, percent));
    }
}
