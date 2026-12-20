package net.cebularz.morewolfs.client.tome;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.cebularz.morewolfs.MoreWolfs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Draws just the wolf head model (with ears and snout) as a GUI icon, in colour or grayed out. */
public final class WolfHeadIcon {
    private final ModelPart head;
    /** Original texture -> grayscale copy (null when the texture could not be read). */
    private final Map<ResourceLocation, ResourceLocation> grayTextures = new HashMap<>();

    public WolfHeadIcon() {
        ModelPart root = Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.WOLF);
        head = root.getChild("head");
        // The head's cubes span x -2..4, y -5..3, z -5..2 around its pivot; centre them on the origin.
        head.setPos(-1.0F, 1.0F, 1.5F);
        head.setRotation(0.0F, 0.0F, 0.0F);
    }

    /** Renders the head centred in a size x size square at (x, y), using a full texture path. */
    public void render(GuiGraphics graphics, ResourceLocation texture, int x, int y, int size) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x + size / 2.0F, y + size / 2.0F, 150.0F);
        float scale = size * 1.75F;
        // Same flip the inventory entity renderer uses: model -Z (the snout) points at the viewer.
        pose.scale(scale, scale, -scale);
        pose.mulPose(Axis.XP.rotationDegrees(-12.0F));
        pose.mulPose(Axis.YP.rotationDegrees(-30.0F));
        Lighting.setupForEntityInInventory();
        head.render(pose, graphics.bufferSource().getBuffer(RenderType.entityCutoutNoCull(texture)),
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }

    /** Same head, but desaturated and faded, for variants the player has not discovered. */
    public boolean renderGray(GuiGraphics graphics, ResourceLocation texture, int x, int y, int size) {
        ResourceLocation gray = grayTexture(texture);
        if (gray == null) {
            return false;
        }
        render(graphics, gray, x, y, size);
        return true;
    }

    private ResourceLocation grayTexture(ResourceLocation source) {
        if (grayTextures.containsKey(source)) {
            return grayTextures.get(source);
        }
        ResourceLocation result = null;
        Minecraft minecraft = Minecraft.getInstance();
        Optional<Resource> resource = minecraft.getResourceManager().getResource(source);
        if (resource.isPresent()) {
            try (InputStream stream = resource.get().open()) {
                NativeImage image = NativeImage.read(stream);
                for (int py = 0; py < image.getHeight(); py++) {
                    for (int px = 0; px < image.getWidth(); px++) {
                        image.setPixelRGBA(px, py, toGray(image.getPixelRGBA(px, py)));
                    }
                }
                result = ResourceLocation.fromNamespaceAndPath(MoreWolfs.MOD_ID, "tome_gray/"
                        + source.getNamespace() + "/" + source.getPath().replace(".png", ""));
                minecraft.getTextureManager().register(result, new DynamicTexture(image));
            } catch (IOException exception) {
                MoreWolfs.LOGGER.warn("Could not read wolf texture {} for the tome", source, exception);
            }
        }
        grayTextures.put(source, result);
        return result;
    }

    /** NativeImage pixels are ABGR. Keeps alpha, turns the colour into a light, flat gray. */
    private static int toGray(int abgr) {
        int alpha = abgr >>> 24;
        if (alpha == 0) {
            return abgr;
        }
        int red = abgr & 0xFF;
        int green = (abgr >> 8) & 0xFF;
        int blue = (abgr >> 16) & 0xFF;
        float luminance = red * 0.2126F + green * 0.7152F + blue * 0.0722F;
        int gray = Math.round(90.0F + luminance * 0.35F);
        return alpha << 24 | gray << 16 | gray << 8 | gray;
    }

    /** Frees the grayscale textures; call when the screen closes. */
    public void close() {
        for (ResourceLocation id : grayTextures.values()) {
            if (id != null) {
                Minecraft.getInstance().getTextureManager().release(id);
            }
        }
        grayTextures.clear();
    }
}
