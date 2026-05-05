package com.craftenterprise.mmo.item;

public final class ItemEnums {

    public enum Rarity {
        NORMAL("<white>Normal</white>"),
        UNIQUE("<yellow>Unique</yellow>"),
        RARE("<light_purple>Rare</light_purple>"),
        LEGENDARY("<aqua>Legendary</aqua>"),
        FABLED("<red>Fabled</red>"),
        MYTHIC("<dark_purple>Mythic</dark_purple>"),
        SET("<green>Set</green>");

        public final String display;
        Rarity(String display) { this.display = display; }
    }

    public enum ItemType {
        WAND("Wand", true),
        SPEAR("Spear", true),
        BOW("Bow", true),
        DAGGER("Dagger", true),
        RELIK("Relik", true),
        HELMET("Helmet", false),
        CHESTPLATE("Chestplate", false),
        LEGGINGS("Leggings", false),
        BOOTS("Boots", false),
        ACCESSORY("Accessory", false);

        public final String display;
        public final boolean isWeapon;
        ItemType(String display, boolean isWeapon) {
            this.display = display;
            this.isWeapon = isWeapon;
        }
    }

    public enum Identification {
        HEALTH_REGEN_RAW("Health Regen", true),
        MANA_REGEN("Mana Regen", true),
        HEALTH_BONUS("Health Bonus", true),
        LIFE_STEAL("Life Steal", true),
        MANA_STEAL("Mana Steal", true),
        XP_BONUS("XP Bonus", false),
        LOOT_BONUS("Loot Bonus", false),
        WALK_SPEED("Walk Speed", false),
        DAMAGE_BONUS("Damage Bonus", false),
        SPELL_DAMAGE("Spell Damage", false),
        THORNS("Thorns", false),
        REFLECTION("Reflection", false);

        public final String display;
        public final boolean isRaw; // true = raw number, false = percentage
        Identification(String display, boolean isRaw) {
            this.display = display;
            this.isRaw = isRaw;
        }
    }
}
