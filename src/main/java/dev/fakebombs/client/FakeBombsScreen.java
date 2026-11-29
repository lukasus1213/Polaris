package dev.fakebombs.client;

import dev.fakebombs.FakeBombsClient;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class FakeBombsScreen extends Screen {
    private enum Tab { PLAYERS, LEAKS, ADDONS, SETTINGS }

    private Tab tab = Tab.PLAYERS;
    private UUID selectedPlayer;
    private final List<FakeLeak> leaks = new ArrayList<>();
    private int sequence = 0;
    private int accent = 0xFF9B6BFF;
    private int background = 0xE9141420;
    private int panel = 0xFF202031;

    public FakeBombsScreen() {
        super(Component.literal("FakeBombs"));
    }

    @Override
    protected void init() {
        int left = width / 2 - 180;
        int top = height / 2 - 115;

        addRenderableWidget(Button.builder(Component.literal("GRACZE"), b -> { tab = Tab.PLAYERS; rebuild(); })
                .bounds(left + 12, top + 12, 82, 20).build());
        addRenderableWidget(Button.builder(Component.literal("WYCIEKI"), b -> { tab = Tab.LEAKS; rebuild(); })
                .bounds(left + 100, top + 12, 82, 20).build());
        addRenderableWidget(Button.builder(Component.literal("DODATKI"), b -> { tab = Tab.ADDONS; rebuild(); })
                .bounds(left + 188, top + 12, 82, 20).build());
        addRenderableWidget(Button.builder(Component.literal("USTAWIENIA"), b -> { tab = Tab.SETTINGS; rebuild(); })
                .bounds(left + 276, top + 12, 82, 20).build());

        if (tab == Tab.PLAYERS) {
            int y = top + 48;
            for (AbstractClientPlayer player : nearbyPlayers()) {
                UUID id = player.getUUID();
                String name = player.getName().getString();
                addRenderableWidget(Button.builder(Component.literal(name + "  ›"), b -> {
                    selectedPlayer = id;
                    rebuild();
                }).bounds(left + 16, y, 165, 20).build());
                y += 24;
                if (y > top + 175) break;
            }
        } else if (tab == Tab.LEAKS) {
            int y = top + 48;
            for (FakeLeak leak : leaks) {
                addRenderableWidget(Button.builder(Component.literal(leak.playerName() + "  •  " + leak.fakeIp()), b -> {
                    selectedPlayer = leak.playerId();
                    rebuild();
                }).bounds(left + 16, y, 340, 20).build());
                y += 24;
            }
        } else if (tab == Tab.ADDONS) {
            addRenderableWidget(Button.builder(Component.literal("Akcent: fioletowy"), b -> {
                accent = accent == 0xFF9B6BFF ? 0xFFFF657A : 0xFF9B6BFF;
                rebuild();
            }).bounds(left + 16, top + 52, 150, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Tło: ciemne"), b -> {
                background = background == 0xE9141420 ? 0xE91A202A : 0xE9141420;
                rebuild();
            }).bounds(left + 16, top + 80, 150, 20).build());
        } else {
            addRenderableWidget(Button.builder(Component.literal("Wyczyść znacznik"), b -> {
                FakeBombsState.clear();
            }).bounds(left + 16, top + 52, 150, 20).build());
        }

        if (selectedPlayer != null) {
            addRenderableWidget(Button.builder(Component.literal("Wygeneruj FAKE WYCIEK"), b -> {
                AbstractClientPlayer player = findPlayer(selectedPlayer);
                if (player != null) {
                    leaks.removeIf(leak -> leak.playerId().equals(selectedPlayer));
                    leaks.add(FakeLeak.create(selectedPlayer, player.getName().getString(), sequence++));
                    tab = Tab.LEAKS;
                    rebuild();
                }
            }).bounds(left + 190, top + 52, 165, 20).build());

            addRenderableWidget(Button.builder(Component.literal("FAKE BOMB • 60s"), b -> {
                FakeBombsState.activate(selectedPlayer);
            }).bounds(left + 190, top + 80, 165, 20).build());
        }

        addRenderableWidget(Button.builder(Component.literal("ZAMKNIJ"), b -> onClose())
                .bounds(left + 278, top + 204, 80, 20).build());
    }

    private void rebuild() {
        clearWidgets();
        init();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        int left = width / 2 - 180;
        int top = height / 2 - 115;
        graphics.fill(left, top, left + 370, top + 235, background);
        graphics.fill(left, top, left + 370, top + 3, accent);
        graphics.drawString(font, "FAKEBOMBS", left + 14, top + 42, 0xFFFFFFFF, false);
        graphics.drawString(font, tab.name(), left + 14, top + 31, accent, false);
        graphics.drawString(font, "Minecraft 1.21.4 • Fabric", left + 205, top + 31, 0xFF9292A8, false);

        if (tab == Tab.PLAYERS) {
            int y = top + 48;
            for (AbstractClientPlayer player : nearbyPlayers()) {
                int ping = pingOf(player.getUUID());
                graphics.drawString(font, "PING " + ping + " ms", left + 190, y + 6, 0xFFB7B7C8, false);
                graphics.drawString(font, "Zbroja: " + armorSummary(player), left + 16, y + 22, 0xFFB7B7C8, false);
                graphics.drawString(font, "Ręka: " + itemName(player.getMainHandItem()), left + 16, y + 34, 0xFFB7B7C8, false);
                y += 48;
                if (y > top + 170) break;
            }
        } else if (tab == Tab.LEAKS) {
            graphics.drawString(font, "FIKCYJNE DANE TESTOWE — NIE SĄ PRAWDZIWYMI IP", left + 16, top + 45, 0xFFFFC46B, false);
            if (leaks.isEmpty()) graphics.drawString(font, "Brak wycieków. Wybierz gracza i wygeneruj fake wyciek.", left + 16, top + 75, 0xFFB7B7C8, false);
        } else if (tab == Tab.ADDONS) {
            graphics.drawString(font, "Kliknij przyciski, aby przełączać motyw kolorystyczny.", left + 16, top + 40, 0xFFB7B7C8, false);
        } else {
            graphics.drawString(font, "Menu otwierane klawiszem RIGHT SHIFT.", left + 16, top + 40, 0xFFB7B7C8, false);
            graphics.drawString(font, "Marker jest lokalny i czysto wizualny.", left + 16, top + 60, 0xFFB7B7C8, false);
        }

        if (selectedPlayer != null) {
            AbstractClientPlayer selected = findPlayer(selectedPlayer);
            if (selected != null) {
                graphics.fill(left + 186, top + 112, left + 355, top + 178, panel);
                graphics.drawString(font, "PROFIL GRACZA", left + 196, top + 120, accent, false);
                graphics.drawString(font, selected.getName().getString(), left + 196, top + 136, 0xFFFFFFFF, false);
                graphics.drawString(font, "Offhand: " + itemName(selected.getOffhandItem()), left + 196, top + 152, 0xFFB7B7C8, false);
            }
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private List<AbstractClientPlayer> nearbyPlayers() {
        if (minecraft == null || minecraft.level == null || minecraft.player == null) return List.of();
        List<AbstractClientPlayer> result = new ArrayList<>();
        for (AbstractClientPlayer player : minecraft.level.players()) {
            if (player == minecraft.player) continue;
            if (player.distanceTo(minecraft.player) <= 64.0F) result.add(player);
        }
        return result;
    }

    private AbstractClientPlayer findPlayer(UUID id) {
        for (AbstractClientPlayer player : nearbyPlayers()) {
            if (player.getUUID().equals(id)) return player;
        }
        return null;
    }

    private int pingOf(UUID id) {
        if (minecraft == null || minecraft.getConnection() == null) return -1;
        PlayerInfo info = minecraft.getConnection().getPlayerInfo(id);
        return info == null ? -1 : info.getLatency();
    }

    private String armorSummary(AbstractClientPlayer player) {
        List<ItemStack> armor = player.getInventory().armor;
        String[] labels = {"B", "L", "C", "H"};
        StringBuilder out = new StringBuilder();
        for (int i = armor.size() - 1; i >= 0; i--) {
            if (!out.isEmpty()) out.append(" / ");
            out.append(labels[i]).append(": ").append(itemName(armor.get(i)));
        }
        return out.toString();
    }

    private String itemName(ItemStack stack) {
        return stack.isEmpty() ? "—" : stack.getHoverName().getString();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
