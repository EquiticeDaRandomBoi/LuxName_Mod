package com.equitice.luxname;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class RenameStorage {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("luxname_renames.json");
    private static final String NBT_KEY = "luxname_id";
    private static Map<String, String> names = new HashMap<>();
    private static final WeakHashMap<ItemStack, Integer> SLOT_MAP = new WeakHashMap<>();

    public static void registerTickListener() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            SLOT_MAP.clear();
            if (client.player == null) return;
            Inventory inv = client.player.getInventory();
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack s = inv.getItem(i);
                if (!s.isEmpty()) SLOT_MAP.put(s, i);
            }
        });
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            String json = Files.readString(FILE);
            @SuppressWarnings("unchecked")
            Map<String, String> loaded = GSON.fromJson(json, Map.class);
            if (loaded != null) names = loaded;
        } catch (IOException e) { LuxName.LOGGER.error("Failed to load renames", e); }
    }

    public static void save() {
        try { Files.writeString(FILE, GSON.toJson(names)); }
        catch (IOException e) { LuxName.LOGGER.error("Failed to save renames", e); }
    }

    public static void set(ItemStack stack, String legacyName) { names.put(assignKey(stack), legacyName); save(); }
    public static String get(ItemStack stack) { if (stack.isEmpty()) return null; return names.get(lookupKey(stack)); }
    public static boolean clear(ItemStack stack) { if (names.remove(lookupKey(stack)) != null) { save(); return true; } return false; }

    private static String assignKey(ItemStack stack) {
        Minecraft client = Minecraft.getInstance();
        return (client != null && client.getSingleplayerServer() != null) ? ensureUuid(stack) : mpKey(stack);
    }

    private static String lookupKey(ItemStack stack) {
        CustomData c = stack.get(DataComponents.CUSTOM_DATA);
        if (c != null) {
            CompoundTag nbt = c.copyTag();
            if (nbt.contains(NBT_KEY)) {
                String id = nbt.getString(NBT_KEY).orElse(null);
                if (id != null && !id.isEmpty()) return id;
            }
        }
        return mpKey(stack);
    }

    private static String mpKey(ItemStack stack) {
        Integer slot = SLOT_MAP.get(stack);
        Minecraft client = Minecraft.getInstance();
        if (slot != null && client != null) return serverAddr(client) + ":" + slot + ":" + componentKey(stack);
        return componentKey(stack);
    }

    private static String serverAddr(Minecraft client) {
        if (client.getSingleplayerServer() != null) return "sp";
        ServerData e = client.getCurrentServer();
        return e != null ? "mp:" + e.ip : "mp:unknown";
    }

    private static String ensureUuid(ItemStack clientStack) {
        CustomData existing = clientStack.get(DataComponents.CUSTOM_DATA);
        CompoundTag nbt = existing != null ? existing.copyTag() : new CompoundTag();
        if (nbt.contains(NBT_KEY)) {
            String id = nbt.getString(NBT_KEY).orElse(null);
            if (id != null && !id.isEmpty()) return id;
        }
        String uuid = UUID.randomUUID().toString();
        nbt.putString(NBT_KEY, uuid);
        clientStack.set(DataComponents.CUSTOM_DATA, CustomData.of(nbt));
        Minecraft client = Minecraft.getInstance();
        if (client != null && client.getSingleplayerServer() != null && client.player != null) {
            UUID playerUuid = client.player.getUUID();
            client.getSingleplayerServer().submit(() -> {
                ServerPlayer sp = client.getSingleplayerServer().getPlayerList().getPlayer(playerUuid);
                if (sp == null) return;
                ItemStack ss = sp.getMainHandItem();
                if (ss.isEmpty()) return;
                CustomData sc = ss.get(DataComponents.CUSTOM_DATA);
                CompoundTag snbt = sc != null ? sc.copyTag() : new CompoundTag();
                if (!snbt.contains(NBT_KEY)) { snbt.putString(NBT_KEY, uuid); ss.set(DataComponents.CUSTOM_DATA, CustomData.of(snbt)); }
            });
        }
        return uuid;
    }

    private static String componentKey(ItemStack stack) {
        StringBuilder sb = new StringBuilder();
        sb.append(BuiltInRegistries.ITEM.getKey(stack.getItem())).append('#').append(stack.getDamageValue());
        appendEnchantments(sb, stack.get(DataComponents.ENCHANTMENTS));
        appendEnchantments(sb, stack.get(DataComponents.STORED_ENCHANTMENTS));
        return sb.toString();
    }

    private static void appendEnchantments(StringBuilder sb, ItemEnchantments component) {
        if (component == null || component.isEmpty()) return;
        List<String> parts = new ArrayList<>();
        for (Holder<Enchantment> entry : component.keySet())
            entry.unwrapKey().ifPresent(k -> parts.add(k + "=" + component.getLevel(entry)));
        Collections.sort(parts);
        for (String p : parts) sb.append('|').append(p);
    }
}
