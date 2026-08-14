package com.minecraftindustrialcomplex.mic_grid_loader.config;

import net.createmod.catnip.config.ConfigBase;

public class CElectricLoader extends ConfigBase {

    public final ConfigFloat resistance = f(15, 0.01f, 1e6f, "resistance", Comments.resistance);
    public final ConfigFloat powerPerChunk = f(100, 0, 1e9f, "powerPerChunk", Comments.powerPerChunk);

    public final ConfigInt maxSize = i(5, 1, 8, "maxSize", Comments.maxSize);

    public final ConfigBool enableStatic = b(true, "enableStatic", Comments.enableStatic);
    public final ConfigBool stationRequiresPower = b(false, "stationRequiresPower", Comments.stationRequiresPower);

    public final ConfigInt chunkUpdateInterval = i(10, 0, 200, "chunkUpdateInterval", Comments.chunkUpdateInterval);
    public final ConfigInt unloadGracePeriod = i(20, 0, 20 * 60, "unloadGracePeriod", Comments.unloadGracePeriod);

    @Override
    public String getName() {
        return "loader";
    }

    private static class Comments {
        static String resistance = "Electrical resistance of the loader in Ohms. Together with powerPerChunk this determines the operating voltage: V = sqrt(P * R)";
        static String powerPerChunk = "Power in Watts the loader must dissipate per loaded chunk. An NxN area engages at N * N * powerPerChunk Watts";
        static String maxSize = "Maximum side length of the loaded square area, in chunks. 5 = up to 5x5 (25 chunks)";
        static String enableStatic = "Whether the electric chunk loader functions on the ground when given electrical power";
        static String stationRequiresPower = "Whether the electric chunk loader still needs electrical power while attached to a train station";
        static String chunkUpdateInterval = "Number of ticks between chunk loading checks";
        static String unloadGracePeriod = "Minimum number of ticks between loss of power and chunk unloading. Rounds up to multiples of update interval";
    }
}
