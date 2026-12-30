package jtc.reader;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.LinkedHashMap;

public class readFile {
    private String nameFile;
    private Map<String, Map<String, Object>> main_map = new LinkedHashMap<>();
    private Map<String, String> main_meta_configuration = new HashMap<>();
    private Map<String, String> main_meta_const_data = new HashMap<>();
    private Map<String, String[]> main_function_data = new HashMap<>();

    public readFile(String nameFile) {
        this.nameFile = nameFile;
        this.readln1();
    }

    private void readln1() {
        try (BufferedReader read = new BufferedReader(new FileReader(nameFile))) {
            String text;
            int tp1 = 0;
            String nameMeta = "";
            while ((text = read.readLine()) != null) {
                final char[] text2 = text.toCharArray();
                final int lenText = text.length();
                if (tp1 == 0) {
                    for (int i = 0; i < lenText; i++) {
                        if (text2[i] == '@') {
                            if (text2[i + 1] == 'm' && text2[i + 2] == 'e' && text2[i + 3] == 't' && text2[i + 4] == 'a') {
                                StringBuilder text3 = new StringBuilder();
                                boolean flg1 = false;
                                for (int ii = 0; ii < lenText; ii++) {
                                    if (text2[ii] == '@') {
                                        flg1 = true;
                                    }
                                    if (flg1) {
                                        text3.append(text2[ii]);
                                    }
                                }
                                final String[] text4 = text3.toString().split(" ");
                                main_meta_configuration.put(text4[1], "@meta");

                                nameMeta = text4[1];
                                if (text4[1].equals("DataConst")) {
                                    tp1 = 1;
                                }
                                break;
                            }
                        }
                    }
                } else if (tp1 == 1) {
                    for (int i = 0; i < lenText; i++) {
                        if (text2[i] == '@') {
                            if (text2[i + 1] == 'c' && text2[i + 2] == 'o' && text2[i + 3] == 'n' && text2[i + 4] == 's' && text2[i + 5] == 't') {
                                StringBuilder text3 = new StringBuilder();
                                boolean flg1 = false;
                                for (int ii = 0; ii < lenText; ii++) {
                                    if (text2[ii] == '@') {
                                        flg1 = true;
                                    }
                                    if (flg1) {
                                        text3.append(text2[ii]);
                                    }
                                }
                                final String[] text4 = text3.toString().split(" ");
                                switch (text4[1]) {
                                    case "<var>":
                                        main_meta_const_data.put(String.format("%s-%s", text4[2], text4[3]), "@var");
                                        main_meta_configuration.put(String.format("@meta-%s-%s", text4[2], text4[3]), String.format("@meta0x00-<%s>-const-var", nameMeta));
                                        break;
                                    case "<class>":
                                        main_meta_const_data.put(String.format("%s", text4[2]), "@class");
                                        main_meta_configuration.put(String.format("@meta-%s", text4[2]), String.format("@meta0x00-<%s>-const-class", nameMeta));
                                        break;
                                    case "<*var>":
                                        main_meta_const_data.put(String.format("%s-%s", text4[2], text4[3]), "@*var");
                                        main_meta_configuration.put(String.format("@meta-%s-%s", text4[2], text4[3]), String.format("@meta0x00-<%s>-const-*var", nameMeta));
                                        break;
                                    case "<*class>":
                                        main_meta_const_data.put(String.format("%s", text4[2]), "@*class");
                                        main_meta_configuration.put(String.format("@meta-%s", text4[2]), String.format("@meta0x00-<%s>-const-*class", nameMeta));
                                        break;
                                }
                            }
                        }
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error <READFILE JTC> \n" + e);
        }

        try (BufferedReader read = new BufferedReader(new FileReader(nameFile))) {
            int classGetOn = 0;
            String nameClass = "";
            Map<String, Object> listM = null;

            String text;
            while ((text = read.readLine()) != null) {
                if (classGetOn == 1) {
                    final char[] text2 = text.toCharArray();
                    final int lenText = text.length();
                    for (int i = 0; i < lenText; i++) {
                        if (text2[i] == '@') {
                            if (text2[i + 1] == 's' && text2[i + 2] == 't' && text2[i + 3] == 'r' && text2[i + 4] == 'i' && text2[i + 5] == 'n' && text2[i + 6] == 'g') {
                                StringBuilder text3 = new StringBuilder();
                                boolean flg1 = false;
                                for (int ii = 0; ii < lenText; ii++) {
                                    if (text2[ii] == '@') {
                                        flg1 = true;
                                    }
                                    if (flg1) {
                                        text3.append(text2[ii]);
                                    }
                                }
                                flg1 = false;
                                StringBuilder text5 = new StringBuilder();
                                for (int ii = 0; ii < lenText; ii++) {
                                    if (text2[ii] == '"' && flg1 == true) {
                                        break;
                                    }
                                    if (flg1) {
                                        text5.append(text2[ii]);
                                    }
                                    if (text2[ii] == '"' && flg1 == false) {
                                        flg1 = true;
                                    }
                                }
                                final String[] text4 = text3.toString().split(" ");
                                listM.put(text4[1], text5.toString());
                            } else if (text2[i + 1] == 'b' && text2[i + 2] == 'y' && text2[i + 3] == 't' && text2[i + 4] == 'e' && text2[i + 5] == '6' && text2[i + 6] == '4') {
                                StringBuilder text3 = new StringBuilder();
                                boolean flg1 = false;
                                for (int ii = 0; ii < lenText; ii++) {
                                    if (text2[ii] == '@') {
                                        flg1 = true;
                                    }
                                    if (flg1) {
                                        text3.append(text2[ii]);
                                    }
                                }
                                final String[] text4 = text3.toString().split(" ");
                                listM.put(text4[1], Integer.decode(text4[2]));
                            } else if (text2[i + 1] == 'i' && text2[i + 2] == 'n' && text2[i + 3] == 't') {
                                StringBuilder text3 = new StringBuilder();
                                boolean flg1 = false;
                                for (int ii = 0; ii < lenText; ii++) {
                                    if (text2[ii] == '@') {
                                        flg1 = true;
                                    }
                                    if (flg1) {
                                        text3.append(text2[ii]);
                                    }
                                }
                                final String[] text4 = text3.toString().split(" ");
                                listM.put(text4[1], Integer.valueOf(text4[2]));
                            } else if (text2[i + 1] == 'b' && text2[i + 2] == 'o' && text2[i + 3] == 'o' && text2[i + 4] == 'l') {
                                StringBuilder text3 = new StringBuilder();
                                boolean flg1 = false;
                                for (int ii = 0; ii < lenText; ii++) {
                                    if (text2[ii] == '@') {
                                        flg1 = true;
                                    }
                                    if (flg1) {
                                        text3.append(text2[ii]);
                                    }
                                }
                                final String[] text4 = text3.toString().split(" ");
                                listM.put(text4[1], Boolean.valueOf(text4[2]));
                            } else if (text2[i + 1] == 'f' && text2[i + 2] == 'l' && text2[i + 3] == 'o' && text2[i + 4] == 'a' && text2[i + 5] == 't') {
                                StringBuilder text3 = new StringBuilder();
                                boolean flg1 = false;
                                for (int ii = 0; ii < lenText; ii++) {
                                    if (text2[ii] == '@') {
                                        flg1 = true;
                                    }
                                    if (flg1) {
                                        text3.append(text2[ii]);
                                    }
                                }
                                final String[] text4 = text3.toString().split(" ");
                                listM.put(text4[1], Float.valueOf(text4[2]));
                            } else if (text2[i + 1] == 'e' && text2[i + 2] == 'n' && text2[i + 3] == 'd' && text2[i + 4] == 'l') {
                                main_meta_configuration.put("@endl", "@endl");
                                classGetOn = 0;
                            }
                        }
                    }
                } else if (classGetOn == 0) {
                    final char[] text2 = text.toCharArray();
                    final int lenText = text.length();
                    for (int i = 0; i < lenText; i++) {
                        if (text2[i] == '@') {
                            if (text2[i + 1] == 'c' && text2[i + 2] == 'l' && text2[i + 3] == 'a' && text2[i + 4] == 's' && text2[i + 5] == 's') {
                                StringBuilder text3 = new StringBuilder();
                                boolean flg1 = false;
                                for (int ii = 0; ii < lenText; ii++) {
                                    if (text2[ii] == '@') {
                                        flg1 = true;
                                    }
                                    if (flg1) {
                                        text3.append(text2[ii]);
                                    }
                                }
                                final String[] text4 = text3.toString().split(" ");
                                nameClass = text4[1];
                                listM = new HashMap<>();
                                main_map.put(nameClass, listM);
                                main_meta_configuration.put(nameClass, "@class");
                                classGetOn = 1;
                            }
                        }
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error <READFILE JTC> \n" + e);
        }
    }

    public Map<String, Map<String, Object>> returnln1() {
        return main_map;
    }

    public Map<String, String> returnln2() {
        return main_meta_configuration;
    }

    public Map<String, String> returnln3() {
        return main_meta_const_data;
    }
}