package net.minecraft.client.multiplayer;

import net.minecraft.block.Block;
import net.minecraft.block.PotBlockOvenBottom;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.*;
import net.minecraft.network.play.client.*;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;

public class PlayerControllerMP
{
    /** The Minecraft instance. */
    private final Minecraft mc;
    private final NetHandlerPlayClient netClientHandler;
    private BlockPos currentBlock = new BlockPos(-1, -1, -1);
    private Entity currentEntity;

    /**
     * Tick counter, when it hits 4 it resets back to 0 and plays the step sound
     */
    private int stepSoundTickCounter;

    /** Current game type for the player */
    private WorldSettings.GameType currentGameType = WorldSettings.GameType.SURVIVAL;

    /** Index of the current item held by the player in the inventory hotbar */
    private int currentPlayerItem;

    private int currentPlayerItemOffhand;

    private boolean currentPlayerUsingOffhand;

    /** New: Countdown for block activation, prevents chat abuse. */
    private int blockActivationCounter;

    public PlayerControllerMP(Minecraft mcIn, NetHandlerPlayClient netHandler)
    {
        this.mc = mcIn;
        this.netClientHandler = netHandler;

        this.blockActivationCounter = 0;
        this.stepSoundTickCounter = 0;
    }

    /**
     * Sets player capabilities depending on current gametype. params: player
     *  
     * @param player The player's instance
     */
    public void setPlayerCapabilities(EntityPlayer player)
    {
        this.currentGameType.configurePlayerCapabilities(player.capabilities);
    }

    /**
     * None
     */
    public boolean isSpectator()
    {
        return this.currentGameType == WorldSettings.GameType.SPECTATOR;
    }

    /**
     * Sets the game type for the player.
     *  
     * @param type The GameType to set
     */
    public void setGameType(WorldSettings.GameType type)
    {
        this.currentGameType = type;
        this.currentGameType.configurePlayerCapabilities(this.mc.thePlayer.capabilities);
    }

    /**
     * Flips the player around.
     */
    public void flipPlayer(EntityPlayer playerIn)
    {
        playerIn.rotationYaw = -180.0F;
    }

    public boolean shouldDrawHUD()
    {
        return this.currentGameType.isSurvivalOrAdventure();
    }

    public boolean onPlayerHitBlock(BlockPos posBlock, EnumFacing directionFacing, boolean offHand)
    {
        this.syncCurrentPlayItem();

        if (this.currentGameType.isAdventure())
        {
            if (this.currentGameType == WorldSettings.GameType.SPECTATOR)
            {
                return false;
            }

            if (!this.mc.thePlayer.isAllowEdit())
            {
                Block block = this.mc.theWorld.getBlockState(posBlock).getBlock();
                ItemStack itemstack = this.mc.thePlayer.getHeldItem(offHand);

                if (itemstack == null)
                {
                    return false;
                }

                if (!itemstack.canDestroy(block))
                {
                    return false;
                }
            }
        }

        if (!this.mc.theWorld.getWorldBorder().contains(posBlock))
        {
            return false;
        }
        else if (this.currentGameType.isCreative() && this.mc.theWorld.getWorldBorder().contains(posBlock))
        {
            this.mc.thePlayer.setUsingOffhand(offHand);
            this.syncCurrentPlayItem();
            this.netClientHandler.addToSendQueue(new PotCPacketPlayerDig(PotCPacketPlayerDig.Action.HIT_BLOCK_CREATIVE,  posBlock, Float.MAX_VALUE, directionFacing));
            this.mc.thePlayer.tryHitBlock(posBlock, Float.MAX_VALUE, directionFacing, offHand);
            return true;
        }
        else
        {
            Block block = this.mc.theWorld.getBlockState(posBlock).getBlock();

            if (block.getMaterial() == Material.air)
            {
                return false;
            }
            else
            {
                EntityPlayer player = this.mc.thePlayer;
                float damage = player.getToolDigEfficiency(block, offHand);
                player.setUsingOffhand(offHand);
                this.syncCurrentPlayItem();
                this.netClientHandler.addToSendQueue(new PotCPacketPlayerDig(PotCPacketPlayerDig.Action.HIT_BLOCK,  posBlock, damage, directionFacing));
                this.mc.thePlayer.tryHitBlock(posBlock, damage, directionFacing, offHand);

                ItemStack curItem = this.mc.thePlayer.getHeldItem(offHand);
                if (curItem != null && curItem.stackSize == 0)
                {
                    this.mc.thePlayer.destroyCurrentEquippedItem(offHand);
                }
                return true;
            }
        }
    }

