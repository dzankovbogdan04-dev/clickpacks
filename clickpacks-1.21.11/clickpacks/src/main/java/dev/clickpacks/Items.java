package dev.clickpacks;

import java.util.*;

/** Что можно перерисовать: название -> путь текстуры в assets/minecraft/textures */
public class Items {
    public record Entry(String name, String tex) {}
    public static final String[] TABS = {"Оружие", "Броня", "Расходники"};
    public static final List<List<Entry>> ALL = List.of(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());

    private static void add(int tab, String name, String tex) { ALL.get(tab).add(new Entry(name, tex)); }

    static {
        add(0, "Меч", "item/netherite_sword");
        add(0, "Булава", "item/mace");
        add(0, "Топор", "item/netherite_axe");
        add(0, "Кирка", "item/netherite_pickaxe");
        add(0, "Арбалет", "item/crossbow_standby");
        add(0, "Трезубец", "item/trident");

        for (String[] m : new String[][]{{"netherite", "Незер."}, {"diamond", "Алмаз."}}) {
            add(1, m[1] + " шлем", "item/" + m[0] + "_helmet");
            add(1, m[1] + " нагруд.", "item/" + m[0] + "_chestplate");
            add(1, m[1] + " поножи", "item/" + m[0] + "_leggings");
            add(1, m[1] + " ботинки", "item/" + m[0] + "_boots");
            add(1, m[1] + " тело", "entity/equipment/humanoid/" + m[0]);
            add(1, m[1] + " ноги", "entity/equipment/humanoid_leggings/" + m[0]);
        }

        add(2, "Чар. яблоко", "item/cp_egapple");
        add(2, "Зол. яблоко", "item/golden_apple");
        add(2, "Зол. морковь", "item/golden_carrot");
        add(2, "Перл", "item/ender_pearl");
        add(2, "Заряд ветра", "item/wind_charge");
        add(2, "Хорус", "item/chorus_fruit");
        // FunTime: это обычные предметы с другим названием
        add(2, "Трапка", "item/netherite_scrap");
        add(2, "Пласт", "item/dried_kelp");
        add(2, "Явная пыль", "item/sugar");
        add(2, "Дезориент.", "item/ender_eye");
        add(2, "Снежок замор.", "item/snowball");
        add(2, "Божья аура", "item/phantom_membrane");
        add(2, "Огн. смерч", "item/fire_charge");
    }
}
