package com.aikostar.companion.entity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3f;

/**
 * O papel picado do Jester: o estouro colorido que acompanha todo golpe de martelo.
 *
 * <p>Mora fora do {@link Retaliation} porque tem dois donos — o troco estoura confete em cima de
 * quem bateu nele, e o {@link HelpStrike} estoura em cima de cada monstro que morre no ataque especial de
 * ajuda. As cores e o tamanho sao os mesmos nos dois: e a assinatura dele, nao o efeito de um golpe.
 *
 * <p>Server thread apenas.
 */
public final class Confetti {
    /**
     * As cores do confete. Cada uma custa um pacote proprio: a cor vive dentro das opcoes da
     * particula, entao o servidor manda um envio por cor, e nao um por particula.
     */
    private static final Vector3f[] COLORS = {
            new Vector3f(0.94F, 0.20F, 0.24F),  // vermelho
            new Vector3f(0.25F, 0.55F, 0.95F),  // azul
            new Vector3f(1.00F, 0.87F, 0.20F),  // amarelo
            new Vector3f(0.30F, 0.80F, 0.35F),  // verde
            new Vector3f(1.00F, 0.45F, 0.70F),  // rosa
    };

    /**
     * Tamanho de cada papelzinho. O jogo corta em 4.0; dois ja e varias vezes a fagulha de fogos que
     * estava aqui antes, e o bastante para se ler como papel picado e nao como poeira.
     */
    private static final float SIZE = 2.0F;

    private Confetti() {
    }

    /**
     * Solta confete em volta de alguem, dividido entre as cores da festa.
     *
     * <p>Particula de pó em vez da fagulha de fogos: a fagulha nao aceita cor nem tamanho, e sai
     * sempre branca e minuscula. O pó carrega os dois na propria opcao — e por isso que o envio e um
     * por cor, e nao um so.
     *
     * <p>Sai do servidor, e nao do renderer, porque tem que aparecer para todo mundo que estiver
     * vendo a cena, nao so para quem esta apanhando.
     */
    public static void spill(ServerLevel level, Entity around, int count, double spread, double speed) {
        // Na altura do peito, e nao dos pes: e de la que o confete cai.
        double y = around.getY() + around.getBbHeight() * 0.6D;
        int perColor = Math.max(1, count / COLORS.length);

        for (Vector3f color : COLORS) {
            level.sendParticles(new DustParticleOptions(color, SIZE),
                    around.getX(), y, around.getZ(), perColor, spread, spread, spread, speed);
        }
    }
}
