package lumien.custommainmenu.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.resources.Identifier;
//#if mc >= 12001
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
//#if mc >= 12106
import com.mojang.blaze3d.vertex.VertexConsumer;
import lumien.custommainmenu.mixin.GuiGraphicsAccessor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import org.joml.Matrix3x2f;
//#else
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
//#endif
//#if mc < 11903
import com.mojang.math.Vector3f;
//#endif
//#if mc >= 11802 && mc < 12106
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
//#endif
//#if mc >= 12102 && mc < 12106
import net.minecraft.client.renderer.RenderType;
//#endif
//#if mc == 12101
import com.mojang.blaze3d.vertex.BufferUploader;
//#endif
//#if mc >= 260401
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.texture.TextureHandle;
//#elif mc >= 260300
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
//#elif mc >= 260000
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
//#elif mc >= 12106
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
//#endif

/** Drawing on the GUI. Everything except text ends up in {@link #quads}. */
public final class Gfx {
	private static final Identifier WHITE = Identifier.tryParse("custommainmenu:textures/gui/white.png");
	private final Font font = Minecraft.getInstance().font;

	//#if mc >= 12001
	public final GuiGraphicsExtractor graphics;

	public Gfx(GuiGraphicsExtractor graphics) {
		this.graphics = graphics;
	}
	//#else
	public final PoseStack pose;

	public Gfx(PoseStack pose) {
		this.pose = pose;
	}
	//#endif

	public void quads(Identifier texture, Quads quads) {
		if (quads.count() == 0) return;
		//#if mc >= 12106
		((GuiGraphicsAccessor) graphics).custommainmenu$renderState()
		//#if mc >= 260000
				.addGuiElement(new QuadsState(texture, quads, new Matrix3x2f(graphics.pose())));
		//#else
				.submitGuiElement(new QuadsState(texture, quads, new Matrix3x2f(graphics.pose())));
		//#endif
		//#elif mc >= 12102
		graphics.flush(); // text drawn before must stay below
		org.joml.Matrix4f pose = graphics.pose().last().pose();
		graphics.drawSpecial(source -> {
			com.mojang.blaze3d.vertex.VertexConsumer buffer = source.getBuffer(RenderType.guiTextured(texture));
			for (int i = 0; i < quads.count(); i++) {
				buffer.addVertex(pose, quads.x(i), quads.y(i), 0).setUv(quads.u(i), quads.v(i)).setColor(quads.color(i));
			}
		});
		//#else
		//#if mc >= 12001
		graphics.flush(); // text drawn before must stay below
		PoseStack pose = graphics.pose();
		//#endif
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		//#if mc >= 11802
		RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
		RenderSystem.setShaderTexture(0, texture);
		RenderSystem.setShaderColor(1, 1, 1, 1);
		//#else
		RenderSystem.enableTexture();
		RenderSystem.disableAlphaTest();
		RenderSystem.shadeModel(7425); // smooth, for gradients
		RenderSystem.color4f(1, 1, 1, 1);
		Minecraft.getInstance().getTextureManager().bind(texture);
		//#endif
		//#if mc >= 12101
		BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		for (int i = 0; i < quads.count(); i++) {
			buffer.addVertex(pose.last().pose(), quads.x(i), quads.y(i), 0).setUv(quads.u(i), quads.v(i)).setColor(quads.color(i));
		}
		BufferUploader.drawWithShader(buffer.buildOrThrow());
		//#else
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		//#if mc >= 11802
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		//#else
		buffer.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
		//#endif
		for (int i = 0; i < quads.count(); i++) {
			int color = quads.color(i);
			buffer.vertex(pose.last().pose(), quads.x(i), quads.y(i), 0).uv(quads.u(i), quads.v(i))
					.color(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24).endVertex();
		}
		Tesselator.getInstance().end();
		//#endif
		//#if mc < 11802
		RenderSystem.shadeModel(7424);
		RenderSystem.enableAlphaTest();
		//#endif
		//#endif
	}

	public void image(Identifier texture, float x, float y, float width, float height, float u0, float v0, float u1, float v1, float alpha) {
		quads(texture, new Quads().rect(x, y, width, height, u0, v0, u1, v1, (int) (alpha * 255) << 24 | 0xFFFFFF));
	}

