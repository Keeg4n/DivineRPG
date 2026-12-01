package net.divinerpg.client.render.entity.vethea;

import net.divinerpg.client.render.EntityResourceLocation;
import net.divinerpg.client.render.RenderDivineMob;
import net.divinerpg.client.render.entity.vethea.model.LadyLuna;
import net.divinerpg.entities.base.DivineBossStatus;
import net.divinerpg.entities.base.EntityStats;
import net.divinerpg.entities.vethea.EntityLadyLuna;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderLadyLuna extends RenderDivineMob {

	private static final ResourceLocation WINGS = new ResourceLocation("divinerpgextended", "textures/entity/luna_wings.png");
	private ModelBase model = new LadyLuna();

	public RenderLadyLuna(ModelBase var1, float var2, ResourceLocation loc) {
		super(var1, var2, loc);
	}

	public void renderLadyLuna(EntityLadyLuna var1, double var2, double var4, double var6, float var8, float var9) {
		this.mainModel = model;
		DivineBossStatus.setBossStatus(var1, EntityStats.ladylunaBossID);
		super.doRender(var1, var2, var4, var6, var8, var9);
		if(var1.phase() == 2) renderWings(var1, var2, var4, var6);
	}

	/** In the second phase she flies: two flapping glowing wings on her back. */
	private void renderWings(EntityLadyLuna luna, double x, double y, double z) {
		float flap = 25 + 35 * (float) Math.sin(luna.ticksExisted * 0.45);
		this.bindTexture(WINGS);
		GL11.glPushMatrix();
		GL11.glTranslated(x, y + luna.height * 0.72, z);
		GL11.glRotatef(180 - luna.renderYawOffset, 0, 1, 0);
		GL11.glTranslatef(0, 0, 0.3F);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
		GL11.glColor4f(1, 1, 1, 0.95F);
		for (int side = -1; side <= 1; side += 2) {
			GL11.glPushMatrix();
			GL11.glRotatef(side * flap, 0, 1, 0);
			Tessellator t = Tessellator.instance;
			t.startDrawingQuads();
			float w = 1.8F * side, h = 1.4F;
			float u0 = side < 0 ? 1 : 0, u1 = side < 0 ? 0 : 1;
			t.addVertexWithUV(0, h * 0.6, 0, u0, 0);
			t.addVertexWithUV(w, h * 0.6, 0, u1, 0);
			t.addVertexWithUV(w, -h * 0.4, 0, u1, 1);
			t.addVertexWithUV(0, -h * 0.4, 0, u0, 1);
			t.draw();
			GL11.glPopMatrix();
		}
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glPopMatrix();
	}

	@Override
	public void doRender(EntityLiving var1, double var2, double var4, double var6, float var8, float var9) {
		this.renderLadyLuna((EntityLadyLuna)var1, var2, var4, var6, var8, var9);
	}

	@Override
	public void doRender(Entity var1, double var2, double var4, double var6, float var8, float var9) {
		this.renderLadyLuna((EntityLadyLuna)var1, var2, var4, var6, var8, var9);
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return EntityResourceLocation.LADY_LUNA_MELEE;
	}
}