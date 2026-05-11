package ru.diploma.navigation.service;

public enum BenchmarkMode {
    COLD_START("Холодный запуск"),
    REUSED_INSTANCE("Повторные запросы на одном экземпляре");

    private final String displayName;

    BenchmarkMode(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