	public void fill(float x, float y, float width, float height, int argb) {
		gradient(x, y, width, height, argb, argb);
	}

	public void gradient(float x, float y, float width, float height, int top, int bottom) {
		quads(WHITE, new Quads().vertex(x, y, 0, 0, top).vertex(x, y + height, 0, 1, bottom)
				.vertex(x + width, y + height, 1, 1, bottom).vertex(x + width, y, 1, 0, top));
	}

	public int textWidth(String text) {
		return font.width(text);
	}

	public int lineHeight() {
		return font.lineHeight;
	}

	public void text(String text, int x, int y, int color, boolean shadow) {
		if (text.isEmpty()) return;
		if ((color & 0xFC000000) == 0) color |= 0xFF000000; // like old versions: no alpha means opaque
		//#if mc >= 260000
		graphics.text(font, text, x, y, color, shadow);
		//#elif mc >= 12001
		graphics.drawString(font, text, x, y, color, shadow);
		//#else
		if (shadow) font.drawShadow(pose, text, x, y, color);
		else font.draw(pose, text, x, y, color);
		//#endif
	}

	public void centeredText(String text, int x, int y, int color, boolean shadow) {
		text(text, x - textWidth(text) / 2, y, color, shadow);
	}

	public void push() {
		//#if mc >= 12106
		graphics.pose().pushMatrix();
		//#elif mc >= 12001
		graphics.pose().pushPose();
		//#else
		pose.pushPose();
		//#endif
	}

	public void pop() {
		//#if mc >= 12106
		graphics.pose().popMatrix();
		//#elif mc >= 12001
		graphics.pose().popPose();
		//#else
		pose.popPose();
		//#endif
	}

	public void translate(float x, float y) {
		//#if mc >= 12106
		graphics.pose().translate(x, y);
		//#elif mc >= 12001
		graphics.pose().translate(x, y, 0);
		//#else
		pose.translate(x, y, 0);
		//#endif
	}

	public void scale(float factor) {
		//#if mc >= 12106
		graphics.pose().scale(factor, factor);
		//#elif mc >= 12001
		graphics.pose().scale(factor, factor, 1);
		//#else
		pose.scale(factor, factor, 1);
		//#endif
	}

