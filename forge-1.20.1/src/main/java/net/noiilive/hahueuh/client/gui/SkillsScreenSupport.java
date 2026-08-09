package net.noiilive.hahueuh.client.gui;

import net.noiilive.hahueuh.SpiritSpellAccess;
import net.noiilive.hahueuh.api.Ability;
import net.noiilive.hahueuh.magic.Spell;
import net.noiilive.hahueuh.magic.SpellRegistry;

/** Shared filter so the book lists exactly the spells that will actually cast. */
public final class SkillsScreenSupport {

    private SkillsScreenSupport() {
    }

    public static boolean withinSpiritTier(Ability ability) {
        var player = net.minecraft.client.Minecraft.getInstance().player;
        if (player == null) return true;
        Spell spell = SpellRegistry.get(ability.id()).orElse(null);
        // Non-spell abilities have no mana cost to gate on.
        if (spell == null) return true;
        return SpiritSpellAccess.allows(player, spell.school(), spell.totalMana());
    }
}
