package com.fablemech.book;

import com.fablemech.Fablemech;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Data-driven definition of the Book of Wonders, loaded from {@code /data/fablemech/book/book.json}.
 * <p>
 * Contains the quest steps, motifs, tales and codex entries. Texts live in the language files via keys.
 * Requirements are tokens: {@code motif:<id>}, {@code tale:<id>}, {@code flag:<id>}.
 */
public final class FableBookDef {
    public record Step(String id, String titleKey, String hintKey, List<String> requires, List<String> requiresAny) {
    }

    public record MotifDef(String id, String item, String titleKey, String textKey, String hintKey) {
    }

    public record TaleDef(String id, String item, String titleKey, String textKey, String hintKey,
                          List<String> motifs) {
    }

    public record CodexEntry(String id, String titleKey, String textKey, String hintKey,
                             List<String> requires, List<String> requiresAny) {
    }

    private static volatile FableBookDef instance;

    private final List<Step> steps;
    private final List<MotifDef> motifs;
    private final List<TaleDef> tales;
    private final List<CodexEntry> codex;

    private FableBookDef(List<Step> steps, List<MotifDef> motifs, List<TaleDef> tales, List<CodexEntry> codex) {
        this.steps = List.copyOf(steps);
        this.motifs = List.copyOf(motifs);
        this.tales = List.copyOf(tales);
        this.codex = List.copyOf(codex);
    }

    public static FableBookDef get() {
        FableBookDef local = instance;
        if (local == null) {
            synchronized (FableBookDef.class) {
                local = instance;
                if (local == null) {
                    local = load();
                    instance = local;
                }
            }
        }
        return local;
    }

    private static FableBookDef load() {
        try (InputStream in = FableBookDef.class.getResourceAsStream("/data/fablemech/book/book.json")) {
            if (in == null) {
                Fablemech.LOGGER.warn("Fablemech: book.json not found, using an empty Book of Wonders");
                return new FableBookDef(List.of(), List.of(), List.of(), List.of());
            }
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();

            List<Step> steps = new ArrayList<>();
            for (JsonElement el : array(root, "steps")) {
                JsonObject o = el.getAsJsonObject();
                steps.add(new Step(str(o, "id"), str(o, "titleKey"), str(o, "hintKey"),
                        strings(o, "requires"), strings(o, "requiresAny")));
            }
            List<MotifDef> motifs = new ArrayList<>();
            for (JsonElement el : array(root, "motifs")) {
                JsonObject o = el.getAsJsonObject();
                motifs.add(new MotifDef(str(o, "id"), str(o, "item"), str(o, "titleKey"),
                        str(o, "textKey"), str(o, "hintKey")));
            }
            List<TaleDef> tales = new ArrayList<>();
            for (JsonElement el : array(root, "tales")) {
                JsonObject o = el.getAsJsonObject();
                tales.add(new TaleDef(str(o, "id"), str(o, "item"), str(o, "titleKey"), str(o, "textKey"),
                        str(o, "hintKey"), strings(o, "motifs")));
            }
            List<CodexEntry> codex = new ArrayList<>();
            for (JsonElement el : array(root, "codex")) {
                JsonObject o = el.getAsJsonObject();
                codex.add(new CodexEntry(str(o, "id"), str(o, "titleKey"), str(o, "textKey"), str(o, "hintKey"),
                        strings(o, "requires"), strings(o, "requiresAny")));
            }
            return new FableBookDef(steps, motifs, tales, codex);
        } catch (Exception e) {
            Fablemech.LOGGER.error("Fablemech: failed to load book.json", e);
            return new FableBookDef(List.of(), List.of(), List.of(), List.of());
        }
    }

    private static JsonArray array(JsonObject o, String key) {
        return o.has(key) && o.get(key).isJsonArray() ? o.getAsJsonArray(key) : new JsonArray();
    }

    private static String str(JsonObject o, String key) {
        return o.has(key) ? o.get(key).getAsString() : "";
    }

    private static List<String> strings(JsonObject o, String key) {
        List<String> out = new ArrayList<>();
        for (JsonElement el : array(o, key)) {
            out.add(el.getAsString());
        }
        return out;
    }

    public List<Step> steps() {
        return steps;
    }

    public List<MotifDef> motifs() {
        return motifs;
    }

    public List<TaleDef> tales() {
        return tales;
    }

    public List<CodexEntry> codex() {
        return codex;
    }

    public MotifDef findMotif(String id) {
        for (MotifDef def : motifs) {
            if (def.id().equals(id)) {
                return def;
            }
        }
        return null;
    }

    public TaleDef findTale(String id) {
        for (TaleDef def : tales) {
            if (def.id().equals(id)) {
                return def;
            }
        }
        return null;
    }

    /**
     * Turns an item id from book.json (e.g. {@code fablemech:motif_sprout}) into an ItemStack.
     */
    public ItemStack stackFor(String itemId) {
        try {
            ResourceLocation loc = ResourceLocation.parse(itemId);
            Item item = BuiltInRegistries.ITEM.get(loc);
            if (item == null || item == Items.AIR) {
                return ItemStack.EMPTY;
            }
            return new ItemStack(item);
        } catch (Exception e) {
            return ItemStack.EMPTY;
        }
    }

    // ---------------------------------------------------------------------
    // Requirement tokens
    // ---------------------------------------------------------------------

    public static boolean tokenSatisfied(String token, Set<String> motifs, Set<String> tales, Set<String> flags) {
        if (token.startsWith("motif:")) {
            return motifs.contains(token.substring("motif:".length()));
        }
        if (token.startsWith("tale:")) {
            return tales.contains(token.substring("tale:".length()));
        }
        if (token.startsWith("flag:")) {
            return flags.contains(token.substring("flag:".length()));
        }
        return false;
    }

    public static boolean requirementsMet(List<String> all, List<String> any,
                                          Set<String> motifs, Set<String> tales, Set<String> flags) {
        if (all != null) {
            for (String token : all) {
                if (!tokenSatisfied(token, motifs, tales, flags)) {
                    return false;
                }
            }
        }
        if (any != null && !any.isEmpty()) {
            boolean matched = false;
            for (String token : any) {
                if (tokenSatisfied(token, motifs, tales, flags)) {
                    matched = true;
                    break;
                }
            }
            if (!matched) {
                return false;
            }
        }
        return true;
    }

    public boolean stepDone(Step step, Set<String> motifs, Set<String> tales, Set<String> flags) {
        return requirementsMet(step.requires(), step.requiresAny(), motifs, tales, flags);
    }

    public boolean codexUnlocked(CodexEntry entry, Set<String> motifs, Set<String> tales, Set<String> flags) {
        return requirementsMet(entry.requires(), entry.requiresAny(), motifs, tales, flags);
    }

    public List<String> completedSteps(Set<String> motifs, Set<String> tales, Set<String> flags) {
        List<String> done = new ArrayList<>();
        for (Step step : steps) {
            if (stepDone(step, motifs, tales, flags)) {
                done.add(step.id());
            }
        }
        return done;
    }
}
