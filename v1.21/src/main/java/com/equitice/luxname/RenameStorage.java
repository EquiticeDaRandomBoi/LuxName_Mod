package com.equitice.luxname;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;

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
            PlayerInventory inv = client.player.getInventory();
            for (int i = 0; i < inv.size(); i++) {
                ItemStack s = inv.getStack(i);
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
        MinecraftClient client = MinecraftClient.getInstance();
        return (client != null && client.getServer() != null) ? ensureUuid(stack) : mpKey(stack);
    }

    private static String lookupKey(ItemStack stack) {
        NbtComponent c = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (c != null) { NbtCompound nbt = c.copyNbt(); if (nbt.contains(NBT_KEY)) return nbt.getString(NBT_KEY); }
        return mpKey(stack);
    }

    private static String mpKey(ItemStack stack) {
        Integer slot = SLOT_MAP.get(stack);
        MinecraftClient client = MinecraftClient.getInstance();
        if (slot != null && client != null) return serverAddr(client) + ":" + slot + ":" + componentKey(stack);
        return componentKey(stack);
    }

    private static String serverAddr(MinecraftClient client) {
        if (client.getServer() != null) return "sp";
        ServerInfo e = client.getCurrentServerEntry();
        return e != null ? "mp:" + e.address : "mp:unknown";
    }

    private static String ensureUuid(ItemStack stack) {
        NbtComponent existing = stack.get(DataComponentTypes.CUSTOM_DATA);
        NbtCompound nbt = existing != null ? existing.copyNbt() : new NbtCompound();
        if (nbt.contains(NBT_KEY)) return nbt.getString(NBT_KEY);
        String uuid = UUID.randomUUID().toString();
        nbt.putString(NBT_KEY, uuid);
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.getServer() != null && client.player != null) {
            UUID playerUuid = client.player.getUuid();
            client.getServer().submit(() -> {
                ServerPlayerEntity sp = client.getServer().getPlayerManager().getPlayer(playerUuid);
                if (sp == null) return;
                ItemStack ss = sp.getMainHandStack();
                if (ss.isEmpty()) return;
                NbtComponent sc = ss.get(DataComponentTypes.CUSTOM_DATA);
                NbtCompound snbt = sc != null ? sc.copyNbt() : new NbtCompound();
                if (!snbt.contains(NBT_KEY)) { snbt.putString(NBT_KEY, uuid); ss.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(snbt)); }
            });
        }
        return uuid;
    }

    private static String componentKey(ItemStack stack) {
        StringBuilder sb = new StringBuilder();
        sb.append(Registries.ITEM.getId(stack.getItem())).append('#').append(stack.getDamage());
        appendEnchantments(sb, stack.get(DataComponentTypes.ENCHANTMENTS));
        appendEnchantments(sb, stack.get(DataComponentTypes.STORED_ENCHANTMENTS));
        return sb.toString();
    }

    private static void appendEnchantments(StringBuilder sb, ItemEnchantmentsComponent component) {
        if (component == null || component.isEmpty()) return;
        List<String> parts = new ArrayList<>();
        for (RegistryEntry<Enchantment> entry : component.getEnchantments())
            entry.getKey().ifPresent(k -> parts.add(k.getValue() + "=" + component.getLevel(entry)));
        Collections.sort(parts);
        for (String p : parts) sb.append('|').append(p);
    }
}