    /**
     * player reach distance = 4F
     */
    public float getBlockReachDistance()
    {
        return this.currentGameType.isCreative() ? 5.0F : this.mc.thePlayer.getReachDistance();
    }

    public void updateController()
    {
        this.syncCurrentPlayItem();

        if (this.netClientHandler.getNetworkManager().isChannelOpen())
        {
            this.netClientHandler.getNetworkManager().processReceivedPackets();
        }
        else
        {
            this.netClientHandler.getNetworkManager().checkDisconnected();
        }

        if (this.blockActivationCounter > 0)
        {
            -- this.blockActivationCounter;
        }

        this.updateInteraction();
    }

    /**
     * Syncs the current player item with the server
     */
    private void syncCurrentPlayItem()
    {
        boolean usingOffhand = this.mc.thePlayer.isUsingOffhand();

        int i = this.mc.thePlayer.inventory.currentItem;

        if (i != this.currentPlayerItem || !usingOffhand && this.currentPlayerUsingOffhand)
        {
            this.currentPlayerItem = i;
            this.currentPlayerUsingOffhand = usingOffhand;
            this.netClientHandler.addToSendQueue(new C09PacketHeldItemChange(this.currentPlayerItem, usingOffhand));
        }

        i = this.mc.thePlayer.inventory.currentItemOffhand;

        if (i != this.currentPlayerItemOffhand || usingOffhand && !this.currentPlayerUsingOffhand)
        {
            this.currentPlayerItemOffhand = i;
            this.currentPlayerUsingOffhand = usingOffhand;
            this.netClientHandler.addToSendQueue(new C09PacketHeldItemChange(this.currentPlayerItemOffhand, usingOffhand));
        }
    }

