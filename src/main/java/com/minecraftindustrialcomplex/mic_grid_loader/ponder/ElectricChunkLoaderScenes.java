package com.minecraftindustrialcomplex.mic_grid_loader.ponder;

import com.minecraftindustrialcomplex.mic_grid_loader.content.ElectricChunkLoaderBlockEntity;
import com.simibubi.create.AllItems;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.patryk3211.powergrid.ponder.base.PowerGridSceneBuilder;

public class ElectricChunkLoaderScenes {

    public static void basicUsage(SceneBuilder builder, SceneBuildingUtil util) {
        var scene = new PowerGridSceneBuilder(builder);
        scene.title("electric_chunk_loader_basic", "Basic Usage of the Electric Chunk Loader");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos loaderPos = util.grid().at(2, 1, 2);
        BlockPos northConnector = util.grid().at(4, 2, 0);
        BlockPos southConnector = util.grid().at(0, 2, 4);

        scene.world().showSection(util.select().fromTo(4, 1, 0, 4, 2, 0), Direction.DOWN);
        scene.idle(2);
        scene.world().showSection(util.select().fromTo(0, 1, 4, 0, 2, 4), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(loaderPos), Direction.DOWN);
        scene.idle(10);

        scene.electric().connect(northConnector, 0, loaderPos, 0);
        scene.idle(5);
        scene.electric().connect(southConnector, 0, loaderPos, 1);
        scene.idle(15);

        scene.world().modifyBlockEntityNBT(util.select().position(loaderPos), ElectricChunkLoaderBlockEntity.class, tag -> {
            tag.putBoolean("PowerSatisfied", true);
            tag.putInt("LoadingSize", 1);
            tag.putFloat("PowerDraw", 100);
        });
        scene.effects().indicateSuccess(loaderPos);
        scene.idle(10);

        scene.overlay().showText(60)
                .colored(PonderPalette.GREEN)
                .text("The chunk loader keeps the current chunk loaded when given electrical power")
                .attachKeyFrame()
                .pointAt(util.vector().topOf(loaderPos))
                .placeNearTarget();
        scene.idle(80);

        scene.world().modifyBlockEntityNBT(util.select().position(loaderPos), ElectricChunkLoaderBlockEntity.class, tag -> {
            tag.putBoolean("PowerSatisfied", false);
            tag.putInt("LoadingSize", 0);
            tag.putFloat("PowerDraw", 20);
        });
        scene.idle(10);

        scene.overlay().showText(50)
                .colored(PonderPalette.RED)
                .text("It does not work when the provided power is too low")
                .attachKeyFrame()
                .pointAt(util.vector().topOf(loaderPos))
                .placeNearTarget();
        scene.idle(60);

        scene.world().modifyBlockEntityNBT(util.select().position(loaderPos), ElectricChunkLoaderBlockEntity.class, tag -> {
            tag.putBoolean("PowerSatisfied", true);
            tag.putInt("LoadingSize", 1);
            tag.putFloat("PowerDraw", 100);
        });
        scene.effects().indicateSuccess(loaderPos);
        scene.idle(10);

        scene.overlay().showText(60)
                .text("The loaded range grows with the amount of power provided...")
                .attachKeyFrame()
                .pointAt(util.vector().topOf(loaderPos))
                .placeNearTarget();
        scene.idle(70);

        scene.world().modifyBlockEntityNBT(util.select().position(loaderPos), ElectricChunkLoaderBlockEntity.class, tag -> {
            tag.putInt("LoadingSize", 3);
            tag.putFloat("PowerDraw", 900);
        });
        scene.effects().indicateSuccess(loaderPos);
        scene.idle(10);

        scene.overlay().showText(80)
                .text("...but a longer range requires more power: every loaded chunk costs 100W by default")
                .pointAt(util.vector().topOf(loaderPos))
                .placeNearTarget();
        scene.idle(90);

        Vec3 blockSurface = util.vector().blockSurface(loaderPos, Direction.NORTH);
        scene.overlay().showControls(blockSurface, Pointing.RIGHT, 80).withItem(AllItems.GOGGLES.asStack());
        scene.idle(7);
        scene.overlay().showText(80)
                .colored(PonderPalette.MEDIUM)
                .text("When wearing Engineers' Goggles, the player can see the loader's power draw and loaded range")
                .attachKeyFrame()
                .pointAt(blockSurface)
                .placeNearTarget();
        scene.idle(90);

        scene.overlay().showText(90)
                .text("Chunk loaders can also attach to Train Stations, loading a 3x3 area around them when a train arrives")
                .attachKeyFrame()
                .pointAt(util.vector().topOf(loaderPos))
                .placeNearTarget();
        scene.idle(100);

        scene.markAsFinished();
    }
}
