package cpwm;

import java.io.RandomAccessFile;
import java.io.IOException;

public final class ControllerClassPower {
    private final String path;

    public final static byte C_OFF         = 0x01;
    public final static byte C_REBOOT      = 0x02;
    public final static byte C_ON          = 0x04;
    public final static byte C_SHUTDOWN_OS = 0x08;
    public final static byte C_REBOOT_OS   = 0x10;

    public ControllerClassPower(String path) {
        this.path = path;
    }

    public synchronized void writeConfigPower(final byte code) {
        if (code == C_OFF || code == C_REBOOT || code == C_ON || code == C_SHUTDOWN_OS || code == C_REBOOT_OS) {
            try (RandomAccessFile file = new RandomAccessFile(this.path, "rw")) {
                file.seek(0x00);
                file.write(code);
            } catch (IOException e) {
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            throw new RuntimeException("Error ControllerClassPower::writeConfigPower, bute != standart controll");
        }
    }
}