    public boolean onPlayerRightClick(EntityPlayerSP player, WorldClient worldIn, ItemStack heldStack, BlockPos hitPos, EnumFacing side, Vec3 hitVec, boolean offHand)
    {
        float f = (float)(hitVec.xCoord - (double)hitPos.getX());
        float f1 = (float)(hitVec.yCoord - (double)hitPos.getY());
        float f2 = (float)(hitVec.zCoord - (double)hitPos.getZ());
        boolean flag = false;

        if (!this.mc.theWorld.getWorldBorder().contains(hitPos))
        {
            return false;
        }
        else
        {
            if (this.currentGameType != WorldSettings.GameType.SPECTATOR)
            {
                IBlockState iblockstate = worldIn.getBlockState(hitPos);

                boolean isHoldingPlaceableItem = heldStack != null && (heldStack.getItem() instanceof ItemBlock || heldStack.getItem() == Items.bed
                        || heldStack.getItem() instanceof ItemDoor || heldStack.getItem() == Items.item_frame || heldStack.getItem() == Items.water_bucket
                        || heldStack.getItem() == Items.lava_bucket || heldStack.getItem() == Items.flint_and_steel || heldStack.getItem() == Items.dye
                        || heldStack.getItem() == Items.ender_eye || heldStack.getItem() instanceof ItemMinecart || heldStack.getItem() == Item.getItemFromBlock(Blocks.torch)
                        || heldStack.getItem() == Items.redstone);

                if (this.blockActivationCounter == 0 && !(player.isSneaking() && isHoldingPlaceableItem) && iblockstate.getBlock().onBlockActivated(worldIn, hitPos, iblockstate, player, side, f, f1, f2, offHand))
                {
                    flag = true;
                    this.blockActivationCounter = 4;

                    if (offHand)
                    {
                        player.swingItemInteractOffhand();
                    }
                    else
                    {
                        player.swingItemInteract();
                    }

                    this.mc.thePlayer.setUsingOffhand(offHand);
                    this.syncCurrentPlayItem();
                    this.netClientHandler.addToSendQueue(new C08PacketPlayerBlockPlacement(hitPos, side.getIndex(), player.getHeldItem(offHand), f, f1, f2));
                }

                if (!flag && isHoldingPlaceableItem)
                {
                    Item itemblock = heldStack.getItem();

                    if (itemblock instanceof ItemBlock && !((ItemBlock) itemblock).canPlaceBlockOnSide(worldIn, hitPos, side, player, heldStack) && !((ItemBlock) itemblock).hasOtherUses() || this.mc.thePlayer.getAttackCooldown(offHand) > 0 || (!this.mc.thePlayer.isCollidedVertically && this.currentGameType != WorldSettings.GameType.CREATIVE))
                    {
                        return false;
                    }
                    else if (!itemblock.onItemUse(heldStack, player, worldIn, hitPos, side, hitPos.getX(), hitPos.getY(), hitPos.getZ(), offHand))
                    {
                        return false;
                    }
                    else
                    {
                        flag = true;
                        this.blockActivationCounter = 4;

                        if (offHand)
                        {
                            player.swingItemOffhand();
                        }
                        else
                        {
                            player.swingItem();
                        }
                        player.resetAttackCooldown(offHand);

                        this.mc.thePlayer.setUsingOffhand(offHand);
                        this.syncCurrentPlayItem();
                        this.netClientHandler.addToSendQueue(new C08PacketPlayerBlockPlacement(hitPos, side.getIndex(), player.getHeldItem(offHand), f, f1, f2));
                    }
                }
            }

            if (!flag && this.currentGameType != WorldSettings.GameType.SPECTATOR)
            {
                if (heldStack == null || this.mc.thePlayer.getAttackCooldown(offHand) > 0)
                {
                    return false;
                }
                else
                {
                    this.currentBlock = this.mc.objectMouseOver.getBlockPos();
                    boolean flag1;

                    if (this.currentGameType.isCreative())
                    {
                        int i = heldStack.getMetadata();
                        int j = heldStack.stackSize;
                        flag1 = heldStack.onItemUse(player, worldIn, hitPos, side, f, f1, f2, offHand);
                        this.syncCurrentPlayItem();
                        if (flag1 && heldStack.getItem().getItemBlockAction() != PotEnumBlockAction.NONE)
                        {
                            player.setInteractBlockPos(hitPos);
                            this.mc.getNetHandler().addToSendQueue(new PotCPacketPlayerBlockInteraction(hitPos, PotCPacketPlayerBlockInteraction.Status.START));
                        }
                        heldStack.setItemDamage(i);
                        heldStack.stackSize = j;
                    }
                    else
                    {
                        flag1 = heldStack.onItemUse(player, worldIn, hitPos, side, f, f1, f2, offHand);
                        this.syncCurrentPlayItem();
                        if (flag1)
                        {
                            if (heldStack.getItem().getItemBlockAction() != PotEnumBlockAction.NONE)
                            {
                                player.setInteractBlockPos(hitPos);
                                this.mc.getNetHandler().addToSendQueue(new PotCPacketPlayerBlockInteraction(hitPos, PotCPacketPlayerBlockInteraction.Status.START));
                            }
                            else
                            {
                                if (offHand)
                                {
                                    this.mc.thePlayer.swingItemOffhand();
                                }
                                else
                                {
                                    this.mc.thePlayer.swingItem();
                                }
                                this.mc.thePlayer.resetAttackCooldown(offHand);
                            }
                        }
                    }

                    return flag1;
                }
            }
            else
            {
                return true;
            }
        }
    }

