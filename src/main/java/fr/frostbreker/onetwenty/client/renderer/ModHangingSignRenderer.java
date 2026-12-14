package fr.frostbreker.onetwenty.client.renderer;

import java.util.List;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.util.math.vector.Vector3f;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.objects.blocks.ModHangingSignBlockEntity;
import fr.frostbreker.onetwenty.objects.blocks.custom.signs.ModCeilingHangingSignBlock;
import fr.frostbreker.onetwenty.objects.blocks.custom.signs.ModWallHangingSignBlock;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.model.Model;
import fr.frostbreker.onetwenty.client.model.geom.ModelLayerLocation;
import fr.frostbreker.onetwenty.client.model.geom.ModelPart;
import fr.frostbreker.onetwenty.client.model.geom.PartPose;
import fr.frostbreker.onetwenty.client.model.geom.CubeListBuilder;
import fr.frostbreker.onetwenty.client.model.geom.LayerDefinition;
import fr.frostbreker.onetwenty.client.model.geom.MeshDefinition;
import fr.frostbreker.onetwenty.client.model.geom.PartDefinition;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.IReorderingProcessor;
import net.minecraft.block.AbstractSignBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.WoodType;

public class ModHangingSignRenderer extends TileEntityRenderer<ModHangingSignBlockEntity> {
    public static final ModelLayerLocation HANGING_SIGN_LAYER =
            new ModelLayerLocation(new ResourceLocation(OneTwentyMod.MOD_ID, "hanging_sign"), "main");

    private final HangingSignModel model;

    public ModHangingSignRenderer(TileEntityRendererDispatcher dispatcher) {
        super(dispatcher);
        this.model = new HangingSignModel(ModelLayerLocation.bake(HANGING_SIGN_LAYER));
    }

    @Override
    public void render(ModHangingSignBlockEntity blockEntity, float partialTick, MatrixStack poseStack,
                       IRenderTypeBuffer bufferSource, int packedLight, int packedOverlay) {
        BlockState state = blockEntity.getBlockState();
        WoodType woodType = state.getBlock() instanceof AbstractSignBlock ? ((AbstractSignBlock) state.getBlock()).type() : WoodType.OAK;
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
        poseStack.mulPose(Vector3f.YP.rotationDegrees(yRot));
        poseStack.translate(0.0D, -0.3125D, 0.0D);

        poseStack.pushPose();
        poseStack.scale(1.0F, -1.0F, -1.0F);
        this.model.plank.visible = isWall;
        this.model.vChains.visible = isAttached;
        this.model.normalChains.visible = !isAttached;
        IVertexBuilder consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(texture));
        this.model.renderToBuffer(poseStack, consumer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();

        // Render sign text on both front and back faces
        renderSignText(blockEntity, poseStack, bufferSource, packedLight, true);
        renderSignText(blockEntity, poseStack, bufferSource, packedLight, false);

        poseStack.popPose();
    }

    private void renderSignText(ModHangingSignBlockEntity blockEntity, MatrixStack poseStack,
                                IRenderTypeBuffer bufferSource, int packedLight, boolean front) {
        poseStack.pushPose();
        if (!front) {
            poseStack.mulPose(Vector3f.YP.rotationDegrees(180.0F));
        }
        poseStack.translate(0.0D, -0.3125D, 0.075D);
        float scale = 0.010416667F;
        poseStack.scale(scale, -scale, scale);

        int textColor = blockEntity.getColor().getTextColor();
        // The font is only set on the dispatcher after renderers are built, so read it here
        FontRenderer font = this.renderer.getFont();
        // 1.16.5 signs have no glowing text
        int light = packedLight;
        for (int i = 0; i < 4; i++) {
            IReorderingProcessor line = blockEntity.getRenderMessage(i, component -> {
                List<IReorderingProcessor> split = font.split(component, 60);
                return split.isEmpty() ? IReorderingProcessor.EMPTY : split.get(0);
            });
            float x = (float) (-font.width(line) / 2);
            float y = (float) (i * 10 - 20);
            font.drawInBatch(line, x, y, textColor, false, poseStack.last().pose(), bufferSource, false, 0, light);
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
        public void renderToBuffer(MatrixStack poseStack, IVertexBuilder buffer, int packedLight, int packedOverlay,
                                   float red, float green, float blue, float alpha) {
            this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        }
    }
}
