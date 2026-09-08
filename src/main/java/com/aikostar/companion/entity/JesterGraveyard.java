package com.aikostar.companion.entity;

import com.aikostar.companion.Companion;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Onde o Jester morto espera para voltar: o NBT inteiro dele, a contagem que falta, e o id do
 * corpo ja recriado.
 *
 * <p>O vinculo mora no NBT do dono ({@code bind/JesterBind}) e e so um booleano; isto aqui e o
 * resto, e nao pode morar no mesmo lugar. O NBT persistente de um jogador so e alcancavel com ele
 * <b>online</b>, e o caso que a mecanica precisa cobrir e exatamente o contrario: num servidor,
 * matar o Jester de alguem que esta fora, e ele aparecer quando o dono entrar. Sem um lugar que
 * exista independente do dono, essa morte seria a unica que nao teria volta — num mod de invocacao
 * unica, perda permanente.
 *
 * <p>Por isso um {@link SavedData} do overworld, indexado pelo UUID do dono. Salva com o mundo,
 * sobrevive a restart do servidor, e existe esteja quem for online.
 *
 * <p>Uma sepultura entra na morte e sai quando o minuto acaba e o Jester chega ao lado do dono —
 * nunca por outro caminho. Enquanto ela esta la, {@link Grave#revived()} diz em que metade do
 * ciclo estamos: nulo e "ainda nao recriei ninguem", preenchido e "aquele corpo ali e o dele".
 */
public class JesterGraveyard extends SavedData {
    /** Nome do arquivo dentro de {@code data/} do mundo. */
    private static final String NAME = Companion.MOD_ID + "_graveyard";

    private static final String TAG_GRAVES = "Graves";
    private static final String TAG_OWNER = "Owner";
    private static final String TAG_JESTER = "Jester";
    private static final String TAG_TICKS = "Ticks";
    private static final String TAG_REVIVED = "Revived";

    private final Map<UUID, Grave> graves = new HashMap<>();

    /**
     * Um Jester esperando para voltar.
     *
     * @param nbt     o que ele era no instante da morte: humor, saciedade, preferencias, memorias,
     *                gatilhos e log de falas. E disto que sai o Jester recriado, e e por isto que
     *                ele volta sendo o mesmo e nao um Jester novo.
     * @param ticks   quanto falta para ele poder voltar para o lado do dono. Desce so com o dono
     *                online, e passa de zero para o negativo enquanto a volta nao consegue
     *                acontecer — ver {@code JesterRevival}.
     * @param revived o id do corpo ja recriado, ou nulo enquanto nenhum foi. E o que impede dois
     *                Jesters: com ele preenchido, ninguem recria de novo.
     */
    public record Grave(CompoundTag nbt, int ticks, @Nullable UUID revived) {
    }

    public JesterGraveyard() {
    }

    /** O cemiterio deste servidor, criado vazio na primeira vez que alguem pergunta. */
    public static JesterGraveyard of(MinecraftServer server) {
        return server.overworld().getDataStorage()
                .computeIfAbsent(JesterGraveyard::load, JesterGraveyard::new, NAME);
    }

    /** A sepultura deste dono, ou nulo se o Jester dele esta vivo e inteiro. */
    @Nullable
    public Grave grave(UUID owner) {
        return this.graves.get(owner);
    }

    /**
     * Guarda o Jester que acabou de morrer, com a contagem cheia e sem corpo recriado.
     *
     * <p>Sobrescreve o que estivesse la de proposito: morrer <i>durante</i> a recomposicao recomeca
     * o ciclo do zero, e o {@code revived} nulo que entra aqui e o que autoriza a recriacao
     * seguinte.
     */
    public void bury(UUID owner, CompoundTag nbt, int ticks) {
        this.graves.put(owner, new Grave(nbt, ticks, null));
        this.setDirty();
    }

    /** Anota qual corpo e o Jester recriado, e (re)arma a contagem a partir de agora. */
    public void markRevived(UUID owner, UUID jester, int ticks) {
        Grave grave = this.graves.get(owner);
        if (grave == null) {
            return;
        }
        this.graves.put(owner, new Grave(grave.nbt(), ticks, jester));
        this.setDirty();
    }

    /** Atualiza so a contagem. Chamado a cada tick do dono, entao nao mexe em mais nada. */
    public void setTicks(UUID owner, int ticks) {
        Grave grave = this.graves.get(owner);
        if (grave == null) {
            return;
        }
        this.graves.put(owner, new Grave(grave.nbt(), ticks, grave.revived()));
        this.setDirty();
    }

    /** Fim do ciclo: o Jester chegou ao lado do dono e nao ha mais nada esperando. */
    public void clear(UUID owner) {
        if (this.graves.remove(owner) != null) {
            this.setDirty();
        }
    }

    public static JesterGraveyard load(CompoundTag tag) {
        JesterGraveyard graveyard = new JesterGraveyard();
        ListTag list = tag.getList(TAG_GRAVES, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (!entry.hasUUID(TAG_OWNER)) {
                continue;
            }
            graveyard.graves.put(entry.getUUID(TAG_OWNER), new Grave(
                    entry.getCompound(TAG_JESTER),
                    entry.getInt(TAG_TICKS),
                    entry.hasUUID(TAG_REVIVED) ? entry.getUUID(TAG_REVIVED) : null));
        }
        return graveyard;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, Grave> entry : this.graves.entrySet()) {
            Grave grave = entry.getValue();
            CompoundTag saved = new CompoundTag();
            saved.putUUID(TAG_OWNER, entry.getKey());
            saved.put(TAG_JESTER, grave.nbt());
            saved.putInt(TAG_TICKS, grave.ticks());
            if (grave.revived() != null) {
                saved.putUUID(TAG_REVIVED, grave.revived());
            }
            list.add(saved);
        }
        tag.put(TAG_GRAVES, list);
        return tag;
    }
}
