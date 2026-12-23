package myvisual;

public enum Module {
    AUTO_SPRINT("Авто спринт", true),
    FULLBRIGHT("Ночное зрение", false),
    HUD("HUD", true),
    CROSSHAIR("Свой прицел", true),
    HIT("Частицы удара", true),
    HALO("Нимб", false),
    WINGS("Крылья", false),
    TRAIL("След", false);

    public final String title;
    public boolean on;

    Module(String title, boolean on) {
        this.title = title;
        this.on = on;
    }
}
