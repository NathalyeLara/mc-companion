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
    /** Same bones as {@link #MODEL}, arms 3 px wide for skins in the slim ("Alex") layout. */
    private static final ResourceLocation MODEL_SLIM =
            new ResourceLocation(Companion.MOD_ID, "geo/companion_slim.geo.json");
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
        return SkinPreview.resolve(animatable).slim() ? MODEL_SLIM : MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(CompanionEntity animatable) {
        return SkinPreview.resolve(animatable).texture();
    }

    @Override
    public ResourceLocation getAnimationResource(CompanionEntity animatable) {
        return ANIMATION;
    }

    // A cabeca so acompanha o olhar se rotacionarmos o bone manualmente. O olhar entra por cima do
    // que a animacao tiver escrito nela — em toda pose menos a sentada, que e a unica em que a
    // cabeca fica sendo so a animacao; o porque esta no applyHeadTracking.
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
        // Durante uma animacao coreografada — hitkill, golpe pesado, a descida do sentar e a
        // performance — a pose inteira sai de cena. Ela e feita de somas por cima do que o controller
        // escreveu, e elas brigam com uma animacao que ja coreografa cabeca e bracos: a cabeca
        // ficaria presa ao olhar em vez de acompanhar o movimento, e o braco direito sairia 20 graus
        // fora do lugar so por haver um item na mao.
        //
        // O swing nao entra nessa conta. Ele escreve so o braco direito, entao a cabeca continua
        // seguindo o olhar; quem sai de cena e apenas a pose de hold, no isSwinging mais abaixo.
        if (animatable.isPoseChoreographed()) {
            return;
        }

        applyHeadTracking(animatable, animationState);
        applyHoldPose(animatable, animationState);
    }

    /**
     * Faz a cabeca acompanhar o olhar, por cima do que a animacao escreveu.
     *
     * <p><b>Sentado nao acompanha nada.</b> Ficar parado esperando e a unica pose em que o Jester
     * nao olha para os lados: quem mandou sentar mandou tambem parar de reagir a quem passa, e uma
     * cabeca que continuasse girando atras do dono desmentiria a ordem — ele estaria sentado mas
     * ainda claramente a espera de um motivo para levantar. A cabeca fica sendo so os keyframes do
     * idle sentado, que ja a movem sozinhos.
     *
     * <p>Vale <em>parado</em>, nao "com a ordem dada": o medo e a caçada passam por cima do
     * SitGoal e movem o Jester com a ordem ainda de pe, e ali quem toca e a walk — mesma condicao
     * que o controller principal usa para escolher entre uma e outra, e travar a cabeca fugindo de
     * um creeper seria um bug e nao a ordem sendo obedecida.
     */
    private void applyHeadTracking(CompanionEntity animatable,
                                   AnimationState<CompanionEntity> animationState) {
        if (animatable.isSitting() && !animationState.isMoving()) {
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

        // Soma, e nao atribuicao. Antes era absoluto, com a justificativa de que nenhuma animacao
        // mexia na rotacao da cabeca — o que era verdade e deixou de ser: o idle sentado tem quinze
        // keyframes de rotacao na cabeca, mais do que em qualquer outro bone dele, e um absoluto
        // aqui jogava os quinze fora todo frame. O Jester sentado ficava com a cabeca morta, presa
        // ao olhar, enquanto o resto do corpo respirava.
        //
        // Somar e seguro pelo mesmo motivo que ja vale para o braco direito logo abaixo: o
        // AnimationProcessor devolve ao repouso, dentro do proprio tickAnimation, todo bone que a
        // animacao nao escreveu. Entao o valor de partida aqui e o da animacao quando existe uma, e
        // zero quando nao existe — nos dois casos a soma da o resultado certo, e clearPoseMarkers()
        // impede que ela se acumule de um frame para o outro.
        //
        // Nao ha rotacao de pai para descontar aqui. A head pende do waist, e o swing gira o waist —
        // mas so em Y, e yaw de pai com yaw de filho apenas soma: a cabeca acompanha o giro do tronco
        // por cima do olhar, que e o que se espera de um golpe. O caso ruim seria um pai com pitch:
        // o renderer monta cada bone como Rz*Ry*Rx e o pai multiplica antes, entao o yaw da cabeca
        // passaria a girar no plano inclinado do pai e desfazer isso pediria inversao de matriz.
        head.setRotX(head.getRotX() + pitch * Mth.DEG_TO_RAD);
        head.setRotY(head.getRotY() + yaw * Mth.DEG_TO_RAD);
    }

    /**
     * Levanta o braco direito enquanto ha um item na mao — ou enquanto o comando de debug segura a
     * pose, que e a unica forma de ve-la com a mao vazia.
     *
     * <p><b>Sentado nao levanta.</b> As duas animacoes de sentar escrevem os dois bracos, e a
     * descida ate o chao passa por poses em que o braco ja esta perto do corpo: os 20 graus somados
     * por cima abriam o cotovelo no meio dela e deixavam o braco fora do lugar no idle sentado
     * inteiro. Mesma condicao que o {@link #applyHeadTracking} e o controller principal usam —
     * <em>sentado e parado</em> — porque o medo e a caçada movem o Jester com a ordem ainda de pe, e
     * ali quem toca e a walk, que aceita a pose como qualquer outra animacao de pe.
     *
     * <p>A hitkill, o golpe pesado, a performance e a descida do sentar nao entram aqui: as quatro
     * saem antes, no {@code isPoseChoreographed} do {@link #applyPose}, onde a pose inteira — cabeca
     * inclusive — larga o controle. O swing sai no {@code isSwinging} logo abaixo.
     */
    private void applyHoldPose(CompanionEntity animatable,
                               AnimationState<CompanionEntity> animationState) {
        if (animatable.isSitting() && !animationState.isMoving()) {
            return;
        }

        if (isSwinging(animatable)) {
            return;
        }

        if (animatable.getHeldItem().isEmpty() && !animatable.isHoldPoseForced()) {
            return;
        }

        CoreGeoBone rightArm = getAnimationProcessor().getBone("right_arm");

        // Somar e seguro neste canal: toda animacao do companion escreve a rotacao dos bracos inteira
        // a cada frame, entao o valor de partida ja vem recalculado do zero e a soma nao acumula.
        if (rightArm != null) {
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
     * <p>As animacoes coreografadas nao entram aqui porque ja saem antes, no
     * {@code isPoseChoreographed} do {@link #applyPose}: la a pose inteira — cabeca inclusive —
     * larga o controle.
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
