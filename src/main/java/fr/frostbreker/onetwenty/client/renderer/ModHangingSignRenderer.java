package fr.frostbreker.onetwenty.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.objects.blocks.ModHangingSignBlockEntity;
import fr.frostbreker.onetwenty.objects.blocks.custom.signs.ModCeilingHangingSignBlock;
import fr.frostbreker.onetwenty.objects.blocks.custom.signs.ModWallHangingSignBlock;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;

public class ModHangingSignRenderer implements BlockEntityRenderer<ModHangingSignBlockEntity> {
    public static final ModelLayerLocation HANGING_SIGN_LAYER =
            new ModelLayerLocation(new ResourceLocation(OneTwentyMod.MOD_ID, "hanging_sign"), "main");

    private final HangingSignModel model;
    private final Font font;

    public ModHangingSignRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new HangingSignModel(context.bakeLayer(HANGING_SIGN_LAYER));
        this.font = context.getFont();
    }

    @Override
    public void render(ModHangingSignBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        BlockState state = blockEntity.getBlockState();
        WoodType woodType = state.getBlock() instanceof SignBlock signBlock ? signBlock.type() : WoodType.OAK;
        String woodName = woodType.name();
        if (woodName.contains(":")) {
            woodName = woodName.substring(woodName.indexOf(':') + 1);
        }
        ResourceLocation texture = new ResourceLocation(OneTwentyMod.MOD_ID, "textures/entity/signs/hanging/" + woodName + ".png");

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.9375D, 0.5D);

        float yRot;
        boolean isWall = state.getBlock() instanceof ModWallHangingSignBlock;
        boolean isAttached = !isWall && state.hasProperty(ModCeilingHangingSignBlock.ATTACHED) && state.getValue(ModCeilingHangingSignBlock.ATTACHED);
        if (isWall) {
            yRot = -state.getValue(ModWallHangingSignBlock.FACING).toYRot();
        } else {
            yRot = -((float) (state.getValue(ModCeilingHangingSignBlock.ROTATION) * 360) / 16.0F);
        }
        poseStack.mulPose(Axis.YP.rotationDegrees(yRot));
        poseStack.translate(0.0D, -0.3125D, 0.0D);

        poseStack.pushPose();
        poseStack.scale(1.0F, -1.0F, -1.0F);
        this.model.plank.visible = isWall;
        this.model.vChains.visible = isAttached;
        this.model.normalChains.visible = !isAttached;
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(texture));
        this.model.renderToBuffer(poseStack, consumer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();

        // Render sign text on both front and back faces
        renderSignText(blockEntity, poseStack, bufferSource, packedLight, true);
        renderSignText(blockEntity, poseStack, bufferSource, packedLight, false);

        poseStack.popPose();
    }

    private void renderSignText(ModHangingSignBlockEntity blockEntity, PoseStack poseStack,
                                MultiBufferSource bufferSource, int packedLight, boolean front) {
        poseStack.pushPose();
        if (!front) {
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        }
        poseStack.translate(0.0D, -0.3125D, 0.075D);
        float scale = 0.010416667F;
        poseStack.scale(scale, -scale, scale);

        int textColor = blockEntity.getColor().getTextColor();
        FormattedCharSequence[] lines = blockEntity.getRenderMessages(false, component -> {
            var split = this.font.split(component, 60);
            return split.isEmpty() ? FormattedCharSequence.EMPTY : split.get(0);
        });

        int light = blockEntity.hasGlowingText() ? 15728880 : packedLight;
        for (int i = 0; i < 4; i++) {
            FormattedCharSequence line = lines[i];
            float x = (float) (-this.font.width(line) / 2);
            float y = (float) (i * 10 - 20);
            this.font.drawInBatch(line, x, y, textColor, false, poseStack.last().pose(), bufferSource, Font.DisplayMode.POLYGON_OFFSET, 0, light);
        }
        poseStack.popPose();
    }

    public static LayerDefinition createHangingSignLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("board", CubeListBuilder.create().texOffs(0, 12).addBox(-7.0F, 0.0F, -1.0F, 14.0F, 10.0F, 2.0F), PartPose.ZERO);
        root.addOrReplaceChild("plank", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -6.0F, -2.0F, 16.0F, 2.0F, 4.0F), PartPose.ZERO);

        PartDefinition normalChains = root.addOrReplaceChild("normalChains", CubeListBuilder.create(), PartPose.ZERO);
        normalChains.addOrReplaceChild("chainL1", CubeListBuilder.create().texOffs(0, 6).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F), PartPose.offsetAndRotation(-5.0F, -6.0F, 0.0F, 0.0F, (float) (-Math.PI / 4.0D), 0.0F));
        normalChains.addOrReplaceChild("chainL2", CubeListBuilder.create().texOffs(6, 6).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F), PartPose.offsetAndRotation(-5.0F, -6.0F, 0.0F, 0.0F, (float) (Math.PI / 4.0D), 0.0F));
        normalChains.addOrReplaceChild("chainR1", CubeListBuilder.create().texOffs(0, 6).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F), PartPose.offsetAndRotation(5.0F, -6.0F, 0.0F, 0.0F, (float) (-Math.PI / 4.0D), 0.0F));
        normalChains.addOrReplaceChild("chainR2", CubeListBuilder.create().texOffs(6, 6).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F), PartPose.offsetAndRotation(5.0F, -6.0F, 0.0F, 0.0F, (float) (Math.PI / 4.0D), 0.0F));

        root.addOrReplaceChild("vChains", CubeListBuilder.create().texOffs(14, 6).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 6.0F, 0.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static class HangingSignModel extends Model {
        public final ModelPart root;
        public final ModelPart plank;
        public final ModelPart vChains;
        public final ModelPart normalChains;

        public HangingSignModel(ModelPart root) {
            super(RenderType::entityCutoutNoCull);
            this.root = root;
            this.plank = root.getChild("plank");
            this.normalChains = root.getChild("normalChains");
            this.vChains = root.getChild("vChains");
        }

        @Override
        public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                                   float red, float green, float blue, float alpha) {
            this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        }
    }
}
