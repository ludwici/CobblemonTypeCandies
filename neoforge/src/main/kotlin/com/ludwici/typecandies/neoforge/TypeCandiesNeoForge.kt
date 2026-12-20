package com.ludwici.typecandies.neoforge

import com.ludwici.typecandies.TypeCandies
import com.ludwici.typecandies.TypeCandyItem
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.world.item.CreativeModeTab
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier

@Mod(TypeCandies.MOD_ID)
class TypeCandiesNeoForge(bus: IEventBus) {
    private val items = DeferredRegister.createItems(TypeCandies.MOD_ID)
    private val candies = TypeCandies.types.map { type ->
        items.register(TypeCandies.itemId(type), Supplier { TypeCandyItem(type) })
    }

    private val tabs = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TypeCandies.MOD_ID)

    init {
        tabs.register("candies", Supplier {
            CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.typecandies"))
                .icon { candies.first().get().defaultInstance }
                .displayItems { _, output -> candies.forEach { output.accept(it.get()) } }
                .build()
        })
        items.register(bus)
        tabs.register(bus)
    }
}
