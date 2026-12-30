package jtc.writer;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

import jtc.writer.instructions.saveInFile;

public class newFile {
    public newFile(String nameFile, saveInFile ins) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(nameFile))) {
            for (String i : ins.readInstruction()) {
                writer.write(i);
            }
        } catch (IOException e) {
            System.err.println(e);
        }
    }
}
