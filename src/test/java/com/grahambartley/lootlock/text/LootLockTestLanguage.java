package com.grahambartley.lootlock.text;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.netty.buffer.Unpooled;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextCodecs;
import net.minecraft.util.Language;

public final class LootLockTestLanguage {
  private LootLockTestLanguage() {}

  private static final Language VANILLA = Language.getInstance();

  private static volatile boolean installed = false;

  public static synchronized void install() {
    if (installed) {
      return;
    }
    Language.setInstance(new MapLanguage(loadEnUs()));
    installed = true;
  }

  public static List<String> readWithoutTheMod(Supplier<List<Text>> server) {
    return readOnClient(VANILLA, server);
  }

  static List<String> readInPortuguese(Supplier<List<Text>> server) {
    return readOnClient(new MapLanguage(load("pt_br")), server);
  }

  private static List<String> readOnClient(Language client, Supplier<List<Text>> server) {
    Language original = Language.getInstance();
    try {
      Language.setInstance(new MapLanguage(loadEnUs(), VANILLA));
      RegistryByteBuf packet = new RegistryByteBuf(Unpooled.buffer(), DynamicRegistryManager.EMPTY);
      List<Text> messages = server.get();
      messages.forEach(text -> TextCodecs.UNLIMITED_REGISTRY_PACKET_CODEC.encode(packet, text));
      Language.setInstance(client);
      return messages.stream()
          .map(ignored -> TextCodecs.UNLIMITED_REGISTRY_PACKET_CODEC.decode(packet).getString())
          .toList();
    } finally {
      Language.setInstance(original);
    }
  }

  static Map<String, String> loadEnUs() {
    return load("en_us");
  }

  private static Map<String, String> load(String language) {
    Path path = Path.of("src/main/resources/assets/loot-lock/lang/" + language + ".json");
    try {
      String json = Files.readString(path);
      JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
      Map<String, String> entries = new LinkedHashMap<>();
      for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
        entries.put(entry.getKey(), entry.getValue().getAsString());
      }
      return entries;
    } catch (Exception ex) {
      throw new RuntimeException("Failed to load " + path.toAbsolutePath(), ex);
    }
  }

  private static final class MapLanguage extends Language {
    private final Map<String, String> entries;
    private final Language vanilla;

    MapLanguage(Map<String, String> entries) {
      this(entries, null);
    }

    MapLanguage(Map<String, String> entries, Language vanilla) {
      this.entries = entries;
      this.vanilla = vanilla;
    }

    @Override
    public String get(String key, String fallback) {
      if (vanilla != null && !entries.containsKey(key)) {
        return vanilla.get(key, fallback);
      }
      return entries.getOrDefault(key, fallback);
    }

    @Override
    public boolean hasTranslation(String key) {
      return entries.containsKey(key) || (vanilla != null && vanilla.hasTranslation(key));
    }

    @Override
    public boolean isRightToLeft() {
      return false;
    }

    @Override
    public OrderedText reorder(StringVisitable text) {
      return OrderedText.styledForwardsVisitedString(text.getString(), Style.EMPTY);
    }
  }
}
