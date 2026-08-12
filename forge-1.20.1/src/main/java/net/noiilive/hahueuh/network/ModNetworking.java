package net.noiilive.hahueuh.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.noiilive.hahueuh.HahUeuh;

public final class ModNetworking {
    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(HahUeuh.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    private static int packetId = 0;

    public static void register() {
        CHANNEL.registerMessage(packetId++,
                SpiritBindMenuPacket.class,
                SpiritBindMenuPacket::encode,
                SpiritBindMenuPacket::new,
                SpiritBindMenuPacket::handle);

        CHANNEL.registerMessage(packetId++,
                SpiritCommuneOpenPacket.class,
                SpiritCommuneOpenPacket::encode,
                SpiritCommuneOpenPacket::new,
                SpiritCommuneOpenPacket::handle);

        CHANNEL.registerMessage(packetId++,
                SpiritOfferPacket.class,
                SpiritOfferPacket::encode,
                SpiritOfferPacket::new,
                SpiritOfferPacket::handle);

        CHANNEL.registerMessage(packetId++,
                SpiritOfferReplyPacket.class,
                SpiritOfferReplyPacket::encode,
                SpiritOfferReplyPacket::new,
                SpiritOfferReplyPacket::handle);

        CHANNEL.registerMessage(packetId++,
                SwiftRunningPeakPacket.class,
                SwiftRunningPeakPacket::encode,
                SwiftRunningPeakPacket::new,
                SwiftRunningPeakPacket::handle);

        CHANNEL.registerMessage(packetId++,
                SwiftRunningClimbPacket.class,
                SwiftRunningClimbPacket::encode,
                SwiftRunningClimbPacket::new,
                SwiftRunningClimbPacket::handle);

        CHANNEL.registerMessage(packetId++,
                SwiftRunningClimbStatePacket.class,
                SwiftRunningClimbStatePacket::encode,
                SwiftRunningClimbStatePacket::new,
                SwiftRunningClimbStatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                RevitalizePacket.class,
                RevitalizePacket::encode,
                RevitalizePacket::new,
                RevitalizePacket::handle);

        CHANNEL.registerMessage(packetId++,
                TempStatsPacket.class,
                TempStatsPacket::encode,
                TempStatsPacket::new,
                TempStatsPacket::handle);

        CHANNEL.registerMessage(packetId++,
                PhoenixRevivePacket.class,
                PhoenixRevivePacket::encode,
                PhoenixRevivePacket::new,
                PhoenixRevivePacket::handle);

        CHANNEL.registerMessage(packetId++,
                PhoenixReviveOpenPacket.class,
                PhoenixReviveOpenPacket::encode,
                PhoenixReviveOpenPacket::new,
                PhoenixReviveOpenPacket::handle);

        CHANNEL.registerMessage(packetId++,
                ImpartKnowledgePacket.class,
                ImpartKnowledgePacket::encode,
                ImpartKnowledgePacket::new,
                ImpartKnowledgePacket::handle);

        CHANNEL.registerMessage(packetId++,
                TutoringPacket.class,
                TutoringPacket::encode,
                TutoringPacket::new,
                TutoringPacket::handle);

        CHANNEL.registerMessage(packetId++,
                AirDashPacket.class,
                AirDashPacket::encode,
                AirDashPacket::new,
                AirDashPacket::handle);

        CHANNEL.registerMessage(packetId++,
                JudgePacket.class,
                JudgePacket::encode,
                JudgePacket::new,
                JudgePacket::handle);

        CHANNEL.registerMessage(packetId++,
                UsurpPacket.class,
                UsurpPacket::encode,
                UsurpPacket::new,
                UsurpPacket::handle);

        CHANNEL.registerMessage(packetId++,
                CloseWoundPacket.class,
                CloseWoundPacket::encode,
                CloseWoundPacket::new,
                CloseWoundPacket::handle);

        CHANNEL.registerMessage(packetId++,
                OpenWoundPacket.class,
                OpenWoundPacket::encode,
                OpenWoundPacket::new,
                OpenWoundPacket::handle);

        CHANNEL.registerMessage(packetId++,
                TelepathySendPacket.class,
                TelepathySendPacket::encode,
                TelepathySendPacket::new,
                TelepathySendPacket::handle);

        CHANNEL.registerMessage(packetId++,
                TemporaryContractOpenPacket.class,
                TemporaryContractOpenPacket::encode,
                TemporaryContractOpenPacket::new,
                TemporaryContractOpenPacket::handle);

        CHANNEL.registerMessage(packetId++,
                OdLagnaOpenPacket.class,
                OdLagnaOpenPacket::encode,
                OdLagnaOpenPacket::new,
                OdLagnaOpenPacket::handle);

        CHANNEL.registerMessage(packetId++,
                OdLagnaListPacket.class,
                OdLagnaListPacket::encode,
                OdLagnaListPacket::new,
                OdLagnaListPacket::handle);

        CHANNEL.registerMessage(packetId++,
                OdLagnaChoosePacket.class,
                OdLagnaChoosePacket::encode,
                OdLagnaChoosePacket::new,
                OdLagnaChoosePacket::handle);

        CHANNEL.registerMessage(packetId++,
                ProtectionManageOpenPacket.class,
                ProtectionManageOpenPacket::encode,
                ProtectionManageOpenPacket::new,
                ProtectionManageOpenPacket::handle);

        CHANNEL.registerMessage(packetId++,
                ProtectionManageListPacket.class,
                ProtectionManageListPacket::encode,
                ProtectionManageListPacket::new,
                ProtectionManageListPacket::handle);

        CHANNEL.registerMessage(packetId++,
                ProtectionManageTogglePacket.class,
                ProtectionManageTogglePacket::encode,
                ProtectionManageTogglePacket::new,
                ProtectionManageTogglePacket::handle);

        CHANNEL.registerMessage(packetId++,
                SpiritManageOpenPacket.class,
                SpiritManageOpenPacket::encode,
                SpiritManageOpenPacket::new,
                SpiritManageOpenPacket::handle);

        CHANNEL.registerMessage(packetId++,
                SpiritManageListPacket.class,
                SpiritManageListPacket::encode,
                SpiritManageListPacket::new,
                SpiritManageListPacket::handle);

        CHANNEL.registerMessage(packetId++,
                SpiritManageRenamePacket.class,
                SpiritManageRenamePacket::encode,
                SpiritManageRenamePacket::new,
                SpiritManageRenamePacket::handle);

        CHANNEL.registerMessage(packetId++,
                SpiritManageSeverPacket.class,
                SpiritManageSeverPacket::encode,
                SpiritManageSeverPacket::new,
                SpiritManageSeverPacket::handle);

        CHANNEL.registerMessage(packetId++,
                SpiritManageTogglePacket.class,
                SpiritManageTogglePacket::encode,
                SpiritManageTogglePacket::new,
                SpiritManageTogglePacket::handle);

        CHANNEL.registerMessage(packetId++,
                SpiritBindOpenPacket.class,
                SpiritBindOpenPacket::encode,
                SpiritBindOpenPacket::new,
                SpiritBindOpenPacket::handle);

        CHANNEL.registerMessage(packetId++,
                SpiritBindChoicePacket.class,
                SpiritBindChoicePacket::encode,
                SpiritBindChoicePacket::new,
                SpiritBindChoicePacket::handle);

        CHANNEL.registerMessage(packetId++,
                ReturnByDeathActivatePacket.class,
                ReturnByDeathActivatePacket::encode,
                ReturnByDeathActivatePacket::new,
                ReturnByDeathActivatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                DeathFadePacket.class,
                DeathFadePacket::encode,
                DeathFadePacket::new,
                DeathFadePacket::handle);

        CHANNEL.registerMessage(packetId++,
                PlayerAuthoritiesPacket.class,
                PlayerAuthoritiesPacket::encode,
                PlayerAuthoritiesPacket::new,
                PlayerAuthoritiesPacket::handle);

        CHANNEL.registerMessage(packetId++,
                AbilitySlotsSyncPacket.class,
                AbilitySlotsSyncPacket::encode,
                AbilitySlotsSyncPacket::new,
                AbilitySlotsSyncPacket::handle);

        CHANNEL.registerMessage(packetId++,
                AbilitySlotsUpdatePacket.class,
                AbilitySlotsUpdatePacket::encode,
                AbilitySlotsUpdatePacket::new,
                AbilitySlotsUpdatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                AbilityCooldownPacket.class,
                AbilityCooldownPacket::encode,
                AbilityCooldownPacket::new,
                AbilityCooldownPacket::handle);

        CHANNEL.registerMessage(packetId++,
                ActivateAuthorityPacket.class,
                ActivateAuthorityPacket::encode,
                ActivateAuthorityPacket::new,
                ActivateAuthorityPacket::handle);

        CHANNEL.registerMessage(packetId++,
                DomainStatePacket.class,
                DomainStatePacket::encode,
                DomainStatePacket::new,
                DomainStatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                PlayerDataSyncPacket.class,
                PlayerDataSyncPacket::encode,
                PlayerDataSyncPacket::new,
                PlayerDataSyncPacket::handle);

        CHANNEL.registerMessage(packetId++,
                ManaChargePacket.class,
                ManaChargePacket::encode,
                ManaChargePacket::new,
                ManaChargePacket::handle);

        CHANNEL.registerMessage(packetId++,
                CastSpellPacket.class,
                CastSpellPacket::encode,
                CastSpellPacket::new,
                CastSpellPacket::handle);

        CHANNEL.registerMessage(packetId++,
                FingerHighlightPacket.class,
                FingerHighlightPacket::encode,
                FingerHighlightPacket::new,
                FingerHighlightPacket::handle);

        CHANNEL.registerMessage(packetId++,
                FingerGrantPacket.class,
                FingerGrantPacket::encode,
                FingerGrantPacket::new,
                FingerGrantPacket::handle);

        CHANNEL.registerMessage(packetId++,
                UnseenHandPacket.class,
                UnseenHandPacket::encode,
                UnseenHandPacket::new,
                UnseenHandPacket::handle);

        CHANNEL.registerMessage(packetId++,
                UnseenHandSyncPacket.class,
                UnseenHandSyncPacket::encode,
                UnseenHandSyncPacket::new,
                UnseenHandSyncPacket::handle);

        CHANNEL.registerMessage(packetId++,
                UnseenHandGrabSyncPacket.class,
                UnseenHandGrabSyncPacket::encode,
                UnseenHandGrabSyncPacket::new,
                UnseenHandGrabSyncPacket::handle);

        CHANNEL.registerMessage(packetId++,
                AllyDataPacket.class,
                AllyDataPacket::encode,
                AllyDataPacket::new,
                AllyDataPacket::handle);

        CHANNEL.registerMessage(packetId++,
                AllyTrackerActivatePacket.class,
                AllyTrackerActivatePacket::encode,
                AllyTrackerActivatePacket::new,
                AllyTrackerActivatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                AllyTrackerRefreshPacket.class,
                AllyTrackerRefreshPacket::encode,
                AllyTrackerRefreshPacket::new,
                AllyTrackerRefreshPacket::handle);

        CHANNEL.registerMessage(packetId++,
                AllyBurdenUpdatePacket.class,
                AllyBurdenUpdatePacket::encode,
                AllyBurdenUpdatePacket::new,
                AllyBurdenUpdatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                BaseShiftStatePacket.class,
                BaseShiftStatePacket::encode,
                BaseShiftStatePacket::new,
                BaseShiftStatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                BaseShiftTogglePacket.class,
                BaseShiftTogglePacket::encode,
                BaseShiftTogglePacket::new,
                BaseShiftTogglePacket::handle);

        CHANNEL.registerMessage(packetId++,
                SecondShiftStatePacket.class,
                SecondShiftStatePacket::encode,
                SecondShiftStatePacket::new,
                SecondShiftStatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                SecondShiftTogglePacket.class,
                SecondShiftTogglePacket::encode,
                SecondShiftTogglePacket::new,
                SecondShiftTogglePacket::handle);

        CHANNEL.registerMessage(packetId++,
                GreedStatePacket.class,
                GreedStatePacket::encode,
                GreedStatePacket::new,
                GreedStatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                LionsHeartStatePacket.class,
                LionsHeartStatePacket::encode,
                LionsHeartStatePacket::new,
                LionsHeartStatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                LionsHeartTogglePacket.class,
                LionsHeartTogglePacket::encode,
                LionsHeartTogglePacket::new,
                LionsHeartTogglePacket::handle);

        CHANNEL.registerMessage(packetId++,
                LittleKingHighlightPacket.class,
                LittleKingHighlightPacket::encode,
                LittleKingHighlightPacket::new,
                LittleKingHighlightPacket::handle);

        CHANNEL.registerMessage(packetId++,
                MaterialPhaseStatePacket.class,
                MaterialPhaseStatePacket::encode,
                MaterialPhaseStatePacket::new,
                MaterialPhaseStatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                MaterialPhaseTogglePacket.class,
                MaterialPhaseTogglePacket::encode,
                MaterialPhaseTogglePacket::new,
                MaterialPhaseTogglePacket::handle);

        CHANNEL.registerMessage(packetId++,
                ObjectFreezeActivatePacket.class,
                ObjectFreezeActivatePacket::encode,
                ObjectFreezeActivatePacket::new,
                ObjectFreezeActivatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                LittleKingImplantPacket.class,
                LittleKingImplantPacket::encode,
                LittleKingImplantPacket::new,
                LittleKingImplantPacket::handle);

        CHANNEL.registerMessage(packetId++,
                AttackStrengthSyncPacket.class,
                AttackStrengthSyncPacket::encode,
                AttackStrengthSyncPacket::new,
                AttackStrengthSyncPacket::handle);

        CHANNEL.registerMessage(packetId++,
                BookOfWisdomTogglePacket.class,
                BookOfWisdomTogglePacket::encode,
                BookOfWisdomTogglePacket::new,
                BookOfWisdomTogglePacket::handle);

        CHANNEL.registerMessage(packetId++,
                MentalOverloadActivatePacket.class,
                MentalOverloadActivatePacket::encode,
                MentalOverloadActivatePacket::new,
                MentalOverloadActivatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                VisionOfDangerStatePacket.class,
                VisionOfDangerStatePacket::encode,
                VisionOfDangerStatePacket::new,
                VisionOfDangerStatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                VisionOfDangerHighlightPacket.class,
                VisionOfDangerHighlightPacket::encode,
                VisionOfDangerHighlightPacket::new,
                VisionOfDangerHighlightPacket::handle);

        CHANNEL.registerMessage(packetId++,
                SwordSaintGlowPacket.class,
                SwordSaintGlowPacket::encode,
                SwordSaintGlowPacket::new,
                SwordSaintGlowPacket::handle);

        CHANNEL.registerMessage(packetId++,
                VisionOfDangerTogglePacket.class,
                VisionOfDangerTogglePacket::encode,
                VisionOfDangerTogglePacket::new,
                VisionOfDangerTogglePacket::handle);

        CHANNEL.registerMessage(packetId++,
                VisionOfLifeStatePacket.class,
                VisionOfLifeStatePacket::encode,
                VisionOfLifeStatePacket::new,
                VisionOfLifeStatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                VisionOfLifeGlowPacket.class,
                VisionOfLifeGlowPacket::encode,
                VisionOfLifeGlowPacket::new,
                VisionOfLifeGlowPacket::handle);

        CHANNEL.registerMessage(packetId++,
                VisionOfLifeTogglePacket.class,
                VisionOfLifeTogglePacket::encode,
                VisionOfLifeTogglePacket::new,
                VisionOfLifeTogglePacket::handle);

        CHANNEL.registerMessage(packetId++,
                FootprintSyncPacket.class,
                FootprintSyncPacket::encode,
                FootprintSyncPacket::new,
                FootprintSyncPacket::handle);

        CHANNEL.registerMessage(packetId++,
                VisionInfoQueryPacket.class,
                VisionInfoQueryPacket::encode,
                VisionInfoQueryPacket::new,
                VisionInfoQueryPacket::handle);

        CHANNEL.registerMessage(packetId++,
                VisionInfoResultPacket.class,
                VisionInfoResultPacket::encode,
                VisionInfoResultPacket::new,
                VisionInfoResultPacket::handle);

        CHANNEL.registerMessage(packetId++,
                OpenBookOfWisdomBindPacket.class,
                OpenBookOfWisdomBindPacket::encode,
                OpenBookOfWisdomBindPacket::new,
                OpenBookOfWisdomBindPacket::handle);

        CHANNEL.registerMessage(packetId++,
                ActivateBookOfWisdomVisionPacket.class,
                ActivateBookOfWisdomVisionPacket::encode,
                ActivateBookOfWisdomVisionPacket::new,
                ActivateBookOfWisdomVisionPacket::handle);

        CHANNEL.registerMessage(packetId++,
                BindVisionAbilityPacket.class,
                BindVisionAbilityPacket::encode,
                BindVisionAbilityPacket::new,
                BindVisionAbilityPacket::handle);

        CHANNEL.registerMessage(packetId++,
                OpenEfficientEnchantingPacket.class,
                OpenEfficientEnchantingPacket::encode,
                OpenEfficientEnchantingPacket::new,
                OpenEfficientEnchantingPacket::handle);

        CHANNEL.registerMessage(packetId++,
                EfficientEnchantSelectPacket.class,
                EfficientEnchantSelectPacket::encode,
                EfficientEnchantSelectPacket::new,
                EfficientEnchantSelectPacket::handle);

        CHANNEL.registerMessage(packetId++,
                EfficientEnchantOptionsPacket.class,
                EfficientEnchantOptionsPacket::encode,
                EfficientEnchantOptionsPacket::new,
                EfficientEnchantOptionsPacket::handle);

        CHANNEL.registerMessage(packetId++,
                BackToEnchantingPacket.class,
                BackToEnchantingPacket::encode,
                BackToEnchantingPacket::new,
                BackToEnchantingPacket::handle);

        CHANNEL.registerMessage(packetId++,
                SlothStatePacket.class,
                SlothStatePacket::encode,
                SlothStatePacket::new,
                SlothStatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                AlShamakActivatePacket.class,
                AlShamakActivatePacket::encode,
                AlShamakActivatePacket::new,
                AlShamakActivatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                StoreSpellPacket.class,
                StoreSpellPacket::encode,
                StoreSpellPacket::new,
                StoreSpellPacket::handle);

        CHANNEL.registerMessage(packetId++,
                UlMinyaActivatePacket.class,
                UlMinyaActivatePacket::encode,
                UlMinyaActivatePacket::new,
                UlMinyaActivatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                MurakActivatePacket.class,
                MurakActivatePacket::encode,
                MurakActivatePacket::new,
                MurakActivatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                MurakFlightTogglePacket.class,
                MurakFlightTogglePacket::encode,
                MurakFlightTogglePacket::new,
                MurakFlightTogglePacket::handle);

        CHANNEL.registerMessage(packetId++,
                MurakStatePacket.class,
                MurakStatePacket::encode,
                MurakStatePacket::new,
                MurakStatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                VitaActivatePacket.class,
                VitaActivatePacket::encode,
                VitaActivatePacket::new,
                VitaActivatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                ElVitaActivatePacket.class,
                ElVitaActivatePacket::encode,
                ElVitaActivatePacket::new,
                ElVitaActivatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                TeleportCastPacket.class,
                TeleportCastPacket::encode,
                TeleportCastPacket::new,
                TeleportCastPacket::handle);

        CHANNEL.registerMessage(packetId++,
                DoorCrossingActivatePacket.class,
                DoorCrossingActivatePacket::encode,
                DoorCrossingActivatePacket::new,
                DoorCrossingActivatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                EmmActivatePacket.class,
                EmmActivatePacket::encode,
                EmmActivatePacket::new,
                EmmActivatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                EmtActivatePacket.class,
                EmtActivatePacket::encode,
                EmtActivatePacket::new,
                EmtActivatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                EmtStatePacket.class,
                EmtStatePacket::encode,
                EmtStatePacket::new,
                EmtStatePacket::handle);

        CHANNEL.registerMessage(packetId++,
                ConfigSyncPacket.class,
                ConfigSyncPacket::encode,
                ConfigSyncPacket::new,
                ConfigSyncPacket::handle);

        CHANNEL.registerMessage(packetId++,
                MorningstarSwingPacket.class,
                MorningstarSwingPacket::encode,
                MorningstarSwingPacket::new,
                MorningstarSwingPacket::handle);

        CHANNEL.registerMessage(packetId++,
                MorningstarSwingSyncPacket.class,
                MorningstarSwingSyncPacket::encode,
                MorningstarSwingSyncPacket::new,
                MorningstarSwingSyncPacket::handle);

        CHANNEL.registerMessage(packetId++,
                GuiltywhipCrackPacket.class,
                GuiltywhipCrackPacket::encode,
                GuiltywhipCrackPacket::new,
                GuiltywhipCrackPacket::handle);

        CHANNEL.registerMessage(packetId++,
                GuiltywhipCrackSyncPacket.class,
                GuiltywhipCrackSyncPacket::encode,
                GuiltywhipCrackSyncPacket::new,
                GuiltywhipCrackSyncPacket::handle);

        CHANNEL.registerMessage(packetId++,
                GuiltywhipGrapplePacket.class,
                GuiltywhipGrapplePacket::encode,
                GuiltywhipGrapplePacket::new,
                GuiltywhipGrapplePacket::handle);

        CHANNEL.registerMessage(packetId++,
                GuiltywhipGrappleSyncPacket.class,
                GuiltywhipGrappleSyncPacket::encode,
                GuiltywhipGrappleSyncPacket::new,
                GuiltywhipGrappleSyncPacket::handle);

        CHANNEL.registerMessage(packetId++,
                VisionOfLifeManaPacket.class,
                VisionOfLifeManaPacket::encode,
                VisionOfLifeManaPacket::new,
                VisionOfLifeManaPacket::handle);

        CHANNEL.registerMessage(packetId++,
                MorningstarHeadPacket.class,
                MorningstarHeadPacket::encode,
                MorningstarHeadPacket::new,
                MorningstarHeadPacket::handle);
    }

    public static void sendToAll(Object packet) {
        CHANNEL.send(net.minecraftforge.network.PacketDistributor.ALL.noArg(), packet);
    }

    public static void sendToPlayer(net.minecraft.server.level.ServerPlayer player, Object packet) {
        CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), packet);
    }

    private ModNetworking() {}
}
