package com.ludwici.typecandies.fabric

import com.ludwici.typecandies.TypeCandies
import com.ludwici.typecandies.TypeCandyItem
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.CreativeModeTabs

class TypeCandiesFabric : ModInitializer {
    override fun onInitialize() {
        val candies = TypeCandies.types.map { type ->
            val id = ResourceLocation.fromNamespaceAndPath(TypeCandies.MOD_ID, TypeCandies.itemId(type))
            Registry.register(BuiltInRegistries.ITEM, id, TypeCandyItem(type))
        }
        val tab = FabricItemGroup.builder()
            .title(Component.translatable("itemGroup.typecandies"))
            .icon { candies.first().defaultInstance }
            .displayItems { _, output -> candies.forEach { output.accept(it) } }
            .build()
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath(TypeCandies.MOD_ID, "candies"), tab)

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FOOD_AND_DRINKS).register { entries ->
            candies.forEach { entries.accept(it) }
        }
    }
}
