package com.minecraftindustrialcomplex.mic_grid_loader.util;

import com.minecraftindustrialcomplex.mic_grid_loader.MicGridLoader;
import net.createmod.catnip.lang.LangBuilder;

public class Lang extends net.createmod.catnip.lang.Lang {
    public static LangBuilder builder() {
        return Lang.builder(MicGridLoader.MODID);
    }

    public static LangBuilder translate(String langKey, Object... args) {
        return builder().translate(langKey, args);
    }

    public static LangBuilder number(double n) {
        String text;
        if (n == Math.floor(n) && Math.abs(n) < 1e9) {
            text = String.valueOf((long) n);
        } else {
            text = String.format("%.1f", n);
        }
        return builder().text(text);
    }
}
