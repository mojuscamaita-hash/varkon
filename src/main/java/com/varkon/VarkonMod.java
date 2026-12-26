package com.varkon;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class VarkonMod implements ModInitializer {
    public static EntityType<VarkonEntity> VARKON;
    public static EntityType<GolemObsidiana> GOLEM;
    public static EntityType<BrujaForja> BRUJA;
    public static Item MARTILLO;

    public static Identifier id(String path) { return Identifier.of("varkon", path); }

    @Override
    public void onInitialize() {
        VARKON = Registry.register(Registries.ENTITY_TYPE, id("varkon"),
            EntityType.Builder.create(VarkonEntity::new, SpawnGroup.MONSTER)
                .dimensions(0.9f, 2.8f).makeFireImmune().build("varkon"));
        GOLEM = Registry.register(Registries.ENTITY_TYPE, id("golem_obsidiana"),
            EntityType.Builder.create(GolemObsidiana::new, SpawnGroup.MONSTER)
                .dimensions(1.4f, 2.7f).makeFireImmune().build("golem_obsidiana"));
        BRUJA = Registry.register(Registries.ENTITY_TYPE, id("bruja_forja"),
            EntityType.Builder.create(BrujaForja::new, SpawnGroup.MONSTER)
                .dimensions(0.6f, 1.95f).build("bruja_forja"));

        FabricDefaultAttributeRegistry.register(VARKON, HostileEntity.createHostileAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 400)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 12)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28)
            .add(EntityAttributes.GENERIC_ARMOR, 8)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48));
        FabricDefaultAttributeRegistry.register(GOLEM, IronGolemEntity.createIronGolemAttributes());
        FabricDefaultAttributeRegistry.register(BRUJA, WitchEntity.createWitchAttributes());

        MARTILLO = item("martillo_forjador", new SwordItem(ToolMaterials.NETHERITE, new Item.Settings()
            .fireproof()
            .attributeModifiers(SwordItem.createAttributeModifiers(ToolMaterials.NETHERITE, 7, -3.0f))));
        Item e1 = item("varkon_spawn_egg", new SpawnEggItem(VARKON, 0x1b1424, 0xb87333, new Item.Settings()));
        Item e2 = item("golem_spawn_egg", new SpawnEggItem(GOLEM, 0x1b1424, 0x8a2be2, new Item.Settings()));
        Item e3 = item("bruja_spawn_egg", new SpawnEggItem(BRUJA, 0x3a1a4a, 0xb87333, new Item.Settings()));

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(g -> { g.add(e1); g.add(e2); g.add(e3); });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(g -> g.add(MARTILLO));
    }

    private static Item item(String name, Item item) {
        return Registry.register(Registries.ITEM, id(name), item);
    }
}
