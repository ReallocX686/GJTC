package jsee;

import java.util.ArrayList;
import java.util.List;

/*
 * create 08 2026
 * © i539/i686
 * on C/C++
 *
 * instruction SEE L-1.0
 *                 V-1.0
 * standart
 *
 * IC_000 - remove str do
 * IC_001 - read do master char
 * IC_002 - equals char is master char in
 * IC_003 - equals char is master char operator
 * IC_004 - equals char is master char operator 2
 * IC_005 - get char in string
 * IC_100 - get value
 * IC_101 - out len ic 100
 * IC_102 - out list ArrayList
 * IC_200 - get str value
 * IC_201 - out len ic 200
 * IC_300 - get () value
 * IC_301 - out len ic 300
 * IC_400 - get <> value
 * IC_401 - out len ic 400
 * IC_500 - get {} value
 * IC_501 - out len ic 500
 * IS_600 - new struct for ic 600
 * IC_600 - get operator char out list
 * IC_601 - free ic 600
 */
public final class SEE_10 {
    private static final char MASTER_CHAR_000 = '0';
    private static final char MASTER_CHAR_001 = '1';
    private static final char MASTER_CHAR_002 = '2';
    private static final char MASTER_CHAR_003 = '3';
    private static final char MASTER_CHAR_004 = '4';
    private static final char MASTER_CHAR_005 = '5';
    private static final char MASTER_CHAR_006 = '6';
    private static final char MASTER_CHAR_007 = '7';

    private static final char MASTER_CHAR_OPR_000 = '+';
    private static final char MASTER_CHAR_OPR_001 = '-';
    private static final char MASTER_CHAR_OPR_002 = '*';
    private static final char MASTER_CHAR_OPR_003 = '/';
    private static final char MASTER_CHAR_OPR_004 = '&';
    private static final char MASTER_CHAR_OPR_005 = '|';
    private static final char MASTER_CHAR_OPR_006 = '^';
    private static final char MASTER_CHAR_OPR_007 = '=';

    public static class See10Is600 {
        public List<String> valueList = new ArrayList<>();
        public List<String> operatorList = new ArrayList<>();
    }

    private static void voidMaxLenException(String in) {
        throw new RuntimeException("MaxLenException in " + in);
    }

    public static String see10Ic000(String t, int ot) {
        if (ot >= t.length()) {
            voidMaxLenException("<SEE 10 : IC_000>");
        }
        return t.substring(ot);
    }