	public void rotate(float degrees) {
		//#if mc >= 12106
		graphics.pose().rotate((float) Math.toRadians(degrees));
		//#elif mc >= 12001
		graphics.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(degrees));
		//#else
		pose.mulPose(Vector3f.ZP.rotationDegrees(degrees));
		//#endif
	}

	/** Moves what follows (until {@link #pop}) in front of everything drawn before; newer versions do that by themselves. */
	public void toFront() {
		//#if mc < 12106
		//#if mc >= 12001
		graphics.pose().translate(0, 0, 400);
		//#else
		pose.translate(0, 0, 400);
		//#endif
		//#endif
	}

	/** The normal button texture in any size. */
	public void button(int x, int y, int width, int height, boolean active, boolean hovered) {
		//#if mc >= 12101
		Identifier sprite = Identifier.tryParse(!active ? "widget/button_disabled" : hovered ? "widget/button_highlighted" : "widget/button");
		sprite(sprite, x, y, width, height);
		//#else
		float v = !active ? 46 : hovered ? 86 : 66;
		Identifier widgets = Identifier.tryParse("textures/gui/widgets.png");
		if (width <= 200 && height <= 20) {
			// Four corners, so that all borders are visible
			float w = width / 2F, h = height / 2F, s = 1 / 256F;
			quads(widgets, new Quads()
					.rect(x, y, w, h, 0, v * s, w * s, (v + h) * s, -1)
					.rect(x + w, y, w, h, (200 - w) * s, v * s, 200 * s, (v + h) * s, -1)
					.rect(x, y + h, w, h, 0, (v + 20 - h) * s, w * s, (v + 20) * s, -1)
					.rect(x + w, y + h, w, h, (200 - w) * s, (v + 20 - h) * s, 200 * s, (v + 20) * s, -1));
		} else {
			float[] xs = {x, x + 3, x + width - 3, x + width}, ys = {y, y + 3, y + height - 3, y + height};
			float[] us = {0, 3, 197, 200}, vs = {v, v + 3, v + 17, v + 20};
			Quads quads = new Quads();
			for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) {
				quads.rect(xs[i], ys[j], xs[i + 1] - xs[i], ys[j + 1] - ys[j], us[i] / 256, vs[j] / 256, us[i + 1] / 256, vs[j + 1] / 256, -1);
			}
			quads(widgets, quads);
		}
		//#endif
	}

	/** The normal language button. */
	public void languageButton(int x, int y, int width, int height, boolean hovered) {
		//#if mc >= 12101
		button(x, y, width, height, true, hovered);
		sprite(Identifier.tryParse("icon/language"), x + (width - 15) / 2, y + (height - 15) / 2, 15, 15);
		//#else
		float v = hovered ? 126 : 106;
		image(Identifier.tryParse("textures/gui/widgets.png"), x, y, width, height, 0, v / 256, 20 / 256F, (v + 20) / 256, 1);
		//#endif
	}

	//#if mc >= 12101
	private void sprite(Identifier sprite, int x, int y, int width, int height) {
		//#if mc >= 260401
		graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, width, height);
		//#elif mc >= 12106
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height);
		//#elif mc >= 12102
		graphics.blitSprite(RenderType::guiTextured, sprite, x, y, width, height);
		//#else
		RenderSystem.enableBlend();
		graphics.blitSprite(sprite, x, y, width, height);
		//#endif
	}
	//#endif

	//#if mc >= 12106
	private static final class QuadsState implements GuiElementRenderState {
		private final TextureSetup texture;
		private final Quads quads;
		private final Matrix3x2f pose;
		private final ScreenRectangle bounds;

		QuadsState(Identifier id, Quads quads, Matrix3x2f pose) {
			//#if mc >= 260401
			TextureHandle handle = Minecraft.getInstance().getTextureManager().getTexture(id);
			this.texture = TextureSetup.singleTexture(handle.textureView(), handle.sampler());
			//#else
			AbstractTexture handle = Minecraft.getInstance().getTextureManager().getTexture(id);
			//#if mc >= 12111
			this.texture = TextureSetup.singleTexture(handle.getTextureView(), handle.getSampler());
			//#else
			this.texture = TextureSetup.singleTexture(handle.getTextureView());
			//#endif
			//#endif
			this.quads = quads;
			this.pose = pose;
			float x0 = Float.MAX_VALUE, y0 = Float.MAX_VALUE, x1 = -Float.MAX_VALUE, y1 = -Float.MAX_VALUE;
			for (int i = 0; i < quads.count(); i++) {
				x0 = Math.min(x0, quads.x(i));
				y0 = Math.min(y0, quads.y(i));
				x1 = Math.max(x1, quads.x(i));
				y1 = Math.max(y1, quads.y(i));
			}
			int left = (int) Math.floor(x0), top = (int) Math.floor(y0);
			this.bounds = new ScreenRectangle(left, top, (int) Math.ceil(x1) - left, (int) Math.ceil(y1) - top).transformMaxBounds(pose);
		}

		@Override
		//#if mc >= 12109
		public void buildVertices(VertexConsumer buffer) {
		//#else
		public void buildVertices(VertexConsumer buffer, float z) {
		//#endif
			for (int i = 0; i < quads.count(); i++) {
				//#if mc >= 12109
				buffer.addVertexWith2DPose(pose, quads.x(i), quads.y(i))
				//#else
				buffer.addVertexWith2DPose(pose, quads.x(i), quads.y(i), z)
				//#endif
						.setUv(quads.u(i), quads.v(i)).setColor(quads.color(i));
			}
		}

		@Override
		//#if mc >= 260401
		public GuiPipeline pipeline() {
			return GuiPipeline.TEXTURED;
		}
		//#else
		public RenderPipeline pipeline() {
			return RenderPipelines.GUI_TEXTURED;
		}
		//#endif

		@Override
		public TextureSetup textureSetup() {
			return texture;
		}

		@Override
		public ScreenRectangle scissorArea() {
			return null;
		}

		@Override
		public ScreenRectangle bounds() {
			return bounds;
		}
	}
	//#endif
}
