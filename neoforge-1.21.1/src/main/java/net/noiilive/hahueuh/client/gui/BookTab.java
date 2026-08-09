package net.noiilive.hahueuh.client.gui;

public enum BookTab {
    INFO("hahueuh.gui.tab.info"),
    DIVINE_PROTECTIONS("hahueuh.gui.skills.divine_protections"),
    MAGIC_SKILLS("hahueuh.gui.skills.magic_skills"),
    SPIRITUAL_ARTS("hahueuh.gui.skills.spiritual_arts"),
    AUTHORITIES("hahueuh.gui.skills.authorities"),
    MISC_SKILLS("hahueuh.gui.skills.misc_skills");

    public final String translationKey;

    BookTab(String translationKey) {
        this.translationKey = translationKey;
    }
}
