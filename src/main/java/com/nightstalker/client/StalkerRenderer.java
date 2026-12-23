package com.nightstalker.client;

import com.nightstalker.NightStalkerMod;
import com.nightstalker.StalkerEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class StalkerRenderer extends MobEntityRenderer<StalkerEntity, StalkerModel> {
    private static final Identifier TEXTURE = Identifier.of(NightStalkerMod.ID, "textures/entity/stalker.png");

    public StalkerRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new StalkerModel(ctx.getPart(StalkerModel.LAYER)), 0.5f);
    }

    @Override
    public Identifier getTexture(StalkerEntity entity) { return TEXTURE; }
}
