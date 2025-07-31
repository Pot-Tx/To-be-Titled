package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotItemLoosePile;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.Random;

public class PotBlockClayOre extends BlockFalling
{
    protected PotBlockClayOre()
    {
        super(Material.clay);
        this.setHardness(0.6F);
        this.setStepSound(soundTypeGravel);
        this.setCreativeTab(CreativeTabs.tabBlock);
    }

    public int quantityDropped(Random random)
    {
        return 6;
    }

    public int quantityDroppedWithBonus(int fortune, Random random)
    {
        return fortune > 0 ? 8 : this.quantityDropped(random);
    }

    public Item getItemDropped(IBlockState state, Random rand, int fortune)
    {
        return Items.loose_pile;
    }

    public int damageDropped(IBlockState state, int fortune)
    {
        return PotItemLoosePile.EnumType.DIRT.getMetadata();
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

                    if (item != null)
                    {
                        if (j < k)
                        {
                            spawnAsEntity(worldIn, pos, new ItemStack(Items.clay_ball), facing);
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
}
