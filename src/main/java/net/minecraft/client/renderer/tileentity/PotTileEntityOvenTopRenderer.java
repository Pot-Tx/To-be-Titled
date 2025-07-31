package net.minecraft.client.renderer.tileentity;

import net.minecraft.block.PotBlockOvenTop;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.tileentity.PotTileEntityOvenTop;

public class PotTileEntityOvenTopRenderer extends TileEntitySpecialRenderer<PotTileEntityOvenTop>
{
    public void renderTileEntityAt(PotTileEntityOvenTop te, double x, double y, double z, float partialTicks, int destroyStage)
    {
        if (te.getCookedStack() != null)
        {
            float angle = 0.0F;
            IBlockState state = te.getWorld().getBlockState(te.getPos());
            if (state.getBlock() instanceof PotBlockOvenTop)
            {
                switch (state.getValue(PotBlockOvenTop.FACING))
                {
                    case NORTH:
                        angle = 180F;
                        break;

                    case SOUTH:
                        angle = 0.0F;
                        break;

                    case WEST:
                        angle = 90F;
                        break;

                    case EAST:
                        angle = 270F;
                        break;
                }
            }

            EntityItem entityItem = new EntityItem(te.getWorld(), x, y, z, te.getCookedStack());
            GlStateManager.pushMatrix();
            GlStateManager.translate((float)x + 0.5F, (float)y + 0.25F, (float)z + 0.5F);
            GlStateManager.scale(0.5F, 0.5F, 0.5F);
            GlStateManager.rotate(angle, 0.0F, 1.0F, 0.0F);
            RenderHelper.enableStandardItemLighting();
            Minecraft.getMinecraft().getRenderItem().renderItem(entityItem.getEntityItem(), ItemCameraTransforms.TransformType.FIXED);
            RenderHelper.disableStandardItemLighting();
            GlStateManager.popMatrix();
        }
    }
}