    /**
     * Notifies the server of things like consuming food, etc...
     */
    public boolean sendUseItem(EntityPlayer playerIn, World worldIn, ItemStack itemStackIn, boolean offHand)
    {
        if (this.currentGameType == WorldSettings.GameType.SPECTATOR)
        {
            return false;
        }
        else if (this.mc.thePlayer.getAttackCooldown(offHand) == 0)
        {
            int i = itemStackIn.stackSize;
            ItemStack itemstack = itemStackIn.useItemRightClick(worldIn, playerIn, offHand);

            if (itemstack != itemStackIn || itemstack.stackSize != i)
            {
                playerIn.setUsingOffhand(offHand);
                this.syncCurrentPlayItem();
                i = offHand ? playerIn.inventory.currentItemOffhand : playerIn.inventory.currentItem;
                playerIn.inventory.mainInventory[i] = itemstack;

                if (itemstack.stackSize == 0)
                {
                    playerIn.inventory.mainInventory[i] = null;
                    if (itemstack.getItem().requireBothHands())
                    {
                        playerIn.inventory.mainInventory[7 - i] = null;
                    }
                }

                this.mc.thePlayer.resetAttackCooldown(offHand);
                if (offHand)
                {
                    this.mc.thePlayer.swingItemOffhand();
                }
                else
                {
                    this.mc.thePlayer.swingItem();
                }
                this.netClientHandler.addToSendQueue(new C08PacketPlayerBlockPlacement(itemStackIn));
                return true;
            }
            else if (itemstack.getItemUseAction() != EnumAction.NONE)
            {
                if (itemstack.getItemUseAction() == EnumAction.EAT && itemstack.getItem() instanceof ItemFood && !playerIn.canEat(((ItemFood) itemstack.getItem()).isAlwaysEdible()))
                {
                    return false;
                }
                this.syncCurrentPlayItem();
                this.netClientHandler.addToSendQueue(new C08PacketPlayerBlockPlacement(itemStackIn));
                return true;
            }
            else
            {
                return false;
            }
        }
        return false;
    }

    public EntityPlayerSP func_178892_a(World worldIn, StatFileWriter statWriter)
    {
        return new EntityPlayerSP(this.mc, worldIn, this.netClientHandler, statWriter);
    }

    /**
     * Attacks an entity
     */
    public void attackEntity(EntityPlayer playerIn, Entity targetEntity, boolean offHand)
    {
        playerIn.setUsingOffhand(offHand);
        this.syncCurrentPlayItem();
        this.netClientHandler.addToSendQueue(new C02PacketUseEntity(targetEntity, C02PacketUseEntity.Action.ATTACK));

        if (this.currentGameType != WorldSettings.GameType.SPECTATOR)
        {
            playerIn.attackTargetEntityWithCurrentItem(targetEntity, offHand);
        }
    }

    /**
     * Return true when the player rightclick on an entity
     *  
     * @param player The player's instance
     * @param entityIn The entity clicked
     * @param movingObject The object clicked
     */
    public boolean isPlayerRightClickingOnEntity(EntityPlayer player, Entity entityIn, MovingObjectPosition movingObject)
    {
        this.syncCurrentPlayItem();
        Vec3 vec3 = new Vec3(movingObject.hitVec.xCoord - entityIn.posX, movingObject.hitVec.yCoord - entityIn.posY, movingObject.hitVec.zCoord - entityIn.posZ);
        this.netClientHandler.addToSendQueue(new C02PacketUseEntity(entityIn, vec3));
        return this.currentGameType != WorldSettings.GameType.SPECTATOR && entityIn.interactAt(player, vec3);
    }

    /**
     * Handles slot clicks sends a packet to the server.
     */
    public ItemStack windowClick(int windowId, int slotId, int mouseButtonClicked, int mode, EntityPlayer playerIn)
    {
        short short1 = playerIn.openContainer.getNextTransactionID(playerIn.inventory);
        ItemStack itemstack = playerIn.openContainer.slotClick(slotId, mouseButtonClicked, mode, playerIn);
        this.netClientHandler.addToSendQueue(new C0EPacketClickWindow(windowId, slotId, mouseButtonClicked, mode, itemstack, short1));
        return itemstack;
    }

    /**
     * GuiEnchantment uses this during multiplayer to tell PlayerControllerMP to send a packet indicating the
     * enchantment action the player has taken.
     *  
     * @param windowID The ID of the current window
     * @param button The button id (enchantment selected)
     */
    public void sendEnchantPacket(int windowID, int button)
    {
        this.netClientHandler.addToSendQueue(new C11PacketEnchantItem(windowID, button));
    }

