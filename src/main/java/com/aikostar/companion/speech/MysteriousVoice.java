package com.aikostar.companion.speech;

import com.aikostar.companion.Companion;
import com.aikostar.companion.bind.JesterBind;
import com.aikostar.companion.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * A primeira coisa que o mod diz a um jogador novo: tres linhas sem dono, cinco segundos depois de
 * ele entrar, que apontam para a receita da mascara sem nunca nomear um item — e um segundo ato,
 * mais tarde, no instante em que ele volta com os nove itens na mao, dizendo onde cada coisa vai na
 * bancada.
 *
 * <p>A voz nao e o Jester. Ela observa e acha graca, e por isso as linhas chegam sem nome e sem
 * prefixo, em italico cinza — o jogador nao tem a quem atribuir aquilo ainda, que e o ponto.
 *
 * <p><b>Quem recebe.</b> So quem ainda nao ouviu os atos, ainda nao invocou nada e nao tem mascara
 * nenhuma no inventario. Qualquer uma dessas quebrando, o jogador nunca mais e considerado naquele
 * mundo — quem ja tem a mascara na mao nao precisa de instrucao para consegui-la.
 *
 * <p><b>O que persiste e so "ja saiu".</b> Um booleano por ato em {@code getPersistentData()} sob
 * {@link Player#PERSISTED_NBT_TAG}, exatamente como {@link JesterBind}: Forge copia esse subtag no
 * clone do jogador, entao morte e viagem de dimensao nao trazem os atos de volta. O agendamento em
 * si nunca e gravado, e o flag so e escrito na <b>ultima</b> linha — quem desloga no meio dos cinco
 * segundos, ou entre duas linhas, recomeca aquele ato inteiro no proximo login, porque meia cena e
 * pior do que nenhuma.
 *
 * <p><b>O segundo ato depende da receita.</b> O texto de
 * {@code message.companion.mysterious.act_two.1} descreve posicao por posicao a grade de
 * {@code data/companion/recipes/jester_spawner.json}, e a varredura de inventario conta exatamente
 * os itens dela. Se a receita mudar um dia, este texto mente e a varredura procura a coisa errada:
 * os dois tem que mudar junto.
 *
 * <p>Servidor apenas. As linhas viajam como chave de traducao e o {@code ModLanguage} do cliente as
 * resolve no idioma do mod — nada de idioma aqui.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MysteriousVoice {
    /**
     * Chaves dos flags dentro do subtag persistido, namespaced para nao colidir com outro mod
     * escrevendo no mesmo tag compartilhado.
     */
    private static final String KEY_ACT_ONE = "companion:MysteriousActOne";
    private static final String KEY_ACT_TWO = "companion:MysteriousActTwo";

    /** Quanto tempo depois do login sai a primeira linha. Cinco segundos: o jogador ja se situou. */
    private static final int FIRST_DELAY = 100;

    /** O intervalo entre uma linha e a seguinte — tempo de ler a anterior, sem virar espera. */
    private static final int LINE_INTERVAL = 60;

    /**
     * O respiro entre os dois atos. Mesmo com tudo no bolso desde o login — o que acontece em mundo
     * onde o mod foi instalado depois —, o segundo ato espera trinta segundos depois da ultima
     * linha do primeiro. Sao dois atos, e ator nenhum emenda a deixa.
     */
    private static final int ACT_TWO_BREATH = 600;

    /** De quanto em quanto tempo o inventario de quem esta na vigilia e varrido. */
    private static final int SCAN_INTERVAL = 20;

    /** As tres linhas do primeiro ato, na ordem em que saem. */
    private static final String[] ACT_ONE = {
            "message.companion.mysterious.act_one.0",
            "message.companion.mysterious.act_one.1",
            "message.companion.mysterious.act_one.2",
    };

    /** As duas linhas do segundo ato: a deixa e as posicoes na bancada. */
    private static final String[] ACT_TWO = {
            "message.companion.mysterious.act_two.0",
            "message.companion.mysterious.act_two.1",
    };

    /**
     * Tick do servidor, contado por esta classe. Nao e o tempo do mundo: dormir ou mexer no
     * {@code gamerule} moveria aquele, e a pausa entre duas falas nao tem nada a ver com o relogio
     * do jogo.
     */
    private static long ticks;

    /**
     * Quem esta no meio de um ato, e quando sai a proxima linha de cada um. Vazio na esmagadora
     * maioria dos ticks — so quem entrou na fila esta aqui, e cada um sai sozinho na ultima linha.
     */
    private static final Map<UUID, Pending> pending = new HashMap<>();

    /**
     * Quem ja ouviu o primeiro ato e ainda nao ouviu o segundo, e a partir de que tick o segundo
     * pode sair. Ninguem aqui, nenhuma varredura de inventario acontece.
     */
    private static final Map<UUID, Long> watching = new HashMap<>();

    private MysteriousVoice() {
    }

    /** Uma fila de um jogador: quais linhas faltam, qual vem agora e em que tick. */
    private static final class Pending {
        private final String[] lines;
        private final String flag;
        private int next;
        private long dueAt;

        private Pending(String[] lines, String flag, long dueAt) {
            this.lines = lines;
            this.flag = flag;
            this.dueAt = dueAt;
        }
    }

    /**
     * Esquece as filas ao fechar o mundo. No singleplayer o UUID do jogador e o mesmo em todo
     * mundo, entao uma fala pendente do mundo anterior tocaria no proximo, onde os flags sao
     * outros. O login no mundo novo reagenda o que for devido ali.
     */
    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        pending.clear();
        watching.clear();
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!stillListening(player)) {
            return;
        }
        if (!hasSeen(player, KEY_ACT_ONE)) {
            pending.put(player.getUUID(), new Pending(ACT_ONE, KEY_ACT_ONE, ticks + FIRST_DELAY));
        } else {
            // Ouviu o primeiro ato em outro login: entra direto na vigilia, sem refazer nada e sem
            // respiro nenhum a cumprir — a ultima linha do primeiro ato ficou naquele outro dia.
            watching.put(player.getUUID(), ticks);
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        ticks++;
        MinecraftServer server = event.getServer();
        if (!pending.isEmpty()) {
            tickPending(server);
        }
        if (!watching.isEmpty() && ticks % SCAN_INTERVAL == 0) {
            tickWatching(server);
        }
    }

    /** As linhas que estao no ar agora, uma de cada vez, no ritmo de cada jogador. */
    private static void tickPending(MinecraftServer server) {
        Iterator<Map.Entry<UUID, Pending>> it = pending.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Pending> entry = it.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            // Deslogou no meio do ato: a fila morre com ele e, como o flag ainda nao foi escrito,
            // o proximo login recomeca do comeco.
            if (player == null) {
                it.remove();
                continue;
            }

            Pending state = entry.getValue();
            if (ticks < state.dueAt) {
                continue;
            }

            speak(player, state.lines[state.next]);
            state.next++;
            if (state.next < state.lines.length) {
                state.dueAt = ticks + LINE_INTERVAL;
                continue;
            }

            mark(player, state.flag);
            it.remove();
            if (state.flag.equals(KEY_ACT_ONE)) {
                watching.put(player.getUUID(), ticks + ACT_TWO_BREATH);
            }
        }
    }

    /** A vigilia do segundo ato: uma varredura por segundo, so para quem esta pendente. */
    private static void tickWatching(MinecraftServer server) {
        Iterator<Map.Entry<UUID, Long>> it = watching.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Long> entry = it.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            // Deslogou: o login seguinte devolve a vigilia se ela ainda fizer sentido.
            if (player == null) {
                it.remove();
                continue;
            }

            // Chegou na mascara sozinho, ou ja invocou: a dica perdeu a hora. Grava o flag para que
            // ela nunca mais volte naquele mundo, nem se ele juntar os itens de novo depois.
            if (JesterBind.isBound(player) || hasMask(player)) {
                mark(player, KEY_ACT_TWO);
                it.remove();
                continue;
            }

            if (ticks < entry.getValue() || !hasIngredients(player)) {
                continue;
            }

            it.remove();
            pending.put(player.getUUID(), new Pending(ACT_TWO, KEY_ACT_TWO, ticks));
        }
    }

    /** As condicoes do login, todas necessarias e checadas uma unica vez por login. */
    private static boolean stillListening(ServerPlayer player) {
        if (hasSeen(player, KEY_ACT_TWO)) {
            return false;
        }
        if (JesterBind.isBound(player)) {
            return false;
        }
        return !hasMask(player);
    }

    private static boolean hasMask(ServerPlayer player) {
        return player.getInventory().contains(new ItemStack(ModItems.JESTER_SPAWNER.get()));
    }

    /**
     * Os nove itens exatos da receita, todos ao mesmo tempo, em qualquer lugar do inventario —
     * mao secundaria inclusive. Bloco de ferro nao conta, osso nao conta, e o que esta num bau nao
     * esta no inventario.
     */
    private static boolean hasIngredients(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        int iron = 0;
        int pearl = 0;
        int boneMeal = 0;
        int string = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            Item item = stack.getItem();
            if (item == Items.IRON_INGOT) {
                iron += stack.getCount();
            } else if (item == Items.ENDER_PEARL) {
                pearl += stack.getCount();
            } else if (item == Items.BONE_MEAL) {
                boneMeal += stack.getCount();
            } else if (item == Items.STRING) {
                string += stack.getCount();
            }
        }
        return iron >= 4 && pearl >= 1 && boneMeal >= 2 && string >= 2;
    }

    /** Uma linha da voz: sem nome, sem prefixo, italico cinza. */
    private static void speak(ServerPlayer player, String key) {
        player.sendSystemMessage(Component.translatable(key)
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }

    private static boolean hasSeen(ServerPlayer player, String key) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getBoolean(key);
    }

    private static void mark(ServerPlayer player, String key) {
        CompoundTag data = player.getPersistentData();
        CompoundTag persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        persisted.putBoolean(key, true);
        data.put(Player.PERSISTED_NBT_TAG, persisted);
    }
}