    public static String see10Ic001(String t) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < t.length(); i++) {
            if (see10Ic002(t.charAt(i)) == 1) {
                break;
            } else {
                out.append(t.charAt(i));
            }
        }
        return out.toString();
    }

    public static int see10Ic002(char t) {
        if (t == MASTER_CHAR_000 || t == MASTER_CHAR_001 || t == MASTER_CHAR_002 ||
                t == MASTER_CHAR_003 || t == MASTER_CHAR_004 || t == MASTER_CHAR_005 ||
                t == MASTER_CHAR_006 || t == MASTER_CHAR_007) {
            return 1;
        }
        return 0;
    }

    public static int see10Ic003(char t) {
        if (t == MASTER_CHAR_OPR_000 || t == MASTER_CHAR_OPR_001 || t == MASTER_CHAR_OPR_002 ||
                t == MASTER_CHAR_OPR_003 || t == MASTER_CHAR_OPR_004 || t == MASTER_CHAR_OPR_005 ||
                t == MASTER_CHAR_OPR_006 || t == MASTER_CHAR_OPR_007) {
            return 1;
        }
        return 0;
    }

    public static int see10Ic004(char m, char t) {
        if ((m == MASTER_CHAR_OPR_004 || m == MASTER_CHAR_OPR_005 || m == MASTER_CHAR_OPR_006) &&
                t == MASTER_CHAR_OPR_004) {
            return 1;
        }
        return 0;
    }

    public static int see10Ic005(String t, char s) {
        return t.indexOf(s) != -1 ? 1 : 0;
    }

    public static String see10Ic100(String t, int ot) {
        int td1 = 0;
        int ct = 0;
        StringBuilder out = new StringBuilder();

        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c != ' ' && td1 == 10) {
                out.append(c);
                continue;
            } else if (c == ' ' && td1 == 10) {
                break;
            }

            if (c != ' ' && td1 == 1) {
                continue;
            } else if (c == ' ' && td1 == 1) {
                ct++;
                td1 = 0;
                continue;
            }

            if (c == ' ' && td1 == 0) {
                continue;
            } else if (c != ' ' && td1 == 0) {
                if (ct == ot) {
                    td1 = 10;
                    out.append(c);
                } else {
                    td1 = 1;
                }
            }
        }
        return out.toString();
    }

    public static int see10Ic101(String t) {
        int td1 = 0;
        int out = 0;
        for (int i = 0; i < t.length(); i++) {
            if (t.charAt(i) == ' ' && td1 == 1) {
                out++;
                td1 = 0;
            }
            if (t.charAt(i) != ' ' && td1 == 0) {
                td1 = 1;
            }
        }
        return out;
    }

    public static List<String> see10Ic102(String in) {
        List<String> out = new ArrayList<>();

        for (int i = 0; i < see10Ic101(in) + 1; i++) {
            out.add(see10Ic100(in, i));
        }

        return out;
    }

    public static String see10Ic200(String t, int ot) {
        int td1 = 0;
        int ct = 0;
        StringBuilder out = new StringBuilder();

        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c != '"' && td1 == 10) {
                out.append(c);
            } else if (c == '"' && td1 == 10) {
                break;
            }

            if (c != '"' && td1 == 1) {
                continue;
            } else if (c == '"' && td1 == 1) {
                ct++;
                td1 = 0;
                continue;
            }

            if (c != '"' && td1 == 0) {
                continue;
            } else if (c == '"' && td1 == 0) {
                if (ct == ot) {
                    td1 = 10;
                } else {
                    td1 = 1;
                }
            }
        }
        return out.toString();
    }

    public static int see10Ic201(String t) {
        int td1 = 0;
        int out = 0;
        for (int i = 0; i < t.length(); i++) {
            if (t.charAt(i) == '"' && td1 == 10) {
                td1 = 0;
                out++;
                continue;
            }
            if (t.charAt(i) == '"' && td1 == 0) {
                td1 = 10;
            }
        }
        return out;
    }

    public static String see10Ic300(String t, int ot) {
        int td1 = 0;
        int ct = 0;
        StringBuilder out = new StringBuilder();
        int rc = 0;
        int rc2 = 0;

        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);

            if (c != ')' && td1 == 10) {
                if (c == '(') {
                    rc++;
                }
                out.append(c);
            } else if (c == ')' && td1 == 10) {
                if (rc > 0) {
                    out.append(c);
                    rc--;
                } else {
                    break;
                }
            }

            if (c != ')' && td1 == 1) {
                if (c == '(') {
                    rc2++;
                }
                continue;
            } else if (c == ')' && td1 == 1) {
                rc2--;
                if (rc2 == 0) {
                    ct++;
                }
                td1 = 0;
                continue;
            }

            if (c == ')' && td1 == 0) {
                if (rc2 != 0) {
                    rc2--;
                }
                if (rc2 == 0) {
                    ct++;
                }
            } else if (c != '(' && td1 == 0) {
                continue;
            } else if (c == '(' && td1 == 0) {
                if (ct == ot && rc2 == 0) {
                    td1 = 10;
                } else {
                    td1 = 1;
                }
                rc2++;
            }
        }
        return out.toString();
    }

    public static int see10Ic301(String t) {
        int td1 = 0;
        int out = 0;
        int rc = 0;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c == ')' && td1 == 1) {
                if (rc != 0) {
                    rc--;
                } else {
                    out++;
                    td1 = 0;
                }
                continue;
            }
            if (c != ')' && td1 == 1) {
                if (c == '(') {
                    rc++;
                }
                continue;
            }
            if (c == '(' && td1 == 0) {
                td1 = 1;
            }
        }
        if (out != 0) {
            out--;
        }
        return out;
    }

    public static String see10Ic400(String t, int ot) {
        int td1 = 0;
        int ct = 0;
        StringBuilder out = new StringBuilder();
        int rc = 0;
        int rc2 = 0;

        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);

            if (c != '>' && td1 == 10) {
                if (c == '<') {
                    rc++;
                }
                out.append(c);
            } else if (c == '>' && td1 == 10) {
                if (rc > 0) {
                    out.append(c);
                    rc--;
                } else {
                    break;
                }
            }

            if (c != '>' && td1 == 1) {
                if (c == '<') {
                    rc2++;
                }
                continue;
            } else if (c == '>' && td1 == 1) {
                rc2--;
                if (rc2 == 0) {
                    ct++;
                }
                td1 = 0;
                continue;
            }

            if (c == '>' && td1 == 0) {
                if (rc2 != 0) {
                    rc2--;
                }
                if (rc2 == 0) {
                    ct++;
                }
            } else if (c != '<' && td1 == 0) {
                continue;
            } else if (c == '<' && td1 == 0) {
                if (ct == ot && rc2 == 0) {
                    td1 = 10;
                } else {
                    td1 = 1;
                }
                rc2++;
            }
        }
        return out.toString();
    }

    public static int see10Ic401(String t) {
        int td1 = 0;
        int out = 0;
        int rc = 0;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c == '>' && td1 == 1) {
                if (rc != 0) {
                    rc--;
                } else {
                    out++;
                    td1 = 0;
                }
                continue;
            }
            if (c != '>' && td1 == 1) {
                if (c == '<') {
                    rc++;
                }
                continue;
            }
            if (c == '<' && td1 == 0) {
                td1 = 1;
            }
        }
        if (out != 0) {
            out--;
        }
        return out;
    }

    public static String see10Ic500(String t, int ot) {
        int td1 = 0;
        int ct = 0;
        StringBuilder out = new StringBuilder();
        int rc = 0;
        int rc2 = 0;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c != '}' && td1 == 10) {
                if (c == '{') {
                    rc++;
                }
                out.append(c);
            } else if (c == '}' && td1 == 10) {
                if (rc > 0) {
                    out.append(c);
                    rc--;
                } else {
                    break;
                }
            }
            if (c != '}' && td1 == 1) {
                if (c == '{') {
                    rc2++;
                }
                continue;
            } else if (c == '}' && td1 == 1) {
                rc2--;
                if (rc2 == 0) {
                    ct++;
                }
                td1 = 0;
                continue;
            }
            if (c == '}' && td1 == 0) {
                if (rc2 != 0) {
                    rc2--;
                }
                if (rc2 == 0) {
                    ct++;
                }
            } else if (c != '{' && td1 == 0) {
                continue;
            } else if (c == '{' && td1 == 0) {
                if (ct == ot && rc2 == 0) {
                    td1 = 10;
                } else {
                    td1 = 1;
                }
                rc2++;
            }
        }
        return out.toString();
    }

    public static int see10Ic501(String t) {
        int td1 = 0;
        int out = 0;
        int rc = 0;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c == '}' && td1 == 1) {
                if (rc != 0) {
                    rc--;
                } else {
                    out++;
                    td1 = 0;
                }
                continue;
            }
            if (c != '}' && td1 == 1) {
                if (c == '{') {
                    rc++;
                }
                continue;
            }
            if (c == '{' && td1 == 0) {
                td1 = 1;
            }
        }
        if (out != 0) {
            out--;
        }
        return out;
    }

    public static void see10Ic600(String t, See10Is600 in, int sizeStrn) {
        int size = t.length();
        StringBuilder strn = new StringBuilder();
        int ic = 0;
        for (int i = 0; i < size; i++) {
            char current = t.charAt(i);
            int m1 = see10Ic003(current);
            int m2 = 0;
            if (i + 1 < size) {
                m2 = see10Ic004(current, t.charAt(i + 1));
            }
            if (m1 == 0) {
                strn.append(current);
                ic++;
                if (ic >= sizeStrn) {
                    voidMaxLenException("<SEE 10 : IC_600 e0>");
                }
            } else {
                in.valueList.add(strn.toString());
                strn = new StringBuilder();
                ic = 0;
                if (m2 == 1) {
                    String op = "" + current + t.charAt(i + 1);
                    in.operatorList.add(op);
                    i++; // Пропускаем следующий символ оператора
                } else {
                    in.operatorList.add(String.valueOf(current));
                }
            }
        }
        in.valueList.add(strn.toString());
    }
}