package com.yigit.canta;

public enum CantaType {
    NORMAL("sirt_cantasi"),
    YUNUS("yunus_cantasi"),
    KEDI("kedi_cantasi"),
    MADENCI("madenci_cantasi"),
    CIFTCI("ciftci_cantasi"),
    ATES("ates_cantasi"),
    TUY("tuy_cantasi");

    public final String id;

    CantaType(String id) {
        this.id = id;
    }
}
