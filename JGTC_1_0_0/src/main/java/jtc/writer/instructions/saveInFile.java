package jtc.writer.instructions;

public enum saveInFile {
    STANDART(new String[] {
            "@meta DataConst\n",
            "@endl\n\n",
            "@class Main\n",
            "@endl\n"
    });

    private final String[] out;
    saveInFile(String[] i) {
        this.out = i;
    }

    public String[] readInstruction() {
        return out;
    }
}