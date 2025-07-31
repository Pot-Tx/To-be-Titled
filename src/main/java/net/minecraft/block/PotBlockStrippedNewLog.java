package net.minecraft.block;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class PotBlockStrippedNewLog extends BlockNewLog
{
    public PotBlockStrippedNewLog()
    {
        super();
        this.setHardness(1.0F);
    }

    public boolean isOpaqueCube()
    {
        return false;
    }

    public boolean isFullCube()
    {
        return false;
    }

    protected boolean canSilkHarvest()
    {
        return false;
    }

    public void setBlockBoundsBasedOnState(IBlockAccess worldIn, BlockPos pos)
    {
        IBlockState state = worldIn.getBlockState(pos);
        switch (state.getValue(BlockOldLog.LOG_AXIS))
        {
            case X:
                this.setBlockBounds(0.0F, 0.0625F, 0.0625F, 1.0F, 0.9375F, 0.9375F);
                break;

            case Y:
                this.setBlockBounds(0.0625F, 0.0F, 0.0625F, 0.9375F, 1.0F, 0.9375F);
                break;

            case Z:
                this.setBlockBounds(0.0625F, 0.0625F, 0.0F, 0.9375F, 0.9375F, 1.0F);
                break;

            case NONE:
                this.setBlockBounds(0.0625F, 0.0625F, 0.0625F, 0.9375F, 0.9375F, 0.9375F);
                break;
        }
    }

    public int damageDropped(IBlockState state, int fortune)
    {
        return super.damageDropped(state, fortune);
    }

    public Item getItemDropped(IBlockState state, Random rand, int fortune)
    {
        return Items.lumber;
    }

    public int quantityDropped(Random random)
    {
        return 4;
    }

    public int quantityDroppedWithBonus(int fortune, Random random)
    {
        return this.quantityDropped(random) + random.nextInt(Math.max(1, fortune * 2 + 1));
    }

    public void dropBlockAsItemWithChance(World worldIn, BlockPos pos, IBlockState state, float chance, int fortune, EnumFacing facing)
    {
        if (!worldIn.isRemote)
        {
            int i = this.quantityDroppedWithBonus(fortune, worldIn.rand);
            if (this.getSucceeder(state).getBlock() == Blocks.air)
            {
                i += this.quantityDroppedWithBonus(fortune, worldIn.rand);
            }

            for (int j = 0; j < i; ++j)
            {
                if (worldIn.rand.nextFloat() <= chance)
                {
                    Item item = state.getValue(CHOPPABLE) || fortune < 0 ? Items.saw_dust : this.getItemDropped(state, worldIn.rand, fortune);
                    int meta = item == Items.saw_dust ? 0 : this.damageDropped(state, fortune);

                    if (item != null)
                    {
                        spawnAsEntity(worldIn, pos, new ItemStack(item, 1, meta), facing);
                    }
                }
            }
        }
    }

    public IBlockState getSucceeder(IBlockState state)
    {
        return state.getValue(CHOPPABLE) ? Blocks.chopped_log2.getDefaultState().withProperty(VARIANT, state.getValue(VARIANT)).withProperty(LOG_AXIS, state.getValue(LOG_AXIS)).withProperty(BlockLog.CHOPPABLE, state.getValue(BlockLog.CHOPPABLE)) : Blocks.air.getDefaultState();
    }
}
