package site.scalarstudios.slimewrestling.client;

import net.minecraft.client.renderer.entity.state.SlimeRenderState;

public class WrestlingSlimeRenderState extends SlimeRenderState {
    // The slime's dye color, as an opaque ARGB tint
    public int color = -1;
    // Whether it's a Racing Slime, wearing goggles and a saddle
    public boolean racing;
}
