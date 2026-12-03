package kava.client.module;

public enum Category {
    COMBAT("Бой"),
    MOVEMENT("Движение"),
    RENDER("Рендер"),
    MISC("Разное");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
