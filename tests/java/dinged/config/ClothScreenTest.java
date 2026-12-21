package dinged.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClothScreenTest {
    public static class Builder {
        public String build() {
            return new Throwable().getStackTrace()[1].getClassName();
        }
    }

    @Test
    void oneConfigCanIdentifyDingedAsTheClothCaller() throws ReflectiveOperationException {
        assertEquals(ClothScreen.class.getName(), ClothScreen.buildScreen(Builder.class, new Builder()));
    }
}
