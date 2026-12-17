package io.github.xthefox.crb.domain;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.github.xthefox.crb.CRB;
import net.minecraft.resources.ResourceLocation;

import java.io.InputStreamReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;

/** Compiled Modulo opening, camera sequence, arena and clash settings. */
public record DomainSpec(String name, String family, String projection, String scene,
                         int trigger, int duration, int release, int lifetime, int radius,
                         boolean closed, boolean extend, int resistance, int color,
                         String model, String texture, String anim, String file) {
    public static final Map<String, DomainSpec> ALL = read();

    private static Map<String, DomainSpec> read() {
        try (var in = Objects.requireNonNull(DomainSpec.class.getResourceAsStream("/data/crb/domains.json"))) {
            Map<String, DomainSpec> fields = new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8),
                    new TypeToken<Map<String, DomainSpec>>() {}.getType());
            return Map.copyOf(fields);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static DomainSpec forMove(ResourceLocation id) {
        return id.getNamespace().equals(CRB.MOD_ID) ? ALL.get(id.getPath()) : null;
    }

    public int introTicks() { return duration - release; }

    public boolean brief() { return scene.isEmpty(); }
}
