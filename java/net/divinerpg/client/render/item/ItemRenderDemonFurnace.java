package net.divinerpg.client.render.item;

import net.divinerpg.client.render.block.model.ModelDemonFurnace;
import net.divinerpg.libs.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;

public class ItemRenderDemonFurnace implements IItemRenderer {

	/** Made once: a new texture name and a new model, with its own new display list that is never freed, were made every frame. */
	private static final ResourceLocation TEXTURE = new ResourceLocation(Reference.PREFIX + "textures/model/demonFurnace.png");
	private final ModelDemonFurnace model = new ModelDemonFurnace();

	@Override
	public boolean handleRenderType(ItemStack item, ItemRenderType type) {
		return true;
	}

	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
		return true;
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
		Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
		GL11.glPushMatrix();
			switch(type){
			case EQUIPPED:
				GL11.glTranslatef(0.4F, 0.4F, 0.4F);
				GL11.glScalef(0.9F, 0.9F, 0.9F);
				GL11.glRotatef(180F, 0.3F, -10.0F, 0.0F);
				break;
			case INVENTORY:
				GL11.glTranslatef(-0.2F, -0.4F, 0.0F);
				GL11.glScalef(0.7F, 0.7F, 0.7F);
				GL11.glRotatef(180F, 0.0F, -10.0F, 0.0F);
				break;
			case EQUIPPED_FIRST_PERSON:
				GL11.glScalef(0.9F, 0.9F, 0.9F);
				break;
			case ENTITY:
				GL11.glTranslatef(0.0F, 0.0F, 0.0F);
				GL11.glScalef(0.9F, 0.9F, 0.9F);
				break;
			default: 
				break;
			}
			model.render(0.0652F);
		GL11.glPopMatrix();
	}
}