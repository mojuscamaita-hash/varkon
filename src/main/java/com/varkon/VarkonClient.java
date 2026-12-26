package com.varkon;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.*;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.util.Identifier;

public class VarkonClient implements ClientModInitializer {
    private static Identifier textura(String n) { return VarkonMod.id("textures/entity/" + n + ".png"); }

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(VarkonMod.VARKON, ctx ->
            new BipedEntityRenderer<VarkonEntity, BipedEntityModel<VarkonEntity>>(ctx,
                    new BipedEntityModel<>(ctx.getPart(EntityModelLayers.ZOMBIE)), 0.7f) {
                @Override
                public Identifier getTexture(VarkonEntity e) { return textura("varkon"); }

                @Override
                protected void scale(VarkonEntity e, MatrixStack m, float delta) { m.scale(1.45f, 1.45f, 1.45f); }
            });
        EntityRendererRegistry.register(VarkonMod.GOLEM, ctx -> new IronGolemEntityRenderer(ctx) {
            @Override
            public Identifier getTexture(IronGolemEntity e) { return textura("golem"); }
        });
        EntityRendererRegistry.register(VarkonMod.BRUJA, ctx -> new WitchEntityRenderer(ctx) {
            @Override
            public Identifier getTexture(WitchEntity e) { return textura("bruja"); }
        });
    }
}
