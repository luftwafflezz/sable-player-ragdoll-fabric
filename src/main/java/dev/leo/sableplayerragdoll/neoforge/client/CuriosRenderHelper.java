package dev.leo.sableplayerragdoll.neoforge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity;
import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity.BodyPart;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

final class CuriosRenderHelper {

    private static final Map<String, Set<BodyPart>> SLOT_BODY_PARTS = Map.of(
        "head",     Set.of(BodyPart.HEAD),
        "necklace", Set.of(BodyPart.TORSO),
        "back",     Set.of(BodyPart.TORSO),
        "belt",     Set.of(BodyPart.TORSO),
        "charm",    Set.of(BodyPart.TORSO),
        "curio",    Set.of(BodyPart.TORSO),
        "ring",     Set.of(BodyPart.LEFT_ARM, BodyPart.RIGHT_ARM),
        "hands",    Set.of(BodyPart.LEFT_ARM, BodyPart.RIGHT_ARM),
        "feet",     Set.of(BodyPart.RIGHT_LEG)
    );

    private CuriosRenderHelper() {}

    private static boolean slotBelongsToPart(String slotId, BodyPart bodyPart) {
        Set<BodyPart> parts = SLOT_BODY_PARTS.get(slotId);
        // Unknown slots default to TORSO so they at least appear somewhere.
        return parts == null ? bodyPart == BodyPart.TORSO : parts.contains(bodyPart);
    }

    static void submit(RagdollPartRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        RagdollPartBlockEntity blockEntity = state.curiosSource;
        EntityRendererProvider.Context context = RagdollPlayerRenderers.context();
        if (context == null) return;

        for (String slotId : storedSlotIds(blockEntity)) {
            if (!slotBelongsToPart(slotId, state.bodyPart)) continue;

            List<ItemStack> stacks = blockEntity.getCurioItems().getOrDefault(slotId, List.of());
            List<ItemStack> cosmetics = blockEntity.getCurioCosmeticItems().getOrDefault(slotId, List.of());
            int slots = Math.max(stacks.size(), cosmetics.size());
            for (int i = 0; i < slots; i++) {
                if (!storedShouldRender(blockEntity, slotId, i)) continue;
                ItemStack stack = storedEffectiveStack(cosmetics, i, storedStack(stacks, i));
                ICurioRenderer renderer = stack.isEmpty() ? null : ICurioRenderer.getOrNull(stack);
                if (renderer == null) continue;

                SlotContext slotContext = new SlotContext(slotId, state.curiosWearer, i, false, true);
                poseStack.pushPose();
                try {
                    renderer.render(stack, slotContext, poseStack, collector, state.lightCoords, state.player, state.renderer, context, 0.0F, 0.0F);
                } catch (RuntimeException e) {
                    // One broken curio should not hide the ragdoll
                } finally {
                    poseStack.popPose();
                }
            }
        }
    }

    private static Set<String> storedSlotIds(RagdollPartBlockEntity blockEntity) {
        Set<String> slotIds = new LinkedHashSet<>();
        slotIds.addAll(blockEntity.getCurioItems().keySet());
        slotIds.addAll(blockEntity.getCurioCosmeticItems().keySet());
        return slotIds;
    }

    private static ItemStack storedEffectiveStack(List<ItemStack> cosmetics, int index, ItemStack actual) {
        if (index < cosmetics.size()) {
            ItemStack cosmetic = cosmetics.get(index);
            if (!cosmetic.isEmpty()) return cosmetic;
        }
        return actual;
    }

    private static ItemStack storedStack(List<ItemStack> stacks, int index) {
        return index < stacks.size() ? stacks.get(index) : ItemStack.EMPTY;
    }

    private static boolean storedShouldRender(RagdollPartBlockEntity blockEntity, String slotId, int index) {
        List<Boolean> options = blockEntity.getCurioRenderOptions().get(slotId);
        return options == null || index >= options.size() || Boolean.TRUE.equals(options.get(index));
    }
}
