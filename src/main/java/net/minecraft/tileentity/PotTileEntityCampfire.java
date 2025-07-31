package net.minecraft.tileentity;

import net.minecraft.block.Block;
import net.minecraft.block.PotBlockCampfire;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotItemWoodenStick;
import net.minecraft.item.crafting.PotCampfireRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.util.*;
import net.minecraft.world.World;

public class PotTileEntityCampfire extends TileEntity implements ITickable
{
    private boolean hasRack;
    private boolean isLit;
    private ItemStack cookedStack;
    private int burnTime;
    private int prevBurnTime;
    private int cookTime;
    private int neededCookTime;

    public void readFromNBT(NBTTagCompound compound)
    {
        super.readFromNBT(compound);

        this.hasRack = compound.getBoolean("hasRack");
        this.isLit = compound.getBoolean("isLit");
        this.burnTime = compound.getShort("BurnTime");
        this.cookTime = compound.getShort("CookTime");

        NBTTagCompound itemCompound = (NBTTagCompound) compound.getTag("Item");
        this.cookedStack = ItemStack.loadItemStackFromNBT(itemCompound);

        this.neededCookTime = this.cookedStack == null ? 0 : PotCampfireRecipes.getInstance().getCookTime(this.cookedStack);
    }

    public void writeToNBT(NBTTagCompound compound)
    {
        super.writeToNBT(compound);

        compound.setBoolean("hasRack", this.hasRack);
        compound.setBoolean("isLit", this.isLit);
        compound.setShort("BurnTime", (short)this.burnTime);
        compound.setShort("CookTime", (short)this.cookTime);

        NBTTagCompound itemCompound = new NBTTagCompound();
        if (this.cookedStack != null)
        {
            this.cookedStack.writeToNBT(itemCompound);
        }
        compound.setTag("Item", itemCompound);
    }

    public Packet getDescriptionPacket()
    {
        NBTTagCompound nbttagcompound = new NBTTagCompound();
        this.writeToNBT(nbttagcompound);
        return new S35PacketUpdateTileEntity(this.pos, 7, nbttagcompound);
    }

    public void update()
    {
        boolean shouldUpdateBlock = false;
        this.prevBurnTime = this.burnTime;

        if (this.burnTime > 0 && this.isLit)
        {
            --this.burnTime;

            if (burnTime > 7300)
            {
                --this.burnTime;
            }

            if (this.isCooking())
            {
                ++this.cookTime;

                if (this.cookTime > neededCookTime)
                {
                    this.cookItem();
                    this.cookTime = 0;
                    this.neededCookTime = PotCampfireRecipes.getInstance().getCookTime(this.cookedStack);

                    shouldUpdateBlock = true;
                }
            }

            if (this.worldObj.getGameRules().getBoolean("doFireTick"))
            {
                int i = this.worldObj.rand.nextInt(3);

                if (i > 0)
                {
                    BlockPos blockpos = pos;

                    for (int j = 0; j < i; ++j)
                    {
                        blockpos = blockpos.add(this.worldObj.rand.nextInt(3) - 1, 1, this.worldObj.rand.nextInt(3) - 1);
                        Block block = this.worldObj.getBlockState(blockpos).getBlock();

                        if (block.getMaterial() == Material.air)
                        {
                            if (this.canNeighborCatchFire(this.worldObj, blockpos))
                            {
                                this.worldObj.setBlockState(blockpos, Blocks.fire.getDefaultState());
                                break;
                            }
                        }
                        else if (block.getMaterial().blocksMovement())
                        {
                            break;
                        }
                    }
                }
                else
                {
                    for (int k = 0; k < 3; ++k)
                    {
                        BlockPos blockpos1 = pos.add(this.worldObj.rand.nextInt(3) - 1, 0, this.worldObj.rand.nextInt(3) - 1);

                        if (this.worldObj.isAirBlock(blockpos1.up()) && this.worldObj.getBlockState(blockpos1).getBlock().getMaterial().getCanBurn())
                        {
                            this.worldObj.setBlockState(blockpos1.up(), Blocks.fire.getDefaultState());
                        }
                    }
                }
            }

            if (this.worldObj.isRainingAt(this.pos) && this.worldObj.rand.nextInt(640) == 0)
            {
                this.isLit = false;
                PotBlockCampfire.setState(false, this.worldObj, this.pos);
            }
        }
        else
        {
            if (this.cookTime > 0)
            {
                this.cookTime = 0;
            }

            if (this.isLit && this.worldObj.getBlockState(this.pos).getBlock() == Blocks.lit_campfire)
            {
                this.isLit = false;
                PotBlockCampfire.setState(false, this.worldObj, this.pos);
            }
        }

        for (EntityItem entityItem : this.worldObj.getEntitiesWithinAABB(EntityItem.class, new AxisAlignedBB(this.pos.getX() + 0.125F, this.pos.getY() + 0.0F, this.pos.getZ() + 0.125F, this.pos.getX() + 0.875F, this.pos.getY() + 0.25F, this.pos.getZ() + 0.875F)))
        {
            ItemStack stack = entityItem.getEntityItem();
            if (PotCampfireRecipes.getInstance().getBurnTime(stack) > 0)
            {
                while (entityItem.getEntityItem().stackSize > 0 && this.burnTime < 9700)
                {
                    this.burnTime += PotCampfireRecipes.getInstance().getBurnTime(stack);
                    --entityItem.getEntityItem().stackSize;
                }

                if (entityItem.getEntityItem().stackSize == 0)
                {
                    entityItem.setDead();
                }
            }
        }

        if (getFuelLevel(burnTime) != getFuelLevel(prevBurnTime))
        {
            shouldUpdateBlock = true;
        }

        if (this.worldObj.isRemote && shouldUpdateBlock)
        {
            this.worldObj.markBlockForUpdate(this.pos);
        }
    }

