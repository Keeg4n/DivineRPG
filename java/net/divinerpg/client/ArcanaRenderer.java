package net.divinerpg.client;

import com.divinerpgextended.magic.ArcanaReserve;
import net.divinerpg.DivineRPG;
import net.divinerpg.libs.Reference;
import net.divinerpg.utils.config.ConfigurationHelper;
import net.divinerpg.utils.events.ArcanaHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.ResourceLocation;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.RenderTickEvent;

public class ArcanaRenderer {
	
	Minecraft mc = Minecraft.getMinecraft();
	private static final ResourceLocation BAR = new ResourceLocation(Reference.MOD_ID, "textures/gui/arcanaBar.png");
	
	public static float value;
	public static boolean regen;
	/** The last bar from the server: it comes only when it changes, and every client tick starts from it (repeatLast). */
	private static float last;
	private static boolean hasLast;

	/** A bar from the server (MessageArcanaBar). */
	public static void receive(float barValue, boolean shouldRegen) {
		last = barValue;
		hasLast = true;
		value = barValue;
		regen = shouldRegen;
		DivineRPG.proxy.updateClientArcana(barValue);
	}

	/**
	 * Start of a client tick (ClientTicker), before the packets: the last bar from the server, as if it had come again. The server
	 * sent it every tick, and the client's own +1 a tick (ClientTicker) and its copy of the arcana (ArcanaHelper) started from it.
	 */
	public static void repeatLast() {
		Minecraft mc = Minecraft.getMinecraft();
		if(mc.thePlayer == null) {
			hasLast = false;
			return;
		}
		if(!hasLast || mc.isGamePaused()) return; // paused single player: no server ticks, nothing came
		value = last;
		DivineRPG.proxy.updateClientArcana(last);
	}
	
	@SubscribeEvent
	public void onRender(RenderTickEvent event){
		if(event.phase == Phase.END) onTickRender(); // once a frame: at START it was drawn under the world, which paints over it
	}

	private void onTickRender() {
		if(mc.currentScreen == null) {
			GuiIngame gig = mc.ingameGUI;
			ScaledResolution scaledresolution = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
			int i = scaledresolution.getScaledWidth();
			int k = scaledresolution.getScaledHeight();
			this.mc.getTextureManager().bindTexture(BAR);
			int y = k - ConfigurationHelper.arcanaY;
			int x = i - ConfigurationHelper.arcanaX;
			gig.drawTexturedModalRect(x, y, 0, 0, 100, 9);
			gig.drawTexturedModalRect(x, y, 0, 9, (int)(12.5 * (value / ArcanaReserve.clientScale())), 18);  
		}
	}

}
