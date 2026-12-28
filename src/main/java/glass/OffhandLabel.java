package glass;

/** Formats the live offhand stack for the HUD. */
public final class OffhandLabel {
    private OffhandLabel() { }

    public static String format(String prefix, String emptyLabel, String itemName, int count) {
        if (count <= 0 || itemName == null || itemName.isBlank()) return prefix + emptyLabel;
        return prefix + itemName + (count > 1 ? " ×" + count : "");
    }
}
