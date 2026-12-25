package thetadev.constructionwand.basics;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;

/** NBT getters became Optional based in 1.21.5. */
public final class Nbt
{
    private Nbt() {
    }

    public static String getString(CompoundTag tag, String key) {
        //#if MC >= 12105
        return tag.getStringOr(key, "");
        //#else
        return tag.getString(key);
        //#endif
    }

    public static boolean getBoolean(CompoundTag tag, String key, boolean def) {
        //#if MC >= 12105
        return tag.getBooleanOr(key, def);
        //#else
        return tag.contains(key) ? tag.getBoolean(key) : def;
        //#endif
    }

    public static byte getByte(CompoundTag tag, String key) {
        //#if MC >= 12105
        return tag.getByteOr(key, (byte) 0);
        //#else
        return tag.getByte(key);
        //#endif
    }

    public static CompoundTag getCompound(CompoundTag tag, String key) {
        //#if MC >= 12105
        return tag.getCompoundOrEmpty(key);
        //#else
        return tag.getCompound(key);
        //#endif
    }

    public static List<String> getStringList(CompoundTag tag, String key) {
        List<String> res = new ArrayList<>();
        //#if MC >= 12105
        ListTag list = tag.getListOrEmpty(key);
        for(int i = 0; i < list.size(); i++) res.add(list.getStringOr(i, ""));
        //#else
        ListTag list = tag.getList(key, Tag.TAG_STRING);
        for(int i = 0; i < list.size(); i++) res.add(list.getString(i));
        //#endif
        return res;
    }
}
