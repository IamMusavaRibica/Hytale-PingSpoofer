package dev.ribica.pingspoofer;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;

public class PingSettings {
    public String formula = "x";

    public static final BuilderCodec<PingSettings> CODEC = BuilderCodec.builder(PingSettings.class, PingSettings::new)
            .append(
                    new KeyedCodec<>("ExampleFormula", Codec.STRING),
                    (_, _) -> {},
                    _ -> "x/3 + 5"
            )
            .add()
            .append(
                    new KeyedCodec<>("Formula", Codec.STRING),
                    (o, s) -> o.formula = s,
                    o -> o.formula
            )
            .add()
            .build();
}
