package com.aikostar.companion.entity;

import com.aikostar.companion.Companion;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;

/**
 * O golpe do martelo: o dano que nao deixa nada em pe.
 *
 * <p>Mora fora dos dois lugares que o usam — o {@link Retaliation}, que e o troco no jogador, e o
 * {@link HelpStrike}, que e o pedido de ajuda — porque o "hit kill" e um so. Se o tipo de dano ou a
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
}
