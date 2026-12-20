package com.ludwici.typecandies

import com.cobblemon.mod.common.CobblemonItems
import com.cobblemon.mod.common.api.item.PokemonSelectingItem
import com.cobblemon.mod.common.item.interactive.CandyItem
import com.cobblemon.mod.common.pokemon.Pokemon
import com.cobblemon.mod.common.util.party
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.level.Level

object TypeCandies {
    const val MOD_ID = "typecandies"

    val types = listOf(
        "normal",
        "fire",
        "water",
        "electric",
        "grass",
        "ice",
        "fighting",
        "poison",
        "ground",
        "flying",
        "psychic",
        "bug",
        "rock",
        "ghost",
        "dragon",
        "dark",
        "steel",
        "fairy"
    )

    fun itemId(type: String) = "${type}_exp_candy"
}

class TypeCandyItem(private val type: String) : Item(Properties()), PokemonSelectingItem {
    override val bagItem = null

    override fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltip: MutableList<Component>, flag: TooltipFlag) {
        super.appendHoverText(stack, context, tooltip, flag)
        val typeName = Component.translatable("cobblemon.type.$type")
        tooltip.add(Component.translatable("tooltip.typecandies.type", typeName).withStyle(ChatFormatting.GRAY))
        tooltip.add(Component.translatable("tooltip.typecandies.experience", CandyItem.DEFAULT_M_CANDY_YIELD).withStyle(ChatFormatting.GREEN))
    }

    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        val stack = player.getItemInHand(hand)
        if (player is ServerPlayer) {
            return use(player, stack)
        }
        return InteractionResultHolder.success(stack)
    }

    override fun canUseOnPokemon(stack: ItemStack, pokemon: Pokemon): Boolean {
        return matchesType(pokemon.primaryType.name) || matchesType(pokemon.secondaryType?.name)
    }

    private fun matchesType(name: String?): Boolean {
        return name?.substringAfterLast(':').equals(type, ignoreCase = true)
    }

    override fun applyToPokemon(player: ServerPlayer, stack: ItemStack, pokemon: Pokemon): InteractionResultHolder<ItemStack>? {
        if (!canUseOnPokemon(stack, pokemon) || player.party().none { it === pokemon }) {
            player.displayClientMessage(Component.translatable("message.typecandies.incompatible"), true)
            return InteractionResultHolder.fail(stack)
        }
        return CobblemonItems.EXPERIENCE_CANDY_M.applyToPokemon(player, stack, pokemon)
    }
}
