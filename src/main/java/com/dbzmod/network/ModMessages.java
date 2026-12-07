package com.dbzmod.network;

import com.dbzmod.DBZMod;
import com.dbzmod.network.packet.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModMessages {
    private static SimpleChannel INSTANCE;
    private static int packetId = 0;

    private static int id() {
        return packetId++;
    }

    public static void register() {
        SimpleChannel net = NetworkRegistry.ChannelBuilder
                .named(new ResourceLocation(DBZMod.MOD_ID, "messages"))
                .networkProtocolVersion(() -> "1.0")
                .clientAcceptedVersions(s -> true)
                .serverAcceptedVersions(s -> true)
                .simpleChannel();

        INSTANCE = net;

        net.messageBuilder(SyncStatsS2CPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(SyncStatsS2CPacket::new)
                .encoder(SyncStatsS2CPacket::toBytes)
                .consumerMainThread(SyncStatsS2CPacket::handle)
                .add();

        net.messageBuilder(ChargeKiC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(ChargeKiC2SPacket::new)
                .encoder(ChargeKiC2SPacket::toBytes)
                .consumerMainThread(ChargeKiC2SPacket::handle)
                .add();

        net.messageBuilder(TransformC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(TransformC2SPacket::new)
                .encoder(TransformC2SPacket::toBytes)
                .consumerMainThread(TransformC2SPacket::handle)
                .add();

        net.messageBuilder(UpgradeStatC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(UpgradeStatC2SPacket::new)
                .encoder(UpgradeStatC2SPacket::toBytes)
                .consumerMainThread(UpgradeStatC2SPacket::handle)
                .add();

        net.messageBuilder(SelectRaceC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(SelectRaceC2SPacket::new)
                .encoder(SelectRaceC2SPacket::toBytes)
                .consumerMainThread(SelectRaceC2SPacket::handle)
                .add();

        net.messageBuilder(CastAbilityC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(CastAbilityC2SPacket::new)
                .encoder(CastAbilityC2SPacket::toBytes)
                .consumerMainThread(CastAbilityC2SPacket::handle)
                .add();

        net.messageBuilder(ClaimQuestC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(ClaimQuestC2SPacket::new)
                .encoder(ClaimQuestC2SPacket::toBytes)
                .consumerMainThread(ClaimQuestC2SPacket::handle)
                .add();

        net.messageBuilder(SelectAppearanceC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(SelectAppearanceC2SPacket::new)
                .encoder(SelectAppearanceC2SPacket::toBytes)
                .consumerMainThread(SelectAppearanceC2SPacket::handle)
                .add();

        net.messageBuilder(ToggleFlightC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(ToggleFlightC2SPacket::new)
                .encoder(ToggleFlightC2SPacket::toBytes)
                .consumerMainThread(ToggleFlightC2SPacket::handle)
                .add();
    }

    public static <MSG> void sendToServer(MSG message) {
        INSTANCE.sendToServer(message);
    }

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer player) {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
    }
}
