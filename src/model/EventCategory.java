package model;
public enum EventCategory {
    FESTA("Festa"),
    EVENTO_ESPORTIVO("Evento Esportivo"),
    SHOW("Show"),
    CONFERENCIA("Conferência"),
    WORKSHOP("Workshop"),
    TEATRO("Teatro"),
    CINEMA("Cinema"),
    EXPOSICAO("Exposição"),
    GASTRONOMIA("Gastronomia"),
    OUTRO("Outro");

    private final String description;

    EventCategory(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return description;
    }

    /**
     * Converte uma string em EventCategory
     */
    public static EventCategory fromString(String text) {
        for (EventCategory category : EventCategory.values()) {
            if (category.description.equalsIgnoreCase(text) || category.name().equalsIgnoreCase(text)) {
                return category;
            }
        }
        return OUTRO;
    }
}
