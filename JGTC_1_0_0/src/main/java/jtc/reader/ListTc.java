package jtc.reader;

import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;

import jtc.exception.ErrorConst;
import jtc.exception.ErrorCreateClass;
import jtc.exception.ErrorConstSystem;
import jtc.annotation.Overload;

public class ListTc {
    private Map<String, Map<String, Object>> main_map;
    private Map<String, String> main_meta_configuration;
    private Map<String, String> main_meta_const_data;

    public ListTc(readFile clazz) {
        main_map = clazz.returnln1();
        main_meta_configuration = clazz.returnln2();
        main_meta_const_data = clazz.returnln3();
    }

    public String[] listClass() {
        String[] out = new String[main_map.size()];
        int ii = 0;
        for (Map.Entry<String, Map<String, Object>> i : main_map.entrySet()) {
            out[ii] = i.getKey();
            ii++;
        }
        return out;
    }

    public String[] listVar(String nameClass) {
        String[] out = new String[main_map.get(nameClass).size()];
        int ii = 0;
        for (Map.Entry<String, Object> i : main_map.get(nameClass).entrySet()) {
            out[ii] = i.getKey();
            ii++;
        }
        return out;
    }

    @Overload
    public void delConst(String nameClass) {
        if (getVarConstSystem(nameClass)) {
            main_meta_const_data.remove(nameClass);
            main_meta_configuration.remove(String.format("@meta-%s", nameClass));
        } else {
            throw new ErrorConstSystem("error del const => class system");
        }
    }

    @Overload
    public void delConst(String nameClass, String nameVar) {
        if (getVarConstSystem(nameClass, nameVar)) {
            main_meta_const_data.remove(nameVar);
            main_meta_configuration.remove(String.format("@meta-%s-%s", nameClass, nameVar));
        } else {
            throw new ErrorConstSystem("error del const => var system");
        }
    }

    @Overload
    public void newConst(String nameClass) {
        if (getClassName(nameClass) && getVarConstSystem(nameClass)) {
            main_meta_configuration.put(String.format("@meta-%s", nameClass), String.format("@meta0x00-<%s>-const-class", "DataConst"));
            main_meta_const_data.put(String.format("%s", nameClass), "@class");
        } else {
            throw new ErrorConstSystem("error del const => class system or var in base");
        }
    }

    @Overload
    public void newConst(String nameClass, String nameVar) {
        if (getClassName(nameClass) && getVarConstSystem(nameClass, nameVar)) {
            main_meta_configuration.put(String.format("@meta-%s-%s", nameClass, nameVar), String.format("@meta0x00-<%s>-const-var", "DataConst"));
            main_meta_const_data.put(String.format("%s-%s", nameClass, nameVar), "@var");
        } else {
            throw new ErrorConstSystem("error del const => var system or var in base");
        }
    }

    public void delClass(String nameClass) {
        if (getVarConstSystem(nameClass)) {
            main_map.remove(nameClass);
        } else {
            throw new ErrorConst("error save or set variable SYSTEM <var const or class const>");
        }
    }

    public void delVar(String nameClass, String nameVar) {
        if (getVarConstSystem(nameClass, nameVar)) {
            main_map.get(nameClass).remove(nameVar);
        } else {
            throw new ErrorConst("error save or set variable SYSTEM <var const or class const>");
        }
    }

    public void newClass(String nameClass) {
        if (!getClassName(nameClass)) {
            main_map.put(nameClass, new HashMap<>());
        } else {
            throw new ErrorCreateClass(String.format("error create class => %s in base", nameClass));
        }
    }

    public void saveInt(String nameClass, String nameVar, int var_) {
        if (getVarConst(nameClass, nameVar)) {
            main_map.get(nameClass).put(nameVar, var_);
        } else {
            throw new ErrorConst("error save or set variable <var const or class const>");
        }
    }

    public void saveFloat(String nameClass, String nameVar, float var_) {
        if (getVarConst(nameClass, nameVar)) {
            main_map.get(nameClass).put(nameVar, var_);
        } else {
            throw new ErrorConst("error save or set variable <var const or class const>");
        }
    }

    public void saveBoolean(String nameClass, String nameVar, boolean var_) {
        if (getVarConst(nameClass, nameVar)) {
            main_map.get(nameClass).put(nameVar, var_);
        } else {
            throw new ErrorConst("error save or set variable <var const or class const>");
        }
    }

    public void saveString(String nameClass, String nameVar, String var_) {
        if (getVarConst(nameClass, nameVar)) {
            main_map.get(nameClass).put(nameVar, var_);
        } else {
            throw new ErrorConst("error save or set variable <var const or class const>");
        }
    }

    public int readInt(String nameClass, String nameVar) {
        return (int)main_map.get(nameClass).get(nameVar);
    }

    public float readFloat(String nameClass, String nameVar) {
        return (float)main_map.get(nameClass).get(nameVar);
    }

    public boolean readBoolean(String nameClass, String nameVar) {
        return (boolean)main_map.get(nameClass).get(nameVar);
    }

    public Object readObject(String nameClass, String nameVar) {
        return main_map.get(nameClass).get(nameVar);
    }

    public String readString(String nameClass, String nameVar) {
        return (String)main_map.get(nameClass).get(nameVar);
    }

    private boolean getVarConst(String nameClass, String nameVar) {
        for (Map.Entry<String, String> i : main_meta_const_data.entrySet()) {
            final String type = i.getValue();
            if (type.equals("@var") || type.equals("@*var")) {
                final String[] value = i.getKey().split("-");
                if (value[0].equals(nameClass) && value[1].equals(nameVar)) {
                    return false;
                }
            } else if (type.equals("@class") || type.equals("@*class")) {
                final String value = i.getKey();
                if (value.equals(nameClass)) {
                    return false;
                }
            }
        }

        return true;
    }

    @Overload
    private boolean getVarConstSystem(String nameClass, String nameVar) {
        for (Map.Entry<String, String> i : main_meta_const_data.entrySet()) {
            final String type = i.getValue();
            if (type.equals("@*var")) {
                final String[] value = i.getKey().split("-");
                if (value[0].equals(nameClass) && value[1].equals(nameVar)) {
                    return false;
                }
            } else if (type.equals("@*class")) {
                final String value = i.getKey();
                if (value.equals(nameClass)) {
                    return false;
                }
            }
        }

        return true;
    }

    @Overload
    private boolean getVarConstSystem(String nameClass) {
        for (Map.Entry<String, String> i : main_meta_const_data.entrySet()) {
            final String type = i.getValue();
            if (type.equals("@*class")) {
                final String value = i.getKey();
                if (value.equals(nameClass)) {
                    return false;
                }
            }
        }

        return true;
    }

    private boolean getClassName(String nameClass) {
        for (Map.Entry<String, String> i : main_meta_configuration.entrySet()) {
            if (i.getValue().equals("@class")) {
                if (i.getKey().equals(nameClass)) {
                    return true;
                }
            }
        }
        return false;
    }
}
