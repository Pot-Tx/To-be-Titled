package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotItemLoosePile;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

import java.util.Random;

public class BlockGravel extends BlockFalling
{
    public BlockGravel()
    {
        super(Material.ground, MapColor.stoneColor);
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
        return PotItemLoosePile.EnumType.GRAVEL.getMetadata();
    }

    public void dropBlockAsItemWithChance(World worldIn, BlockPos pos, IBlockState state, float chance, int fortune, EnumFacing facing)
    {
        if (!worldIn.isRemote)
        {
            int i = this.quantityDroppedWithBonus(fortune, worldIn.rand);

            for (int j = 0; j < i; ++j)
            {
                if (worldIn.rand.nextFloat() <= chance)
                {
                    Item item = this.getItemDropped(state, worldIn.rand, fortune);

                    if (item != null)
                    {
                        if (worldIn.rand.nextInt(64) < 1 + fortune)
                        {
                            spawnAsEntity(worldIn, pos, new ItemStack(Items.flint), facing);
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

    /**
     * Get the MapColor for this Block and the given BlockState
     */
    public MapColor getMapColor(IBlockState state)
    {
        return MapColor.stoneColor;
    }
}
