package io.github.connerkward.hoofwear.farrier;

import io.github.connerkward.hoofwear.HoofRepair;
import io.github.connerkward.hoofwear.HoofWear;
import io.github.connerkward.hoofwear.api.FarrierService;
import io.github.connerkward.hoofwear.api.HoofWearApi;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Two-slot repair menu for the Farrier Station: worn horseshoe + copper ingot (or second horseshoe) at zero XP cost, plus any
 * {@link FarrierService} other mods registered (e.g. wagonwear's wheel repair).
 */
public class FarrierStationMenu extends ItemCombinerMenu {
    private int materialCost;

    public FarrierStationMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }

    public FarrierStationMenu(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(HoofWearFarrier.FARRIER_STATION_MENU.get(), containerId, playerInventory, access);
    }

    @Override
    protected ItemCombinerMenuSlotDefinition createInputSlotDefinitions() {
        return ItemCombinerMenuSlotDefinition.create()
                .withSlot(0, 27, 47, FarrierStationMenu::acceptsLeft)
                .withSlot(1, 76, 47, FarrierStationMenu::acceptsRight)
                .withResultSlot(2, 134, 47)
                .build();
    }

    @Override
    protected boolean isValidBlock(BlockState state) {
        return state.is(HoofWearFarrier.FARRIER_STATION.get());
    }

    @Override
    protected boolean mayPickup(Player player, boolean hasItem) {
        return hasItem;
    }

    @Override
    protected void onTake(Player player, ItemStack result) {
        ItemStack left = inputSlots.getItem(0);
        if (!left.isEmpty()) left.shrink(1);
        ItemStack right = inputSlots.getItem(1);
        if (!right.isEmpty() && materialCost > 0) right.shrink(materialCost);
        materialCost = 0;
        access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.7F, 1.0F));
    }

    @Override
    public void createResult() {
        ItemStack left = inputSlots.getItem(0), right = inputSlots.getItem(1);
        HoofRepair.Result res = HoofRepair.tryRepair(left, right);
        if (res != null) {
            materialCost = res.materialCost();
            resultSlots.setItem(0, res.output());
            return;
        }
        for (FarrierService service : HoofWearApi.farrierServices()) {
            FarrierService.Result r = service.tryService(left, right);
            if (r == null) continue;
            materialCost = r.materialCost();
            resultSlots.setItem(0, r.output());
            return;
        }
        materialCost = 0;
        resultSlots.setItem(0, ItemStack.EMPTY);
    }

    private static boolean acceptsLeft(ItemStack stack) {
        if (HoofWear.isShoeItem(stack)) return true;
        for (FarrierService s : HoofWearApi.farrierServices()) if (s.acceptsLeft(stack)) return true;
        return false;
    }

    private static boolean acceptsRight(ItemStack stack) {
        if (stack.is(Items.COPPER_INGOT) || HoofWear.isShoeItem(stack)) return true;
        for (FarrierService s : HoofWearApi.farrierServices()) if (s.acceptsRight(stack)) return true;
        return false;
    }

    @Override
    protected boolean canMoveIntoInputSlots(ItemStack stack) {
        return acceptsLeft(stack) || acceptsRight(stack);
    }
}
