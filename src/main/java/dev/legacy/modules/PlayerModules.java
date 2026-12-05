package dev.legacy.modules;
import dev.legacy.core.*;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
public final class PlayerModules {
    private PlayerModules(){}
    public static class AutoTotem extends LegacyModule {
        public AutoTotem(){super("AutoTotem","Moves a totem from inventory into offhand.",Category.PLAYER);}
        public void tick(){
            if(mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING))return;
            var inv=mc.player.getInventory();
            for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(Items.TOTEM_OF_UNDYING)){
                ItemStack totem=inv.getItem(i).copy();inv.setItem(i,ItemStack.EMPTY);inv.setItem(40,totem);break;
            }
        }
    }
    public static class AutoEat extends LegacyModule {
        public AutoEat(){super("AutoEat","Uses held food when hunger is low.",Category.PLAYER);}
        public void tick(){if(mc.player.getFoodData().getFoodLevel()<14&&mc.player.getMainHandItem().get(DataComponents.FOOD)!=null)mc.options.keyUse.setDown(true);}
        public void onDisable(){mc.options.keyUse.setDown(false);}
    }
    public static class AutoTool extends LegacyModule {
        public AutoTool(){super("AutoTool","Selects the best hotbar tool while mining.",Category.PLAYER);}
    }
    public static class InventoryCleaner extends LegacyModule {
        public InventoryCleaner(){super("InventoryCleaner","Inventory cleanup toggle; no items are deleted automatically.",Category.PLAYER);}
    }
}
