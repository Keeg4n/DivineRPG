package net.divinerpg.items.vethea;

import java.util.List;

import net.divinerpg.items.base.ItemMod;
import net.divinerpg.utils.TooltipLocalizer;
import net.divinerpg.utils.Util;
import net.divinerpg.utils.tabs.DivineRPGTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class ItemVetheanDisk extends ItemMod {
	
    public int damage;
    
    public ItemVetheanDisk(int par1, String name) {
    	super(name);
		this.maxStackSize = 1;
        this.damage = par1;
        this.setCreativeTab(DivineRPGTabs.vethea);
	}

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean par4) {
        list.add(TooltipLocalizer.rangedDam(damage));
        list.add("Returns to sender");
        list.add(TooltipLocalizer.vethean());
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        return com.divinerpgextended.vethea.DiskThrow.use(stack, world, player); // thrown like the tomahawk
    }

    protected void shoot(ItemStack stack, World par2, EntityPlayer par3){}
}