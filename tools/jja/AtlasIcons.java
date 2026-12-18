import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Produce mip-safe copies of odd-sized RP icons. Never modify the original HUD art. */
class AtlasIcons {
    public static void main(String[] args) throws IOException {
        Path textures = Path.of(args[0]);
        for (int i = 1; i < args.length; i++) {
            String name = args[i];
            var source = ImageIO.read(textures.resolve(name + ".png").toFile());
            int width = source.getWidth(), height = source.getHeight();
            if (width % 16 == 0 && height % 16 == 0) continue;
            var file = textures.resolve("atlas/" + name + ".png");
            Files.createDirectories(file.getParent());
            // Minecraft generates four mip levels for the shared terrain atlas.
            // Sample nearest texels so a transparent edge retains its exact palette.
            int w = (width + 15) / 16 * 16, h = (height + 15) / 16 * 16;
            var sprite = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
                sprite.setRGB(x, y, source.getRGB((2 * x + 1) * width / (2 * w), (2 * y + 1) * height / (2 * h)));
            }
            ImageIO.write(sprite, "PNG", file.toFile());
            System.out.println(name);
        }
    }
}
