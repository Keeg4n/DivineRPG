package net.divinerpg.blocks.vethea.container;

import com.divinerpgextended.vethea.Infusion;
import net.divinerpg.utils.recipes.RecipesInfusionTable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.SlotFurnace;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class SlotInfusion extends SlotFurnace {

	public SlotInfusion(EntityPlayer p_i1813_1_, IInventory p_i1813_2_, int p_i1813_3_, int p_i1813_4_, int p_i1813_5_) {
		super(p_i1813_1_, p_i1813_2_, p_i1813_3_, p_i1813_4_, p_i1813_5_);
	}
	
	@Override
	protected void onCrafting(ItemStack stack) {
		Infusion.take(inventory); // taking the result charges its cost (DivineRPG Extended recipes)
	}
}