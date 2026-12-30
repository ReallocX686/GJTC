package jtc.writer;

import jtc.reader.readFile;

import java.util.Map;
import java.util.HashMap;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.LinkedHashMap;

public class saveFile {
    public saveFile(String nameFile, readFile list_) {
        Map<String, Map<String, Object>> list = list_.returnln1();
        Map<String, String> list_meta_conf = list_.returnln2();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(nameFile))) {
            String types = "null";

            //@meta
            for (Map.Entry<String, String> i : list_meta_conf.entrySet()) {
                if (i.getValue().equals("@meta")) {
                    writer.write(String.format("@meta %s\n", i.getKey()));
                    for (Map.Entry<String, String> ii : list_meta_conf.entrySet()) {
                        final String value = ii.getValue();
                        final String name = ii.getKey();
                        final String[] text = value.split("-");
                        if (text[0].equals("@meta0x00")) {
                            if (text[1].equals("<DataConst>")) {
                                if (text[2].equals("const")) {
                                    if (text[3].equals("var")) {
                                        final String[] text2 = name.split("-");
                                        writer.write(String.format("    @const <var> %s %s\n", text2[1], text2[2]));
                                    } else if (text[3].equals("class")) {
                                        final String[] text2 = name.split("-");
                                        writer.write(String.format("    @const <class> %s\n", text2[1]));
                                    } else if (text[3].equals("*var")) {
                                        final String[] text2 = name.split("-");
                                        writer.write(String.format("    @const <*var> %s %s\n", text2[1], text2[2]));
                                    } else if (text[3].equals("*class")) {
                                        final String[] text2 = name.split("-");
                                        writer.write(String.format("    @const <*class> %s\n", text2[1]));
                                    }
                                }
                            }
                        }
                    }
                    writer.write("@endl\n");
                }
            }

            //@class
            types = "null";
            for (Map.Entry<String, Map<String, Object>> i : list.entrySet()) {
                for (Map.Entry<String, String> ii : list_meta_conf.entrySet()) {
                    if (ii.getValue().equals("@class")) {
                        if (i.getKey().equals(ii.getKey())) {
                            types = ii.getValue();
                            break;
                        }
                    }
                }

                if (types.equals("@class")) {
                    writer.write(String.format("@class %s\n", i.getKey()));
                    for (Map.Entry<String, Object> ii : i.getValue().entrySet()) {
                        final Object value = ii.getValue();
                        final String name = ii.getKey();
                        if (value instanceof Integer) {
                            writer.write(String.format("    @int %s %s\n", name, value));
                        } else if (value instanceof Float) {
                            writer.write(String.format("    @float %s %s\n", name, value));
                        } else if (value instanceof Boolean) {
                            writer.write(String.format("    @boolean %s %s\n", name, value));
                        } else if (value instanceof String) {
                            writer.write(String.format("    @string %s \"%s\"\n", name, value));
                        }
                    }
                    writer.write("@endl\n");
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error <SAVEFILE JTC> \n" + e);
        }
    }
}