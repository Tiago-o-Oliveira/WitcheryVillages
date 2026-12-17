package noobanidus.mods.lootr.command;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.ChestGenHooks;

import noobanidus.mods.lootr.Lootr;
import noobanidus.mods.lootr.data.LootrStorage;
import noobanidus.mods.lootr.tile.TileLootrChest;

public class CommandLootr extends CommandBase {

    @Override
    public String getCommandName() {
        return "lootr";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "lootr.commands.usage";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length == 0) throw new WrongUsageException(getCommandUsage(sender));
        String sub = args[0].toLowerCase();
        if (sub.equals("chest") || sub.equals("trapped")) {
            EntityPlayerMP player = getCommandSenderAsPlayer(sender);
            String category = args.length > 1 ? args[1] : ChestGenHooks.DUNGEON_CHEST;
            World world = player.worldObj;
            int x = MathHelper.floor_double(player.posX);
            int y = MathHelper.floor_double(player.posY);
            int z = MathHelper.floor_double(player.posZ);
            int dir = MathHelper.floor_double((double) (player.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
            int meta = dir == 0 ? 2 : dir == 1 ? 5 : dir == 2 ? 3 : 4;
            world.setBlock(x, y, z, sub.equals("trapped") ? Lootr.TRAPPED_CHEST : Lootr.CHEST, meta, 3);
            TileEntity te = world.getTileEntity(x, y, z);
            if (te instanceof TileLootrChest) ((TileLootrChest) te).setSource(category, null, null);
            sender.addChatMessage(new ChatComponentTranslation("lootr.commands.create", x, y, z, category));
        } else if (sub.equals("clear")) {
            if (args.length < 2) throw new WrongUsageException(getCommandUsage(sender));
            UUID id;
            String label = args[1];
            try {
                id = UUID.fromString(args[1]);
            } catch (IllegalArgumentException e) {
                EntityPlayerMP target = getPlayer(sender, args[1]);
                id = target.getUniqueID();
                label = target.getCommandSenderName();
            }
            int n = LootrStorage.clearPlayer(id);
            sender.addChatMessage(new ChatComponentTranslation("lootr.commands.cleared", n, label));
        } else if (sub.equals("categories")) {
            sender.addChatMessage(
                new ChatComponentTranslation("lootr.commands.categories", String.join(", ", categories())));
        } else if (sub.equals("info")) {
            EntityPlayerMP player = getCommandSenderAsPlayer(sender);
            TileLootrChest chest = lookedAt(player);
            if (chest == null) {
                sender.addChatMessage(new ChatComponentTranslation("lootr.commands.info.none"));
            } else {
                String source = chest.getPool() != null ? "copied loot pool (" + chest.getPool()
                    .size() + " entries)"
                    : chest.getCategory() != null ? "category '" + chest.getCategory() + "'"
                        : chest.getReference() != null ? "fixed copy" : "empty";
                sender.addChatMessage(
                    new ChatComponentTranslation(
                        "lootr.commands.info",
                        chest.getTileId()
                            .toString(),
                        source,
                        chest.getOpeners()
                            .size()));
            }
        } else {
            throw new WrongUsageException(getCommandUsage(sender));
        }
    }

    private static TileLootrChest lookedAt(EntityPlayer player) {
        Vec3 eye = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        Vec3 look = player.getLookVec();
        Vec3 end = eye.addVector(look.xCoord * 6, look.yCoord * 6, look.zCoord * 6);
        MovingObjectPosition hit = player.worldObj.rayTraceBlocks(eye, end);
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return null;
        TileEntity te = player.worldObj.getTileEntity(hit.blockX, hit.blockY, hit.blockZ);
        return te instanceof TileLootrChest ? (TileLootrChest) te : null;
    }

    @SuppressWarnings("unchecked")
    private static List<String> categories() {
        try {
            Field f = ChestGenHooks.class.getDeclaredField("chestInfo");
            f.setAccessible(true);
            List<String> names = new ArrayList<>(((Map<String, ?>) f.get(null)).keySet());
            Collections.sort(names);
            return names;
        } catch (ReflectiveOperationException | RuntimeException e) {
            List<String> names = new ArrayList<>();
            Collections.addAll(
                names,
                ChestGenHooks.DUNGEON_CHEST,
                ChestGenHooks.MINESHAFT_CORRIDOR,
                ChestGenHooks.PYRAMID_DESERT_CHEST,
                ChestGenHooks.PYRAMID_JUNGLE_CHEST,
                ChestGenHooks.STRONGHOLD_CORRIDOR,
                ChestGenHooks.STRONGHOLD_CROSSING,
                ChestGenHooks.STRONGHOLD_LIBRARY,
                ChestGenHooks.VILLAGE_BLACKSMITH);
            return names;
        }
    }

    @Override
    @SuppressWarnings("rawtypes")
    public List addTabCompletionOptions(ICommandSender sender, String[] args) {
        if (args.length == 1) return getListOfStringsMatchingLastWord(args, "chest", "trapped", "clear", "categories", "info");
        if (args.length == 2 && (args[0].equalsIgnoreCase("chest") || args[0].equalsIgnoreCase("trapped"))) {
            return getListOfStringsMatchingLastWord(args, categories().toArray(new String[0]));
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("clear")) {
            return getListOfStringsMatchingLastWord(
                args,
                net.minecraft.server.MinecraftServer.getServer()
                    .getAllUsernames());
        }
        return null;
    }
}
