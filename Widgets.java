package com.abdel.prism.hud;

import com.abdel.prism.config.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

/** Простые информационные виджеты: одна строка текста, перетаскиваются в редакторе HUD. */
public final class Widgets {
    public record Widget(Config.Module module, BiFunction<MinecraftClient, ClientPlayerEntity, String> text) {}

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    public static final List<Widget> ALL = new ArrayList<>();

    static {
        add("w_dir", "Направление", (mc, p) -> "Смотришь: " + p.getHorizontalFacing().asString());
        add("w_angle", "Углы взгляда", (mc, p) -> String.format("Yaw %.1f / Pitch %.1f", MathHelper.wrapDegrees(p.getYaw()), p.getPitch()));
        add("w_biome", "Биом", (mc, p) -> "Биом: " + mc.world.getBiome(p.getBlockPos()).getKey().map(k -> k.getValue().getPath()).orElse("?"));
        add("w_dimension", "Измерение", (mc, p) -> "Мир: " + mc.world.getRegistryKey().getValue().getPath());
        add("w_chunk", "Чанк", (mc, p) -> Config.STREAMER.enabled ? "Чанк скрыт" : "Чанк " + (p.getBlockX() >> 4) + " " + (p.getBlockZ() >> 4));
        add("w_inchunk", "Позиция в чанке", (mc, p) -> "В чанке " + (p.getBlockX() & 15) + " " + (p.getBlockZ() & 15));
        add("w_nether", "Координаты портала", (mc, p) -> Config.STREAMER.enabled ? "Портал скрыт" : portal(mc, p));
        add("w_height", "Высота Y", (mc, p) -> "Y " + p.getBlockY());
        add("w_worldtime", "Время в мире", (mc, p) -> worldClock(mc.world.getTimeOfDay()));
        add("w_tonight", "До ночи / утра", (mc, p) -> untilChange(mc.world.getTimeOfDay()));
        add("w_moon", "Фаза луны", (mc, p) -> "Луна: фаза " + (mc.world.getMoonPhase() + 1) + "/8");
        add("w_weather", "Погода сейчас", (mc, p) -> mc.world.isThundering() ? "Гроза" : mc.world.isRaining() ? "Дождь" : "Ясно");
        add("w_date", "Дата", (mc, p) -> LocalDate.now().format(DATE));
        add("w_online", "Игроков онлайн", (mc, p) -> "Онлайн: " + (mc.getNetworkHandler() == null ? 0 : mc.getNetworkHandler().getPlayerList().size()));
        add("w_server", "Адрес сервера", (mc, p) -> Config.STREAMER.enabled ? "Сервер скрыт" : mc.getCurrentServerEntry() == null ? "Одиночная игра" : mc.getCurrentServerEntry().address);
        add("w_ram", "Память", (mc, p) -> memory());
        add("w_health", "Здоровье числом", (mc, p) -> String.format("HP %.1f / %.0f", p.getHealth(), p.getMaxHealth()));
        add("w_absorb", "Поглощение", (mc, p) -> String.format("Поглощение %.1f", p.getAbsorptionAmount()));
        add("w_armorpts", "Очки брони", (mc, p) -> "Защита " + p.getArmor());
        add("w_air", "Воздух", (mc, p) -> "Воздух " + Math.max(0, p.getAir() / 20) + " с");
        add("w_xp", "Опыт", (mc, p) -> "Уровень " + p.experienceLevel + " (" + (int) (p.experienceProgress * 100) + "%)");
        add("w_fall", "Высота падения", (mc, p) -> String.format("Падение %.1f", p.fallDistance));
        add("w_slots", "Свободные слоты", (mc, p) -> "Свободно слотов: " + freeSlots(p));
        add("w_arrows", "Стрелы", (mc, p) -> "Стрелы: " + count(p, Items.ARROW));
        add("w_pearls", "Жемчуг", (mc, p) -> "Жемчуг: " + count(p, Items.ENDER_PEARL));
        add("w_blocks", "Стак в руке всего", (mc, p) -> p.getMainHandStack().isEmpty() ? "Рука пуста" : "Всего: " + count(p, p.getMainHandStack().getItem()));
        add("w_food", "Еда в инвентаре", (mc, p) -> "Золотые морковки: " + count(p, Items.GOLDEN_CARROT));
        add("w_fireworks", "Фейерверки", (mc, p) -> "Фейерверки: " + count(p, Items.FIREWORK_ROCKET));
        add("w_walked", "Пройдено за сессию", (mc, p) -> String.format("Пройдено %.0f бл.", Stats.walked));
        add("w_topspeed", "Рекорд скорости", (mc, p) -> String.format("Макс. %.1f бл/с", Stats.topSpeed));
        add("w_jumps", "Счётчик прыжков", (mc, p) -> "Прыжки: " + Stats.jumps);
        add("w_deaths", "Смерти за сессию", (mc, p) -> "Смерти: " + Stats.deaths);
        add("w_damage", "Получено урона", (mc, p) -> String.format("Урон получен %.0f", Stats.damage));
        add("w_avgfps", "Средний FPS", (mc, p) -> "Средний FPS " + Stats.averageFps());
        add("w_minfps", "Минимальный FPS", (mc, p) -> "Мин. FPS " + Stats.minFps());
        add("w_window", "Разрешение окна", (mc, p) -> mc.getWindow().getFramebufferWidth() + "x" + mc.getWindow().getFramebufferHeight());
    }

    private static void add(String id, String name, BiFunction<MinecraftClient, ClientPlayerEntity, String> text) {
        ALL.add(new Widget(Config.widget(id, name), text));
    }

    /** Вызывается до загрузки конфига, чтобы виджеты успели зарегистрироваться. */
    public static void init() {}

    private static String portal(MinecraftClient mc, ClientPlayerEntity p) {
        boolean nether = mc.world.getRegistryKey().getValue().getPath().equals("the_nether");
        double k = nether ? 8 : 0.125;
        return (nether ? "Верхний мир " : "Незер ") + (int) (p.getX() * k) + " " + (int) (p.getZ() * k);
    }

    private static String worldClock(long time) {
        long t = (time + 6000) % 24000;
        return String.format("Игровое %02d:%02d", t / 1000, t % 1000 * 60 / 1000);
    }

    private static String untilChange(long time) {
        long t = time % 24000;
        boolean day = t < 13000;
        long seconds = (day ? 13000 - t : 24000 - t) / 20;
        return String.format("%s %d:%02d", day ? "До ночи" : "До утра", seconds / 60, seconds % 60);
    }

    private static String memory() {
        Runtime rt = Runtime.getRuntime();
        return "RAM " + (rt.totalMemory() - rt.freeMemory()) / 1048576 + " / " + rt.maxMemory() / 1048576 + " MB";
    }

    private static int count(ClientPlayerEntity p, Item item) {
        int total = 0;
        for (int i = 0; i < p.getInventory().size(); i++) {
            if (p.getInventory().getStack(i).isOf(item)) total += p.getInventory().getStack(i).getCount();
        }
        return total;
    }

    private static int freeSlots(ClientPlayerEntity p) {
        int free = 0;
        for (int i = 0; i < 36; i++) if (p.getInventory().getStack(i).isEmpty()) free++;
        return free;
    }
}
