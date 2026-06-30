package hu.bendi.mapstream;

import net.minestom.server.component.DataComponents;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.metadata.other.ItemFrameMeta;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;

public class MapOnWallEntity extends Entity {
    public MapOnWallEntity(int id) {
        super(EntityType.ITEM_FRAME);
        super.editEntityMeta(ItemFrameMeta.class, itemFrameMeta -> {
            var item = ItemStack.of(Material.FILLED_MAP, 1).with(DataComponents.MAP_ID, id);
            itemFrameMeta.setItem(item);
        });
    }
}
