package net.noiilive.hahueuh.client.gui;

import net.noiilive.hahueuh.SpiritSpellAccess;
import net.noiilive.hahueuh.api.Ability;
import net.noiilive.hahueuh.magic.Spell;
import net.noiilive.hahueuh.magic.SpellRegistry;

public final class SkillsScreenSupport {

    private SkillsScreenSupport() {
    }

    public static boolean withinSpiritTier(Ability ability) {
        var player = net.minecraft.client.Minecraft.getInstance().player;
        if (player == null) return true;
        Spell spell = SpellRegistry.get(ability.id()).orElse(null);
        if (spell == null) return true;
        return SpiritSpellAccess.allows(player, spell.school(), spell.totalMana());
    }
}
