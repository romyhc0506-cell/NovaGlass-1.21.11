package glass;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class OffhandLabelTest {
    @Test void showsCurrentItemAndStackCount() {
        assertEquals("Левая рука: Сырая говядина ×3",
                OffhandLabel.format("Левая рука: ", "Пусто", "Сырая говядина", 3));
    }

    @Test void omitsCountForSingleItem() {
        assertEquals("Левая рука: Щит",
                OffhandLabel.format("Левая рука: ", "Пусто", "Щит", 1));
    }

    @Test void emptyStackUsesEmptyLabel() {
        assertEquals("Левая рука: Пусто",
                OffhandLabel.format("Левая рука: ", "Пусто", "Щит", 0));
    }
}
