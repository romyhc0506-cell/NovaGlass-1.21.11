package glass;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

final class SplashLogoTextureTest {
    private static final String RESOURCE =
            "/assets/glassvisuals/textures/gui/title/romyhc_studios.png";

    @Test
    void splashAtlasHasTheDimensionsExpectedByMinecraft() throws Exception {
        try (InputStream input = getClass().getResourceAsStream(RESOURCE)) {
            assertNotNull(input, "Splash logo resource must be packaged in the mod JAR");
            BufferedImage image = ImageIO.read(input);
            assertNotNull(image, "Splash logo must be a readable PNG");
            assertEquals(120, image.getWidth());
            assertEquals(120, image.getHeight());
        }
    }

    @Test
    void bothLogoHalvesContainVisibleArtwork() throws Exception {
        try (InputStream input = getClass().getResourceAsStream(RESOURCE)) {
            assertNotNull(input);
            BufferedImage image = ImageIO.read(input);
            long topPixels = countVisiblePixels(image, 0, 60);
            long bottomPixels = countVisiblePixels(image, 60, 120);
            assertTrue(topPixels > 100, "Left logo half must not be blank");
            assertTrue(bottomPixels > 100, "Right logo half must not be blank");
        }
    }

    private static long countVisiblePixels(BufferedImage image, int minY, int maxY) {
        long count = 0;
        for (int y = minY; y < maxY; y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) >>> 24) > 16) count++;
            }
        }
        return count;
    }
}
