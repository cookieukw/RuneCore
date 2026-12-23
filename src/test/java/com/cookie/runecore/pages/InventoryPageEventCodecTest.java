package com.cookie.runecore.pages;

import com.hypixel.hytale.codec.ExtraInfo;
import com.hypixel.hytale.codec.util.RawJsonReader;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class InventoryPageEventCodecTest {
    private static InventoryConceptPage.PageEvent decode(String json) throws Exception {
        return InventoryConceptPage.PageEvent.CODEC.decodeJson(
                new RawJsonReader(json.toCharArray()), new ExtraInfo());
    }

    private static Object field(InventoryConceptPage.PageEvent e, String name) throws Exception {
        Field f = InventoryConceptPage.PageEvent.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(e);
    }

    @Test
    void decodesLoggedPressAndDragEvents() throws Exception {
        InventoryConceptPage.PageEvent press = decode("{\"Action\":\"press\",\"Container\":\"storage\",\"Index\":\"\",\"SlotIndex\":3,\"PressedMouseButton\":3}");
        assertEquals("press", field(press, "action"));
        assertEquals("storage", field(press, "container"));
        assertEquals(Integer.valueOf(3), field(press, "slotIndex"));
        assertEquals("3", field(press, "pressedMouseButton"));

        InventoryConceptPage.PageEvent release = decode("{\"Action\":\"release\",\"Container\":\"storage\",\"Index\":\"\",\"SlotIndex\":6,\"DragSourceItemGridIndex\":33,\"DragSourceSlotId\":33,\"DragSourceInventorySectionId\":-2,\"DragItemStackId\":\"SimTale_Calhambeque\",\"DragItemStackQuantity\":1,\"DragPressedMouseButton\":3,\"ClickMouseButton\":1,\"ClickCount\":1}");
        assertEquals("release", field(release, "action"));
        assertEquals(Integer.valueOf(33), field(release, "dragSourceSlotId"));
        assertEquals(Integer.valueOf(-2), field(release, "dragSourceInventorySectionId"));
        assertEquals("SimTale_Calhambeque", field(release, "dragItemStackId"));
        assertEquals(Integer.valueOf(1), field(release, "dragItemStackQuantity"));
    }

    @Test
    void decodesDroppedAndDragPressPayloadsFromClient() throws Exception {
        InventoryConceptPage.PageEvent dropped = decode("{\"Action\":\"dropped\",\"Container\":\"storage\",\"Index\":\"\",\"SlotIndex\":6,\"SourceItemGridIndex\":33,\"SourceSlotId\":33,\"SourceInventorySectionId\":-2,\"ItemStackId\":\"SimTale_Calhambeque\",\"ItemStackQuantity\":1,\"PressedMouseButton\":1}");
        assertEquals("dropped", field(dropped, "action"));
        assertEquals(Integer.valueOf(6), field(dropped, "slotIndex"));
        assertEquals(Integer.valueOf(33), field(dropped, "sourceSlotId"));
        assertEquals(Integer.valueOf(-2), field(dropped, "sourceInventorySectionId"));
        assertEquals(Integer.valueOf(33), field(dropped, "sourceItemGridIndex"));
        assertEquals("SimTale_Calhambeque", field(dropped, "itemStackId"));
        assertEquals(Integer.valueOf(1), field(dropped, "itemStackQuantity"));

        InventoryConceptPage.PageEvent dragPress = decode("{\"Action\":\"dragpress\",\"Container\":\"hotbar\",\"Index\":\"5\",\"SlotIndex\":0,\"DragSourceItemGridIndex\":0,\"DragSourceSlotId\":0,\"DragSourceInventorySectionId\":-1,\"DragItemStackId\":\"Weapon_Sword_Iron\",\"DragItemStackQuantity\":1,\"DragPressedMouseButton\":1}");
        assertEquals("dragpress", field(dragPress, "action"));
        assertEquals("5", field(dragPress, "fixedIndex"));
        assertEquals(Integer.valueOf(-1), field(dragPress, "dragSourceInventorySectionId"));
        assertEquals(Integer.valueOf(0), field(dragPress, "dragSourceSlotId"));
        assertEquals(Integer.valueOf(0), field(dragPress, "dragSourceItemGridIndex"));
    }
}
