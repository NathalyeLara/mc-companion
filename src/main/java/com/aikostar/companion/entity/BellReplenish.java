package com.aikostar.companion.entity;

import com.aikostar.companion.Companion;
import com.aikostar.companion.bind.JesterBind;
import com.aikostar.companion.registry.ModEntities;
import com.aikostar.companion.registry.ModItems;
import com.aikostar.companion.registry.ModSounds;
import com.aikostar.companion.speech.LocalSpeech;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Garante que um dono ja vinculado nunca fica sem Small Bell — o guizo nao tem receita, entao
 * perde-lo na lava, no void ou por descuido seria perde-lo para sempre.
 *
 * <p>A varredura e do inventario do dono, nao do NBT do Jester: e mais simples e e exatamente o
 * que a task pede — "algum guizo no inventario", contando a offhand, sem se importar com qual dos
 * dois trouxe. {@link net.minecraft.world.entity.player.Inventory#contains(net.minecraft.world.item.ItemStack)}
 * ja cobre os slots principais e a offhand numa unica chamada.
 *
 * <p>Roda de tres jeitos: no login e no respawn, para a reposicao ser imediata nos dois momentos
 * em que o dono mais provavelmente acabou de notar a falta; e numa varredura periodica, para
 * cobrir o caso comum — jogar o guizo fora ou perde-lo em qualquer outro instante do jogo.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BellReplenish {
    /**
     * De quantos em quantos ticks a varredura periodica roda. Cinco segundos — "de poucos em
     * poucos segundos", nao a cada tick, porque isto e uma varredura de inventario e nao algo que
     * precise de resposta no mesmo tick.
     */
    private static final int SCAN_INTERVAL = 100;

    /**
     * Quanto tempo depois de entregar um guizo o mesmo dono fica de fora de uma nova entrega.
     *
     * <p>Sem isto, um guizo jogado no chao com o inventario cheio ainda conta como "sem guizo" ate
     * ser recolhido, e a proxima varredura entregaria um segundo antes do primeiro ser pego —
     * exatamente os "dois guizos seguidos" que a task probe contra.
     */
    private static final int COOLDOWN_TICKS = 100;

    /**
     * A que distancia do dono o Jester ainda conta como "por perto" para a entrega acontecer.
     *
     * <p>O teleporte automatico (task 03) mantem ele sempre dentro disso na pratica; a distancia
     * aqui so existe para nao entregar um guizo do nada com o Jester a milhares de blocos ou ainda
     * a caminho depois de um teleporte de dimensao.
     */
    private static final double NEARBY_RADIUS = 24.0D;

    /**
     * A que distancia do dono um guizo largado no chao ainda conta como "ele tem um".
     *
     * <p>Sem isto, o dono de inventario cheio entra num ciclo: a entrega nao cabe e cai no chao, o
     * inventario continua sem guizo, e a varredura seguinte entrega outro — guizos infinitos aos
     * pes dele. Um guizo a poucos blocos nao esta perdido, esta esperando espaco.
     */
    private static final double DROPPED_RADIUS = 12.0D;

    private static final String POOL_BELL = "jester_bell";

    private static int ticks;

    /** Ultimo tick em que cada dono recebeu um guizo, para o cooldown. */
    private static final Map<UUID, Long> lastDelivery = new HashMap<>();

    private BellReplenish() {
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (++ticks < SCAN_INTERVAL) {
            return;
        }
        ticks = 0;

        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            checkAndDeliver(player);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            checkAndDeliver(player);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            checkAndDeliver(player);
        }
    }

    /**
     * Esquece tudo ao fechar o mundo. O cooldown guarda o {@code gameTime} do mundo da entrega, e
     * no singleplayer o UUID do jogador e o mesmo em todo mundo: sem isto, abrir um mundo com menos
     * tempo de jogo que o anterior deixaria a conta negativa e o guizo nunca seria reposto ali.
     */
    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        lastDelivery.clear();
        ticks = 0;
    }

    /** Entrega um guizo a {@code owner} se, e so se, tudo pedir por isso agora. */
    private static void checkAndDeliver(ServerPlayer owner) {
        if (!JesterBind.isBound(owner)) {
            return;
        }
        // O primeiro guizo da vida e da invocacao, e ele chega junto com a fala que o explica. O
        // vinculo e feito dez segundos antes dessa entrega, e a pendencia cobre exatamente essa
        // janela — incluindo o login de quem deslogou no meio dela, onde esta reposicao correria
        // primeiro. Sem isto, o dono receberia um guizo mudo aqui e o da cena depois: dois guizos.
        if (JesterBind.isSummonPending(owner)) {
            return;
        }
        if (!(owner.level() instanceof ServerLevel level)) {
            return;
        }
        if (owner.getInventory().contains(new ItemStack(ModItems.SMALL_BELL.get()))) {
            return;
        }
        if (hasDroppedBellNearby(level, owner)) {
            return;
        }

        Long deliveredAt = lastDelivery.get(owner.getUUID());
        if (deliveredAt != null && level.getGameTime() - deliveredAt < COOLDOWN_TICKS) {
            return;
        }

        CompanionEntity jester = nearbyJester(level, owner);
        // Longe demais, em outra dimensao, ainda se recompondo, ou o dono nunca invocou nenhum: em
        // todos esses casos a proxima varredura tenta de novo, sem pressa.
        if (jester == null || jester.isRecovering()) {
            return;
        }

        deliver(level, owner, jester);
        lastDelivery.put(owner.getUUID(), level.getGameTime());
    }

    /** O Jester do dono, se estiver perto o bastante para a cena fazer sentido. */
    @Nullable
    private static CompanionEntity nearbyJester(ServerLevel level, ServerPlayer owner) {
        AABB area = owner.getBoundingBox().inflate(NEARBY_RADIUS);
        return level.getEntities(ModEntities.COMPANION.get(), area,
                        companion -> owner.getUUID().equals(companion.getOwnerUUID()))
                .stream()
                .findFirst()
                .orElse(null);
    }

    /** Se ha um Small Bell largado no chao perto do dono, so esperando ser recolhido. */
    private static boolean hasDroppedBellNearby(ServerLevel level, ServerPlayer owner) {
        AABB area = owner.getBoundingBox().inflate(DROPPED_RADIUS);
        return !level.getEntitiesOfClass(ItemEntity.class, area,
                item -> item.isAlive() && item.getItem().is(ModItems.SMALL_BELL.get())).isEmpty();
    }

    /** A cena: uma fala dele, o sino, e o guizo indo para o inventario — ou caindo aos pes do dono. */
    private static void deliver(ServerLevel level, ServerPlayer owner, CompanionEntity jester) {
        ItemStack bell = new ItemStack(ModItems.SMALL_BELL.get());
        if (!owner.getInventory().add(bell)) {
            owner.drop(bell, false);
        }

        level.playSound(null, jester.getX(), jester.getY(), jester.getZ(),
                ModSounds.BELL.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
        LocalSpeech.speak(jester, POOL_BELL);
    }
}
