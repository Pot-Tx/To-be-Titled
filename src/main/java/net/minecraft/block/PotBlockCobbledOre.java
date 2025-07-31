package net.minecraft.block;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class PotBlockCobbledOre extends PotBlockCobblestone
{
    private PotBlockOre.EnumOreType oreType;

    public PotBlockOre.EnumOreType getOreType()
    {
        return oreType;
    }

    public void setOreType(PotBlockOre.EnumOreType oreType)
    {
        this.oreType = oreType;
    }

    public void dropBlockAsItemWithChance(World worldIn, BlockPos pos, IBlockState state, float chance, int fortune, EnumFacing facing)
    {
        if (!worldIn.isRemote)
        {
            int i = this.quantityDroppedWithBonus(fortune, worldIn.rand);
            int k = MathHelper.floor_float((float) i / (float) (i - worldIn.rand.nextInt(Math.max(1, fortune + 1))));

            for (int j = 0; j < i; ++j)
            {
                if (worldIn.rand.nextFloat() <= chance)
                {
                    Item item = this.getItemDropped(state, worldIn.rand, fortune);
                    Item rawOre = this.oreType.getRawOre();

                    if (item != null)
                    {
                        if (j < k)
                        {
                            spawnAsEntity(worldIn, pos, new ItemStack(rawOre, 1, this == Blocks.cobbled_lapis_ore ? EnumDyeColor.BLUE.getDyeDamage() : 0), facing);
                        }
                        else
                        {
                            spawnAsEntity(worldIn, pos, new ItemStack(item, 1, this.damageDropped(state, fortune)), facing);
                        }
                    }
                }
            }
        }
    }

    public EnumWorldBlockLayer getBlockLayer()
    {
        return EnumWorldBlockLayer.CUTOUT_MIPPED;
    }
}