    /**
     * Used in PlayerControllerMP to update the server with an ItemStack in a slot.
     */
    public void sendSlotPacket(ItemStack itemStackIn, int slotId)
    {
        if (this.currentGameType.isCreative())
        {
            this.netClientHandler.addToSendQueue(new C10PacketCreativeInventoryAction(slotId, itemStackIn));
        }
    }

    /**
     * Sends a Packet107 to the server to drop the item on the ground
     */
    public void sendPacketDropItem(ItemStack itemStackIn)
    {
        if (this.currentGameType.isCreative() && itemStackIn != null)
        {
            this.netClientHandler.addToSendQueue(new C10PacketCreativeInventoryAction(-1, itemStackIn));
        }
    }

    public void onStoppedUsingItem(EntityPlayer playerIn)
    {
        this.syncCurrentPlayItem();
        this.netClientHandler.addToSendQueue(new C07PacketPlayerDigging(C07PacketPlayerDigging.Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, EnumFacing.DOWN));
        playerIn.stopUsingItem();
    }

    public boolean gameIsSurvivalOrAdventure()
    {
        return this.currentGameType.isSurvivalOrAdventure();
    }

    /**
     * returns true if player is in creative mode
     */
    public boolean isInCreativeMode()
    {
        return this.currentGameType.isCreative();
    }

    /**
     * true for hitting entities far away.
     */
    public boolean extendedReach()
    {
        return this.currentGameType.isCreative();
    }

    /**
     * Checks if the player is riding a horse, used to chose the GUI to open
     */
    public boolean isRidingHorse()
    {
        return this.mc.thePlayer.isRiding() && this.mc.thePlayer.ridingEntity instanceof EntityHorse;
    }

    public boolean isSpectatorMode()
    {
        return this.currentGameType == WorldSettings.GameType.SPECTATOR;
    }

    public WorldSettings.GameType getCurrentGameType()
    {
        return this.currentGameType;
    }

    /** New: Called when the player right-clicks on an entity. */
    public boolean onPlayerRightClickOnEntity(EntityPlayerSP player, ItemStack heldStack, Entity entityIn, MovingObjectPosition movingObject, boolean offHand)
    {
        this.syncCurrentPlayItem();
        if (this.currentGameType != WorldSettings.GameType.SPECTATOR)
        {
            Vec3 vec3 = new Vec3(movingObject.hitVec.xCoord - entityIn.posX, movingObject.hitVec.yCoord - entityIn.posY, movingObject.hitVec.zCoord - entityIn.posZ);
            if (heldStack != null)
            {
                boolean canStartInteraction = false;
                canStartInteraction |= heldStack.getItem().getItemEntityAction() == PotEnumEntityAction.SHEAR && entityIn instanceof EntitySheep && !((EntitySheep) entityIn).getSheared() && ((EntitySheep) entityIn).getGrowingAge() >= 0;
                canStartInteraction |= heldStack.getItem().getItemEntityAction() == PotEnumEntityAction.DISMEMBER && entityIn instanceof EntityLivingBase && !((EntityLivingBase) entityIn).isEntityAlive();

                if (canStartInteraction)
                {
                    this.currentEntity = entityIn;
                    player.setItemInUse(heldStack, heldStack.getMaxItemUseDuration(), offHand);
                    this.syncCurrentPlayItem();
                    this.mc.getNetHandler().addToSendQueue(new PotCPacketPlayerEntityInteraction(entityIn.getEntityId(), PotCPacketPlayerEntityInteraction.Status.START));
                    player.setInteractEntity(entityIn);
                    return true;
                }
            }
            if (this.blockActivationCounter == 0)
            {
                if (entityIn.interactAt(player, vec3))
                {
                    this.netClientHandler.addToSendQueue(new C02PacketUseEntity(entityIn, vec3));
                    this.blockActivationCounter = 4;
                    return true;
                }
                else if (player.interactWith(entityIn, offHand))
                {
                    this.netClientHandler.addToSendQueue(new C02PacketUseEntity(entityIn, C02PacketUseEntity.Action.INTERACT));
                    this.blockActivationCounter = 4;
                    return true;
                }
            }
        }
        return false;
    }

