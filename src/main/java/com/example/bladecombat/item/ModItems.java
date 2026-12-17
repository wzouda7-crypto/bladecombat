package com.example.bladecombat.item;

import com.example.bladecombat.BladeMod;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BladeMod.MODID);

    // attackDamage 3 + tier bonus, attackSpeed -1.6 => fast sword (2.4 attacks/sec)
    public static final RegistryObject<Item> DAYWALKER_SWORD = ITEMS.register("daywalker_sword",
            () -> new DaywalkerSword(Tiers.NETHERITE, 3, -1.6F,
                    new Item.Properties().stacksTo(1).fireResistant()));
}
