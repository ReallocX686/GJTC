package api.com;

import jlti.view.TEntry;

public interface ConsoleApiInterface {
    String getPathInApp();
    String CurrentVersion();

    void ConsoleSetCoordinateCursor(int x, int y);
    int getCursorX();
    int getCursorY();

    void ConsolePrintMenu001(String name, String[] list);
    void ConsoleEntryInputType(char c);
    void ConsolePrintErr(String errnm, String... text);
    void ConsolePrintf(String text, Object... obj);
    void ConsolePrintln(String text);
    void ConsoleNewString();
    void ConsoleClear();

    int ConsoleGetWidth();
    int ConsoleGetHeight();

    void resetNewCurrentWidget();
    void resetSaveCurrentJC();
}