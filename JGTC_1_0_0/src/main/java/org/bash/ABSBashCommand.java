package org.bash;

public abstract class ABSBashCommand {
    public static int getOtKeyBoard(final String[] in, final String key) {
        if (key == null) {
            throw new RuntimeException("error <bashCommand> <getOtKeyBoard> method");
        }
        for (int i = 0; i < in.length; i++) {
            if (key.equals(in[i])) {
                return i;
            }
        }
        return -1;
    }

    public abstract void commandListReader(String[] list);
    public abstract void commandReader(String command);
    public abstract void readFileBash(String path);
}
