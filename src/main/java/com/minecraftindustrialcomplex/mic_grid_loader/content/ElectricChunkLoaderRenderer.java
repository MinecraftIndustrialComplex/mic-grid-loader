package com.minecraftindustrialcomplex.mic_grid_loader.content;

import com.hlysine.create_power_loader.CPLPartialModels;
import com.minecraftindustrialcomplex.mic_grid_loader.GridLoaderPartialModels;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

import static com.minecraftindustrialcomplex.mic_grid_loader.content.ElectricChunkLoaderBlock.ATTACHED;
import static com.minecraftindustrialcomplex.mic_grid_loader.content.ElectricChunkLoaderBlock.FACING;

public class ElectricChunkLoaderRenderer extends SmartBlockEntityRenderer<ElectricChunkLoaderBlockEntity> {

    public ElectricChunkLoaderRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    protected PartialModel getCorePartial(boolean attached, boolean active) {
        return attached
                ? (active ? GridLoaderPartialModels.CORE_ATTACHED_ACTIVE : GridLoaderPartialModels.CORE_ATTACHED_INACTIVE)
                : (active ? GridLoaderPartialModels.CORE_ACTIVE : GridLoaderPartialModels.CORE_INACTIVE);
    }

    @Override
    protected void renderSafe(ElectricChunkLoaderBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);

        Direction direction = be.getBlockState().getValue(FACING);
        boolean attached = be.getBlockState().getValue(ATTACHED);
        boolean active = attached ? be.isLoaderActive : be.canLoadChunks();
        VertexConsumer vb = buffer.getBuffer(RenderType.cutoutMipped());

        if (attached) {
            SuperByteBuffer attachment = CachedBuffers.partialFacing(
                    CPLPartialModels.STATION_ATTACHMENT,
                    be.getBlockState(),
                    direction.getOpposite()
            );
            attachment.light(light).renderInto(ms, vb);
        }

        SuperByteBuffer core = CachedBuffers.partialFacing(
                getCorePartial(attached, active),
                be.getBlockState(),
                direction
        );

        float angle = 0;
        if (active) {
            float time = AnimationTickHolder.getRenderTime(be.getLevel());
            angle = (time * 1.2f) % 360;
            angle = angle / 180f * (float) Math.PI;
        }

        ms.pushPose();
        ms.translate(0.5, 0.5, 0.5);
        ms.mulPose(Axis.of(direction.step()).rotation(angle));
        ms.translate(-0.5, -0.5, -0.5);
        core.light(light).renderInto(ms, vb);
        ms.popPose();
    }
}
