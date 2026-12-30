package api.com;

import jlti.view.TEntry;

public interface ConsoleApiInterfaceRoot {
    void ShutDownNow();
    void Reboot();
    void ShutDownNowOs();
    void RebootOs();
    void rebootResizesProgram();
    void terminalOnfUI(boolean i);
    void onfModeApls(boolean onf, int tms);
    void delFlagInDropList(String name);
    void newFlagInDropList(String name);
    int setCurrentFlagIfIn(String name);
    void ConsoleSetCoordinateCursorADM(int x, int y);
}