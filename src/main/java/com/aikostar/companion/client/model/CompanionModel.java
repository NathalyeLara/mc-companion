package com.aikostar.companion.client.model;

import com.aikostar.companion.Companion;
import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

// GeckoLib 4.7 marks the single-argument getters for removal, but they are still the abstract ones
// a GeoModel must implement; the (animatable, renderer) overloads delegate to them.
@SuppressWarnings("removal")
public class CompanionModel extends GeoModel<CompanionEntity> {
    private static final ResourceLocation MODEL =
            new ResourceLocation(Companion.MOD_ID, "geo/companion.geo.json");
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Companion.MOD_ID, "textures/entity/companion.png");
    private static final ResourceLocation ANIMATION =
            new ResourceLocation(Companion.MOD_ID, "animations/companion.animation.json");

    // Limites do pescoco, em graus. O vanilla usa 75/40 para mobs humanoides.
    private static final float MAX_HEAD_YAW = 70.0F;
    private static final float MAX_HEAD_PITCH = 40.0F;

    /**
     * Pose de "hold", nos mesmos 20 graus da animacao de mesmo nome.
     *
     * <p>Ela nao vive no .animation.json porque um controller do GeckoLib sobrescreve o bone inteiro
     * em vez de somar: rodando em paralelo, ela travaria o braco direito no lugar e mataria o
     * balanco da walk. Somando aqui, depois do processor, o braco levanta por cima de qualquer
     * animacao que estiver tocando — inclusive as agachadas.
     *
     * <p>Graus do Blockbench viram radianos de bone com o sinal invertido em X e Y (o GeckoLib carrega
     * rotacao como {@code -toRadians(valor)}), entao os -20 do arquivo viram +20 aqui.
     */
    private static final float HOLD_ARM_PITCH = 20.0F;

    @Override
    public ResourceLocation getModelResource(CompanionEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(CompanionEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(CompanionEntity animatable) {
        return ANIMATION;
    }

    // A cabeca so acompanha o olhar se rotacionarmos o bone manualmente; as animacoes nao mexem nela.
    @Override
    public void setCustomAnimations(CompanionEntity animatable, long instanceId,
                                    AnimationState<CompanionEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);

        if (animationState == null) {
            return;
        }

        applyPose(animatable, animationState);
        clearPoseMarkers();
    }

    private void applyPose(CompanionEntity animatable, AnimationState<CompanionEntity> animationState) {
        // Durante a hitkill a pose inteira sai de cena. Ela e feita de atribuicoes e somas por cima
        // do que o controller escreveu, e as duas brigam com uma animacao que ja coreografa cabeca e
        // bracos: a cabeca ficaria presa ao olhar em vez de acompanhar o golpe, e o braco direito
        // sairia 20 graus fora do lugar so por haver um item na mao.
        //
        // O swing nao entra nessa conta. Ele escreve so o braco direito, entao a cabeca continua
        // seguindo o olhar; quem sai de cena e apenas a pose de hold, no isSwinging mais abaixo.
        if (animatable.isPoseChoreographed()) {
            return;
        }

        CoreGeoBone head = getAnimationProcessor().getBone("head");
        EntityModelData data = animationState.getData(DataTickets.ENTITY_MODEL_DATA);

        if (head == null || data == null) {
            return;
        }

        // O GeckoLib entrega netHeadYaw como (yHeadRot - yBodyRot) cru: quando os dois caem em lados
        // opostos do +-180 o valor vira ~350 e a cabeca da a volta inteira. Envolvemos antes de usar.
        float yaw = Mth.clamp(Mth.wrapDegrees(data.netHeadYaw()), -MAX_HEAD_YAW, MAX_HEAD_YAW);
        float pitch = Mth.clamp(Mth.wrapDegrees(data.headPitch()), -MAX_HEAD_PITCH, MAX_HEAD_PITCH);

        // Atribuicao absoluta, nunca soma: nenhuma animacao mexe na rotacao da cabeca, entao somar
        // dependeria do reset do GeckoLib ter rodado — e clearPoseMarkers() so garante isso para o
        // frame seguinte. Absoluto e correto em qualquer caso.
        //
        // Nao ha rotacao de pai para descontar aqui. A head pende do waist, e o swing gira o waist —
        // mas so em Y, e yaw de pai com yaw de filho apenas soma: a cabeca acompanha o giro do tronco
        // por cima do olhar, que e o que se espera de um golpe. O caso ruim seria um pai com pitch:
        // o renderer monta cada bone como Rz*Ry*Rx e o pai multiplica antes, entao o yaw da cabeca
        // passaria a girar no plano inclinado do pai e desfazer isso pediria inversao de matriz.
        head.setRotX(pitch * Mth.DEG_TO_RAD);
        head.setRotY(yaw * Mth.DEG_TO_RAD);

        CoreGeoBone rightArm = getAnimationProcessor().getBone("right_arm");

        // Somar e seguro neste canal: toda animacao do companion escreve a rotacao dos bracos inteira
        // a cada frame, entao o valor de partida ja vem recalculado do zero e a soma nao acumula.
        if (rightArm != null && !animatable.getHeldItem().isEmpty() && !isSwinging(animatable)) {
            rightArm.setRotX(rightArm.getRotX() + HOLD_ARM_PITCH * Mth.DEG_TO_RAD);
        }
    }

    /**
     * Se o swing esta tocando agora — e, portanto, se a pose de hold tem de ficar fora.
     *
     * <p>O arco do swing foi animado para um braco que comeca no repouso, entao os 20 graus do hold
     * somados por cima nao o levantam, achatam: o pico deixa de ser 54 graus e vira 34, e o martelo
     * desce menos do que a animacao pede. Durante o golpe o braco direito e so a animacao, do
     * primeiro ao ultimo frame; a pose volta inteira quando o contador zera.
     *
     * <p>A hitkill nao entra aqui porque ja sai antes, no {@code isPoseChoreographed} do
     * {@link #applyPose}: la a pose inteira — cabeca inclusive — larga o controle.
     */
    private boolean isSwinging(CompanionEntity animatable) {
        return animatable.actionTicksRemaining() > 0 && !animatable.isPoseChoreographed();
    }

    /**
     * Limpa as marcas de "esse bone mudou" que os nossos setters acabaram de ligar.
     *
     * <p>O GeckoLib usa essas marcas para decidir quais bones precisa devolver ao repouso no frame
     * seguinte: quem nenhuma animacao tocou volta ao valor inicial, quem foi tocado fica como esta.
     * Ele as zera no fim do tickAnimation, ou seja antes daqui — entao qualquer setter nosso deixa a
     * marca ligada ate o proximo frame e o bone deixa de ser zerado. Numa soma isso e fatal: a pose
     * cai por cima da soma anterior, frame apos frame, ate o modelo explodir.
     *
     * <p>Zerar aqui devolve exatamente o estado que existia na entrada deste metodo, e nada mais no
     * GeckoLib le essas marcas fora do processor.
     */
    private void clearPoseMarkers() {
        getAnimationProcessor().getRegisteredBones().forEach(CoreGeoBone::resetStateChanges);
    }
}
