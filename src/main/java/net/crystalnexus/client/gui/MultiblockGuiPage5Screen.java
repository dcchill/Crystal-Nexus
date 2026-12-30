package net.crystalnexus.client.gui;

import net.neoforged.neoforge.network.PacketDistributor;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.GuiGraphics;

import net.crystalnexus.world.inventory.MultiblockGuiPage5Menu;
import net.crystalnexus.network.MultiblockGuiPage5ButtonMessage;
import net.crystalnexus.init.CrystalnexusModScreens;

import com.mojang.blaze3d.systems.RenderSystem;

public class MultiblockGuiPage5Screen extends AbstractContainerScreen<MultiblockGuiPage5Menu> implements CrystalnexusModScreens.ScreenAccessor {
	private final Level world;
	private final int x, y, z;
	private final Player entity;
	private boolean menuStateUpdateActive = false;
	private final MultiblockStructurePreview structurePreview = new MultiblockStructurePreview("zero_point_v2");
	ImageButton imagebutton_tab_dark;
	ImageButton imagebutton_tab_dark1;
	ImageButton imagebutton_tab_dark2;
	ImageButton imagebutton_tab_dark3;
	ImageButton imagebutton_tab_dark4;

	public MultiblockGuiPage5Screen(MultiblockGuiPage5Menu container, Inventory inventory, Component text) {
		super(container, inventory, text);
		this.world = container.world;
		this.x = container.x;
		this.y = container.y;
		this.z = container.z;
		this.entity = container.entity;
		this.imageWidth = 320;
		this.imageHeight = 166;
	}

