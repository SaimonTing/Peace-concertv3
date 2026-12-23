package com.peace.concert;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class Menu implements InventoryHolder {
    static final int INFO = 4, VOLUME = 10, BASS = 11, TREBLE = 12, RANGE = 13, LOOP = 15, PLAY = 16, MIC = 21, MIC_VOLUME = 23;

    final String key;
    private final Inventory inventory = Bukkit.createInventory(this, 27, Component.text("Peace Concert"));

    Menu(String key) { this.key = key; }

    @Override
    public Inventory getInventory() { return inventory; }

    void draw(PeaceConcert.Box box, long mics) {
        Sound s = box.sound;
        String hint = "Left click: barao, Right click: komao";
        set(INFO, Material.JUKEBOX, "Music Box",
                "Gaan: " + (box.title == null ? "disc nei" : box.title),
                "Connected speaker: " + box.speakers.size(),
                "Active mic: " + mics);
        set(MIC, Material.END_ROD, "Mic: " + (s.micOn ? "ON" : "OFF"), "Click: on/off");
        set(MIC_VOLUME, Material.GOAT_HORN, "Mic volume: " + s.micVolume + "%", hint);
        set(VOLUME, Material.BELL, "Volume: " + s.volume + "%", hint);
        set(BASS, Material.NOTE_BLOCK, "Bass: " + s.bass + " dB", hint);
        set(TREBLE, Material.AMETHYST_SHARD, "Treble: " + s.treble + " dB", hint);
        set(RANGE, Material.SPYGLASS, "Range: " + s.range + " block", hint);
        set(LOOP, Material.CLOCK, "Loop: " + (s.loop ? "ON" : "OFF"), "Click: on/off");
        boolean playing = box.playback != null;
        set(PLAY, playing ? Material.RED_DYE : Material.LIME_DYE, playing ? "Stop" : "Play", "Shuru theke bajbe");
    }

    private void set(int slot, Material material, String name, String... lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.itemName(Component.text(name));
        meta.lore(Arrays.stream(lore).map(Component::text).toList());
        stack.setItemMeta(meta);
        inventory.setItem(slot, stack);
    }
}
