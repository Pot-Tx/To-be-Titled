package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.tileentity.PotTileEntityPowerBank;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class PotBlockPowerBank extends Block implements ITileEntityProvider
{
    public static final PropertyInteger LEVEL = PropertyInteger.create("level", 0, 15);
    private final int capacity;
    private static boolean keepTileEntity = false;

    public PotBlockPowerBank(Material blockMaterialIn, MapColor blockMapColorIn, int capacity)
    {
        super(blockMaterialIn, blockMapColorIn);
        this.setDefaultState(this.getBlockState().getBaseState().withProperty(LEVEL, 0));
        this.capacity = capacity;
    }

    public TileEntity createNewTileEntity(World worldIn, int meta)
    {
        return new PotTileEntityPowerBank(this.capacity);
    }

    public int tickRate(World worldIn)
    {
        return 4;
    }

    public void onBlockAdded(World worldIn, BlockPos pos, IBlockState state)
    {
        super.onBlockAdded(worldIn, pos, state);
        worldIn.scheduleUpdate(pos, this, this.tickRate(worldIn));
    }

    public void breakBlock(World worldIn, BlockPos pos, IBlockState state)
    {
        super.breakBlock(worldIn, pos, state);
        if (!keepTileEntity)
        {
            worldIn.removeTileEntity(pos);
        }
    }

    public Item getItem(World worldIn, BlockPos pos)
    {
        return Item.getItemFromBlock(Blocks.redstone_block);
    }

    public Item getItemDropped(IBlockState state, Random rand, int fortune)
    {
        return Item.getItemFromBlock(Blocks.redstone_block);
    }

    public void onNeighborBlockChange(World worldIn, BlockPos pos, IBlockState state, Block neighborBlock)
    {
        if (!worldIn.isRemote && worldIn.isBlockPowered(pos))
        {
            worldIn.scheduleUpdate(pos, this, this.tickRate(worldIn));
        }
    }

    public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
    {
        if (!worldIn.isRemote && worldIn.isBlockPowered(pos))
        {
            if (worldIn.getTileEntity(pos) != null && worldIn.getTileEntity(pos) instanceof PotTileEntityPowerBank)
            {
                PotTileEntityPowerBank tileEntityPowerBank = (PotTileEntityPowerBank) worldIn.getTileEntity(pos);
                int level = worldIn.getBlockPoweredLevel(pos);
                tileEntityPowerBank.storeInGroup((level / 16) + (rand.nextInt(16) < level % 16 ? 1 : 0));
                worldIn.scheduleUpdate(pos, this.updateState(worldIn, pos), this.tickRate(worldIn));
            }
        }
    }

    public Block updateState(World worldIn, BlockPos pos)
    {
        IBlockState state = worldIn.getBlockState(pos);
        int powerLevel = this.calculatePowerLevel(worldIn, pos);
        Block block = powerLevel < 8 ? Blocks.redstone_block : Blocks.lit_redstone_block;
        if (powerLevel != state.getValue(LEVEL))
        {
            keepTileEntity = true;
            worldIn.setBlockState(pos, block.getDefaultState().withProperty(LEVEL, powerLevel));
            keepTileEntity = false;
        }
        return block;
    }

    public int calculatePowerLevel(World worldIn, BlockPos pos)
    {
        if (worldIn.getTileEntity(pos) != null && worldIn.getTileEntity(pos) instanceof PotTileEntityPowerBank)
        {
            PotTileEntityPowerBank tileEntityPowerBank = (PotTileEntityPowerBank) worldIn.getTileEntity(pos);
            return MathHelper.clamp_int(15 * tileEntityPowerBank.getPower() / this.capacity, 0, 15);
        }
        return 0;
    }

    public int colorMultiplier(IBlockAccess worldIn, BlockPos pos, int renderPass)
    {
        IBlockState iblockstate = worldIn.getBlockState(pos);
        return iblockstate.getBlock() != this ? super.colorMultiplier(worldIn, pos, renderPass) : this.colorMultiplier(((Integer)iblockstate.getValue(LEVEL)));
    }

    private int colorMultiplier(int powerLevel)
    {
        float f = (float)powerLevel / 15.0F;
        float f1 = f * 0.6F + 0.4F;

        if (powerLevel == 0)
        {
            f1 = 0.3F;
        }

        float f2 = f * f * 0.7F - 0.5F;
        float f3 = f * f * 0.6F - 0.7F;

        if (f2 < 0.0F)
        {
            f2 = 0.0F;
        }

        if (f3 < 0.0F)
        {
            f3 = 0.0F;
        }

        int i = MathHelper.clamp_int((int)(f1 * 255.0F), 0, 255);
        int j = MathHelper.clamp_int((int)(f2 * 255.0F), 0, 255);
        int k = MathHelper.clamp_int((int)(f3 * 255.0F), 0, 255);
        return -16777216 | i << 16 | j << 8 | k;
    }

    public int getRenderColor(IBlockState state)
    {
        return -12582912;
    }

    public IBlockState getStateFromMeta(int meta)
    {
        return this.getDefaultState().withProperty(LEVEL, meta);
    }

    /**
     * Convert the BlockState into the correct metadata value
     */
    public int getMetaFromState(IBlockState state)
    {
        return state.getValue(LEVEL);
    }

    protected BlockState createBlockState()
    {
        return new BlockState(this, new IProperty[] {LEVEL});
    }
}
