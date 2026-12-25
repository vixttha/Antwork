package org.antwork.core.governance;

/** Governing architectural laws enforced mechanically at runtime and CI. */
public enum LawId {
    LAW_001_EVERYTHING_IS_MECHANICAL("LAW-001", "Everything is mechanical");

    private final String code;
    private final String title;

    LawId(String code, String title) {
        this.code = code;
        this.title = title;
    }

    public String code() {
        return code;
    }

    public String title() {
        return title;
    }
}
