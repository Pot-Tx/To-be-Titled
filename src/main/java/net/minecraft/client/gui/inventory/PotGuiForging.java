package net.minecraft.client.gui.inventory;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.PotContainerForging;
import net.minecraft.inventory.PotSlotForgingMinigame;
import net.minecraft.inventory.Slot;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class PotGuiForging extends GuiContainer
{
    private static final ResourceLocation forgingGuiTextures = new ResourceLocation("textures/gui/container/forging.png");

    public PotGuiForging(InventoryPlayer playerInv, World worldIn)
    {
        this(playerInv, worldIn, BlockPos.ORIGIN);
    }

    public PotGuiForging(InventoryPlayer playerInv, World worldIn, BlockPos blockPosition)
    {
        super(new PotContainerForging(playerInv, worldIn, blockPosition, 0));
    }

    protected boolean isMouseOverSlot(Slot slotIn, int mouseX, int mouseY)
    {
        return slotIn instanceof PotSlotForgingMinigame ? this.isPointInRegion(slotIn.xDisplayPosition, slotIn.yDisplayPosition, 10, 10, mouseX, mouseY) : super.isMouseOverSlot(slotIn, mouseX, mouseY);
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks)
    {
        super.drawScreen(mouseX, mouseY, partialTicks);

        PotSlotForgingMinigame minigameSlot = (PotSlotForgingMinigame) this.inventorySlots.getSlot(42);
        if (this.isMouseOverSlot(minigameSlot, mouseX, mouseY))
        {
            int j = (this.width - this.xSize) / 2;
            int k = (this.height - this.ySize) / 2;
            int j1 = minigameSlot.xDisplayPosition;
            int k1 = minigameSlot.yDisplayPosition;
            this.drawGradientRect(j + j1, k + k1, j + j1 + 10, k + k1 + 10, -2130706433, -2130706433);
        }
    }

    /**
     * Draw the foreground layer for the GuiContainer (everything in front of the items). Args : mouseX, mouseY
     */
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY)
    {
        this.fontRendererObj.drawString(I18n.format("container.forging", new Object[0]), 8, 6, 4210752);
        this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
    }

    /**
     * Args : renderPartialTicks, mouseX, mouseY
     */
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY)
    {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(forgingGuiTextures);
        int i = (this.width - this.xSize) / 2;
        int j = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(i, j, 0, 0, this.xSize, this.ySize);

        this.drawTexturedModalRect(i + 67, j + 34, 176, 0, (int) (70 * ((PotContainerForging)this.inventorySlots).getForgingProgressFloat()), 17);
        PotSlotForgingMinigame minigameSlot = (PotSlotForgingMinigame) this.inventorySlots.getSlot(42);
        if (minigameSlot.xDisplayPosition > 0 && minigameSlot.yDisplayPosition > 0)
        {
            this.drawTexturedModalRect(i + minigameSlot.xDisplayPosition - 4, j + minigameSlot.yDisplayPosition - 4, 176, 17, 18, 18);
        }
    }
}
