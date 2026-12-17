package witcheryvillages.world;

import java.util.List;
import java.util.Random;

import net.minecraft.util.MathHelper;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureVillagePieces;

import cpw.mods.fml.common.registry.VillagerRegistry;
import witcheryvillages.WVConfig;

/** Offers one of this mod's buildings to village generation (vanilla's and Village Names'). */
public class Handler implements VillagerRegistry.IVillageCreationHandler {

    private final Class<? extends WVPiece> clazz;
    private final WVConfig.Building cfg;

    public Handler(Class<? extends WVPiece> clazz, WVConfig.Building cfg) {
        this.clazz = clazz;
        this.cfg = cfg;
    }

    @Override
    public StructureVillagePieces.PieceWeight getVillagePieceWeight(Random random, int size) {
        return new StructureVillagePieces.PieceWeight(clazz, cfg.weight,
            MathHelper.getRandomIntegerInRange(random, cfg.min, cfg.max + (cfg.max > 0 ? size : 0)));
    }

    @Override
    public Class<?> getComponentClass() {
        return clazz;
    }

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public Object buildComponent(StructureVillagePieces.PieceWeight weight, StructureVillagePieces.Start start,
        List pieces, Random random, int x, int y, int z, int mode, int type) {
        WVPiece.Size s = WVPiece.sizeOf(clazz);
        StructureBoundingBox box = StructureBoundingBox
            .getComponentToAddBoundingBox(x, y, z, 0, 0, 0, s.width, s.height, s.depth, mode);
        if (box.minY <= 10 || StructureComponent.findIntersecting(pieces, box) != null) return null;
        try {
            WVPiece piece = clazz.getConstructor(StructureVillagePieces.Start.class, int.class).newInstance(start, type);
            piece.init(box, mode);
            return piece;
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}
