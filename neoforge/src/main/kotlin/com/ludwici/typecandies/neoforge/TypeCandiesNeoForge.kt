package com.ludwici.typecandies.neoforge

import com.ludwici.typecandies.TypeCandies
import com.ludwici.typecandies.TypeCandyItem
import net.minecraft.world.item.CreativeModeTabs
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier

@Mod(TypeCandies.MOD_ID)
class TypeCandiesNeoForge(bus: IEventBus) {
    private val items = DeferredRegister.createItems(TypeCandies.MOD_ID)
    private val candies = TypeCandies.types.map { type ->
        items.register(TypeCandies.itemId(type), Supplier { TypeCandyItem(type) })
    }

    init {
        items.register(bus)
        bus.addListener(::addCandies)
    }

    private fun addCandies(event: BuildCreativeModeTabContentsEvent) {
        if (event.tabKey == CreativeModeTabs.FOOD_AND_DRINKS) {
            candies.forEach { event.accept(it.get()) }
        }
    }
}
