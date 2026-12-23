package com.nightstalker.client;

import com.nightstalker.NightStalkerMod;
import com.nightstalker.StalkerEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.util.Identifier;

public class StalkerRenderer extends MobEntityRenderer<StalkerEntity, StalkerModel> {
    private static final Identifier TEXTURE = Identifier.of(NightStalkerMod.ID, "textures/entity/stalker.png");

    public StalkerRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new StalkerModel(ctx.getPart(StalkerModel.LAYER)), 0.5f);
        addFeature(new Eyes(this));
    }

    @Override
    public Identifier getTexture(StalkerEntity entity) { return TEXTURE; }

    /** Глаза светятся в темноте. */
    private static class Eyes extends EyesFeatureRenderer<StalkerEntity, StalkerModel> {
        private static final RenderLayer LAYER = RenderLayer.getEyes(
                Identifier.of(NightStalkerMod.ID, "textures/entity/stalker_eyes.png"));

        Eyes(FeatureRendererContext<StalkerEntity, StalkerModel> context) {
            super(context);
        }

        @Override
        public RenderLayer getEyesTexture() { return LAYER; }
    }
}
