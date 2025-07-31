package net.minecraft.client.renderer.tileentity;

import net.minecraft.block.PotBlockCampfire;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.tileentity.PotTileEntityCampfire;

public class PotTileEntityCampfireRenderer extends TileEntitySpecialRenderer<PotTileEntityCampfire>
{
    public void renderTileEntityAt(PotTileEntityCampfire te, double x, double y, double z, float partialTicks, int destroyStage)
    {
        if (te.getCookedStack() != null)
        {
            float angle = 0.0F;
            float dx = 0.0F;
            float dz = 0.0F;
            IBlockState state = te.getWorld().getBlockState(te.getPos());
            if (state.getBlock() instanceof PotBlockCampfire)
            {
                switch (state.getValue(PotBlockCampfire.FACING))
                {
                    case NORTH:
                        angle = 90F;
                        dz = -1.0F / 32F;
                        break;

                    case SOUTH:
                        angle = 270F;
                        dz = 1.0F / 32F;
                        break;

                    case WEST:
                        angle = 0.0F;
                        dx = -1.0F / 32F;
                        break;

                    case EAST:
                        angle = 180F;
                        dx = 1.0F / 32F;
                        break;
                }
            }

            EntityItem entityItem = new EntityItem(te.getWorld(), x, y, z, te.getCookedStack());
            GlStateManager.pushMatrix();
            GlStateManager.translate((float)x + 0.5F + dx, (float)y + 0.8125F, (float)z + 0.5F + dz);
            GlStateManager.scale(0.5F, 0.5F, 0.5F);
            GlStateManager.rotate(angle, 0.0F, 1.0F, 0.0F);
            RenderHelper.enableStandardItemLighting();
            Minecraft.getMinecraft().getRenderItem().renderItem(entityItem.getEntityItem(), ItemCameraTransforms.TransformType.FIXED);
            RenderHelper.disableStandardItemLighting();
            GlStateManager.popMatrix();
        }
    }
}