    public boolean isCooking()
    {
        return this.cookedStack != null && PotCampfireRecipes.getInstance().getCookedStack(this.cookedStack) != null;
    }

    public void cookItem()
    {
        this.cookedStack = PotCampfireRecipes.getInstance().getCookedStack(this.cookedStack);
    }

    public ItemStack getCookedStack()
    {
        return this.cookedStack;
    }

    public boolean onPlayerInteract(World world, EntityPlayer player, boolean offHand)
    {
        ItemStack heldStack = player.getHeldItem(offHand);
        boolean flag = false;

        if (heldStack != null)
        {
            if (!this.isLit && this.burnTime > 0 && (PotItemWoodenStick.isPlayerHoldingIgniterSet(player, offHand) || heldStack.getItem() == Item.getItemFromBlock(Blocks.torch)))
            {
                return false;
            }
            else if (this.isLit && heldStack.getItem() == Item.getItemFromBlock(Blocks.torch))
            {
                return false;
            }
            else if (!this.hasRack && heldStack.getItem() == Items.stick)
            {
                this.hasRack = true;
                --heldStack.stackSize;

                flag = true;
            }
            else if (PotCampfireRecipes.getInstance().getBurnTime(heldStack) > 0 && this.burnTime < 9700)
            {
                this.burnTime += PotCampfireRecipes.getInstance().getBurnTime(heldStack);
                --heldStack.stackSize;

                flag = true;
            }
            else if (this.hasRack && this.cookedStack == null && PotCampfireRecipes.getInstance().getCookedStack(heldStack) != null)
            {
                this.cookedStack = new ItemStack(heldStack.getItem());
                this.neededCookTime = PotCampfireRecipes.getInstance().getCookTime(heldStack);
                --heldStack.stackSize;

                flag = true;
            }
        }

        if (!flag)
        {
            if (this.cookedStack != null)
            {
                if (!world.isRemote)
                {
                    EntityItem entityitem = new EntityItem(world, pos.getX() + 0.5D, pos.getY() + 0.75D, pos.getZ() + 0.5D, this.cookedStack);
                    world.spawnEntityInWorld(entityitem);
                }
                this.cookedStack = null;

                flag = true;
            }
            else if (this.hasRack)
            {
                if (!world.isRemote)
                {
                    EntityItem entityitem = new EntityItem(world, pos.getX() + 0.5D, pos.getY() + 0.75D, pos.getZ() + 0.5D, new ItemStack(Items.stick));
                    world.spawnEntityInWorld(entityitem);
                }
                this.hasRack = false;

                flag = true;
            }
        }

        if (flag)
        {
            if (world.isRemote)
            {
                world.markBlockForUpdate(pos);
            }
            return true;
        }
        return false;
    }

    public boolean onLit()
    {
        if (!this.isLit && this.burnTime > 0 && this.worldObj.getBlockState(this.pos).getBlock() == Blocks.campfire)
        {
            this.worldObj.playSound(this.pos.getX() + 0.5D, this.pos.getY(), this.pos.getZ() + 0.5D, "mob.ghast.fireball", 0.5F, 0.25F + this.worldObj.rand.nextFloat() * 0.5F, false);
            this.isLit = true;
            PotBlockCampfire.setState(true, this.worldObj, this.pos);

            return true;
        }

        return false;
    }

    public int getFuelLevel()
    {
        return MathHelper.clamp_int((this.burnTime + 2300) / 2400, 0, 4);
    }

    private static int getFuelLevel(int burnTime)
    {
        return MathHelper.clamp_int((burnTime + 2300) / 2400, 0, 4);
    }

    public boolean hasRack()
    {
        return this.hasRack;
    }

    private boolean canNeighborCatchFire(World worldIn, BlockPos pos)
    {
        for (EnumFacing enumfacing : EnumFacing.values())
        {
            if (worldIn.getBlockState(pos.offset(enumfacing)).getBlock().getMaterial().getCanBurn())
            {
                return true;
            }
        }
        return false;
    }
}
