package com.aikostar.companion.entity;

import com.aikostar.companion.Companion;
import com.aikostar.companion.registry.ModSounds;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Zombie;

/**
 * O golpe do martelo: o dano que nao deixa nada em pe.
 *
 * <p>Mora fora dos dois lugares que o usam — o {@link Retaliation}, que e o troco no jogador, e o
 * {@link HelpStrike}, que e o ataque especial — porque o "hit kill" e um so. Se o tipo de dano ou a
 * regra de nao sobreviver a ele mudar, muda nos dois.
 */
public final class HitKill {
    /**
     * Dano do golpe. Um numero grande em vez de uma morte instantanea escrita na mao para a morte
     * continuar sendo uma morte: conta como golpe do Jester no placar, avisa no chat com a mensagem
     * dele, e um totem ainda salva quem estiver segurando um. O tipo de dano, esse sim, ignora
     * armadura, encantamento e resistencia — e por ai que o "hit kill" e hit kill.
     */
    public static final float LETHAL_DAMAGE = 1.0E9F;

    /** O tipo de dano do martelo, declarado em {@code data/companion/damage_type/hit_kill.json}. */
    private static final ResourceKey<DamageType> TYPE = ResourceKey.create(
            Registries.DAMAGE_TYPE, new ResourceLocation(Companion.MOD_ID, "hit_kill"));

    private HitKill() {
    }

    /**
     * Se o martelo derruba isto de uma vez, em vez de tirar um pedaco.
     *
     * <p>Zumbi, esqueleto, creeper e enderman — e as variantes deles junto, que e o motivo de as
     * quatro serem checadas pela classe base e nao pelo tipo de entidade: {@link Zombie} traz o
     * afogado, o husk, o aldeao zumbi e o piglin zumbificado, e {@link AbstractSkeleton} traz o
     * stray e o wither skeleton. Um {@code instanceof Enemy} solto no lugar disto tambem levaria
     * ravager, warden e todo chefe futuro, que nao e o que se pediu.
     *
     * <p>O que fica de fora — aranha, slime, bruxa, phantom — leva o dano comum do golpe. Nao e
     * esquecimento: e a lista que o dono escolheu.
     */
    public static boolean kills(LivingEntity target) {
        return target instanceof Zombie
                || target instanceof AbstractSkeleton
                || target instanceof Creeper
                || target instanceof EnderMan;
    }

    /**
     * O dano do martelo, montado a partir do registro do mundo.
     *
     * <p>Um tipo proprio em vez de {@code mobAttack} porque as tags e que fazem o trabalho: o
     * hit_kill esta em bypasses_armor, bypasses_effects, bypasses_enchantments e bypasses_resistance,
     * entao nenhum equipamento diminui o golpe. Com o dano vindo por multiplicacao, netherite com
     * Protecao IV e Resistencia derrubaria qualquer numero fixo a algo sobrevivivel.
     */
    public static DamageSource source(LivingEntity striker) {
        return new DamageSource(striker.level().registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(TYPE), striker);
    }

    /**
     * O baque do martelo, no ponto onde ele encosta.
     *
     * <p>Mora aqui pelo mesmo motivo que o dano: o golpe e um so. Quem aplica o {@link #LETHAL_DAMAGE}
     * toca isto no mesmo frame, para o som sair junto do impacto e nao no comeco da animacao.
     *
     * <p>Categoria {@code NEUTRAL} — a barra de "Criaturas amigaveis" — como o resto do que o Jester
     * faz de barulho, e alcance variavel vindo do volume, como os sons de idle.
     */
    public static void playHitSound(LivingEntity striker, LivingEntity target) {
        striker.level().playSound(null, target.getX(), target.getY(), target.getZ(),
                ModSounds.HIT.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
    }
}