	@Override
	public void updateMenuState(int elementType, String name, Object elementState) {
		menuStateUpdateActive = true;
		menuStateUpdateActive = false;
	}

	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
		super.render(guiGraphics, mouseX, mouseY, partialTicks);
		this.renderTooltip(guiGraphics, mouseX, mouseY);
		this.structurePreview.renderHoverTooltip(guiGraphics, this.font, this.world.registryAccess(), this.leftPos, this.topPos, mouseX, mouseY);
	}

	@Override
	protected void renderBg(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) {
		RenderSystem.setShaderColor(1, 1, 1, 1);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		guiGraphics.blit(ResourceLocation.parse("crystalnexus:textures/screens/multiblock_gui_page_1_overlay.png"), this.leftPos + 0, this.topPos + 0, 0, 0, 330, 166, 330, 166);
		guiGraphics.blit(ResourceLocation.parse("crystalnexus:textures/screens/tab.png"), this.leftPos + 252, this.topPos + -23, 0, 0, 32, 26, 32, 26);
		this.structurePreview.render(guiGraphics, this.font, this.world.registryAccess(), this.leftPos, this.topPos, mouseX, mouseY);
		RenderSystem.disableBlend();
	}

	@Override
	public boolean keyPressed(int key, int b, int c) {
		if (key == 256) {
			this.minecraft.player.closeContainer();
			return true;
		}
		return super.keyPressed(key, b, c);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (this.structurePreview.mouseClicked(mouseX, mouseY, button, this.world.registryAccess(), this.leftPos, this.topPos)) {
			return true;
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
		if (this.structurePreview.mouseDragged(mouseX, mouseY, button)) {
			return true;
		}
		return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		if (this.structurePreview.mouseReleased(mouseX, mouseY, button)) {
			return true;
		}
		return super.mouseReleased(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
		if (this.structurePreview.mouseScrolled(mouseX, mouseY, deltaY, this.world.registryAccess(), this.leftPos, this.topPos)) {
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, deltaX, deltaY);
	}

	@Override
	protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int color = 0xFF3D5368;
        guiGraphics.drawString(font, "Zero Point", 141, 7, 0xFF25A9CC, false);
        guiGraphics.drawString(font, "49 x 49 x 49 containment", 141, 23, color, false);
        guiGraphics.drawString(font, net.crystalnexus.multiblock.ZeroPointLayout.blocks().size() + " structural blocks", 141, 36, color, false);
        guiGraphics.drawString(font, "4 Stellar Stabilizer Assemblies", 141, 49, color, false);
        guiGraphics.drawString(font, "1 fresh Zero Star", 141, 62, color, false);
        guiGraphics.drawString(font, "Startup: 4 billion FE", 141, 75, color, false);
        guiGraphics.drawString(font, "4 energy outputs / 2 inputs", 141, 88, color, false);
        guiGraphics.drawString(font, "16,384,000 FE/t total", 141, 101, color, false);
        guiGraphics.drawString(font, "See JEI for materials and layers.", 141, 123, color, false);
	}

	@Override
	public void init() {
		super.init();
		imagebutton_tab_dark = new ImageButton(this.leftPos + 219, this.topPos + -23, 32, 26,
				new WidgetSprites(ResourceLocation.parse("crystalnexus:textures/screens/tab_orepro_dark.png"), ResourceLocation.parse("crystalnexus:textures/screens/tab_orepro.png")), e -> {
					int x = MultiblockGuiPage5Screen.this.x;
					int y = MultiblockGuiPage5Screen.this.y;
					if (true) {
						PacketDistributor.sendToServer(new MultiblockGuiPage5ButtonMessage(2, x, y, z));
						MultiblockGuiPage5ButtonMessage.handleButtonAction(entity, 2, x, y, z);
					}
				}) {
			@Override
			public void renderWidget(GuiGraphics guiGraphics, int x, int y, float partialTicks) {
				guiGraphics.blit(sprites.get(isActive(), isHoveredOrFocused()), getX(), getY(), 0, 0, width, height, width, height);
			}
		};
		this.addRenderableWidget(imagebutton_tab_dark);
		imagebutton_tab_dark1 = new ImageButton(this.leftPos + 186, this.topPos + -23, 32, 26,
				new WidgetSprites(ResourceLocation.parse("crystalnexus:textures/screens/tab_ultimasmelter_dark.png"), ResourceLocation.parse("crystalnexus:textures/screens/tab_ultimasmelter.png")), e -> {
					int x = MultiblockGuiPage5Screen.this.x;
					int y = MultiblockGuiPage5Screen.this.y;
					if (true) {
						PacketDistributor.sendToServer(new MultiblockGuiPage5ButtonMessage(3, x, y, z));
						MultiblockGuiPage5ButtonMessage.handleButtonAction(entity, 3, x, y, z);
					}
				}) {
			@Override
			public void renderWidget(GuiGraphics guiGraphics, int x, int y, float partialTicks) {
				guiGraphics.blit(sprites.get(isActive(), isHoveredOrFocused()), getX(), getY(), 0, 0, width, height, width, height);
			}
		};
		this.addRenderableWidget(imagebutton_tab_dark1);
		imagebutton_tab_dark2 = new ImageButton(this.leftPos + 153, this.topPos + -23, 32, 26,
				new WidgetSprites(ResourceLocation.parse("crystalnexus:textures/screens/tab_reaction_dark.png"), ResourceLocation.parse("crystalnexus:textures/screens/tab_reaction.png")), e -> {
					int x = MultiblockGuiPage5Screen.this.x;
					int y = MultiblockGuiPage5Screen.this.y;
					if (true) {
						PacketDistributor.sendToServer(new MultiblockGuiPage5ButtonMessage(4, x, y, z));
						MultiblockGuiPage5ButtonMessage.handleButtonAction(entity, 4, x, y, z);
					}
				}) {
			@Override
			public void renderWidget(GuiGraphics guiGraphics, int x, int y, float partialTicks) {
				guiGraphics.blit(sprites.get(isActive(), isHoveredOrFocused()), getX(), getY(), 0, 0, width, height, width, height);
			}
		};
		this.addRenderableWidget(imagebutton_tab_dark2);
		imagebutton_tab_dark3 = new ImageButton(this.leftPos + 120, this.topPos + -23, 32, 26,
				new WidgetSprites(ResourceLocation.parse("crystalnexus:textures/screens/tab_reactor_dark.png"), ResourceLocation.parse("crystalnexus:textures/screens/tab_reactor.png")), e -> {
					int x = MultiblockGuiPage5Screen.this.x;
					int y = MultiblockGuiPage5Screen.this.y;
					if (true) {
						PacketDistributor.sendToServer(new MultiblockGuiPage5ButtonMessage(5, x, y, z));
						MultiblockGuiPage5ButtonMessage.handleButtonAction(entity, 5, x, y, z);
					}
				}) {
			@Override
			public void renderWidget(GuiGraphics guiGraphics, int x, int y, float partialTicks) {
				guiGraphics.blit(sprites.get(isActive(), isHoveredOrFocused()), getX(), getY(), 0, 0, width, height, width, height);
			}
		};
		this.addRenderableWidget(imagebutton_tab_dark3);
		imagebutton_tab_dark4 = new ImageButton(this.leftPos + 285, this.topPos + -23, 32, 26,
				new WidgetSprites(ResourceLocation.parse("crystalnexus:textures/screens/tab_blueprint_dark.png"), ResourceLocation.parse("crystalnexus:textures/screens/tab_blueprint.png")), e -> {
					int x = MultiblockGuiPage5Screen.this.x;
					int y = MultiblockGuiPage5Screen.this.y;
					if (true) {
						PacketDistributor.sendToServer(new MultiblockGuiPage5ButtonMessage(6, x, y, z));
						MultiblockGuiPage5ButtonMessage.handleButtonAction(entity, 6, x, y, z);
					}
				}) {
			@Override
			public void renderWidget(GuiGraphics guiGraphics, int x, int y, float partialTicks) {
				guiGraphics.blit(sprites.get(isActive(), isHoveredOrFocused()), getX(), getY(), 0, 0, width, height, width, height);
			}
		};
		this.addRenderableWidget(imagebutton_tab_dark4);
	}
}