    private void updateInteraction()
    {
        EntityPlayer player = this.mc.thePlayer;

        if (player.isUsingItem())
        {
            MovingObjectPosition mouseOver = this.mc.objectMouseOver;
            Block block = this.mc.theWorld.getBlockState(this.currentBlock).getBlock();
            Item item = player.getItemInUse().getItem();
            if (player.getInteractBlockPos() != null && item.getItemBlockAction() != PotEnumBlockAction.NONE)
            {
                if (mouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK || !this.currentBlock.equals(mouseOver.getBlockPos()))
                {
                    this.mc.getNetHandler().addToSendQueue(new PotCPacketPlayerBlockInteraction(mouseOver.getBlockPos(), PotCPacketPlayerBlockInteraction.Status.ABORT));
                    player.clearItemInUse();
                }

                if (item.getItemBlockAction() == PotEnumBlockAction.HOE)
                {
                    this.mc.effectRenderer.addBlockHitEffects(this.currentBlock, EnumFacing.UP);

                    if (mouseOver.sideHit != EnumFacing.UP)
                    {
                        this.mc.getNetHandler().addToSendQueue(new PotCPacketPlayerBlockInteraction(mouseOver.getBlockPos(), PotCPacketPlayerBlockInteraction.Status.ABORT));
                        player.clearItemInUse();
                    }
                }
                else if (item.getItemBlockAction() == PotEnumBlockAction.IGNITE && item == Items.stick)
                {
                    IBlockState blockState = player.worldObj.getBlockState(this.currentBlock);

                    if (blockState.getBlock() instanceof PotBlockOvenBottom && mouseOver.sideHit != blockState.getValue(PotBlockOvenBottom.FACING))
                    {
                        this.mc.getNetHandler().addToSendQueue(new PotCPacketPlayerBlockInteraction(mouseOver.getBlockPos(), PotCPacketPlayerBlockInteraction.Status.ABORT));
                        player.clearItemInUse();
                    }
                    else if (player.getItemInUseCount() % 8 == 0 && player.rand.nextInt(64) == 0)
                    {
                        ItemStack stack = player.getHeldItem(player.isUsingOffhand());

                        player.renderBrokenItemStack(stack);
                        if (--stack.stackSize == 0)
                        {
                            int i = player.isUsingOffhand() ? player.inventory.currentItemOffhand : player.inventory.currentItem;
                            player.inventory.mainInventory[i] = null;
                        }
                        this.syncCurrentPlayItem();

                        this.mc.getNetHandler().addToSendQueue(new PotCPacketPlayerBlockInteraction(mouseOver.getBlockPos(), PotCPacketPlayerBlockInteraction.Status.ABORT));
                        player.clearItemInUse();
                    }
                }
                else if (item.getItemBlockAction() == PotEnumBlockAction.CARVE || item.getItemBlockAction() == PotEnumBlockAction.CHISEL)
                {
                    this.mc.effectRenderer.addBlockHitEffects(this.currentBlock, mouseOver.sideHit);
                }
            }
            else if (player.getInteractEntity() != null && item.getItemEntityAction() != PotEnumEntityAction.NONE)
            {
                if (mouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY || this.currentEntity.getEntityId() != mouseOver.entityHit.getEntityId())
                {
                    this.mc.getNetHandler().addToSendQueue(new PotCPacketPlayerEntityInteraction(0, PotCPacketPlayerEntityInteraction.Status.ABORT));
                    player.clearItemInUse();
                }
            }

            if (this.stepSoundTickCounter == 0)
            {
                this.stepSoundTickCounter = this.mc.thePlayer.getArmSwingAnimationEnd(player.isUsingOffhand());
            }
            --this.stepSoundTickCounter;
        }
        else if (this.stepSoundTickCounter > 0)
        {
            this.stepSoundTickCounter = 0;
        }
    }
}
