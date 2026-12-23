package ps.reso.instaeclipse.mods.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.graphics.Color;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

/** Glass messages keep text at WCAG AA over any backdrop the clamp lets through. */
@RunWith(RobolectricTestRunner.class)
@org.robolectric.annotation.Config(sdk = 33, application = android.app.Application.class)
public class GlassBubbleContrastTest {

    private static final int[] TINTS = {
            0xFF262626, 0xFFEFEFEF, 0xFF3797F0, 0xFF7B4DFF, 0xFF5851DB, 0xFFC13584,
            0xFFFFD60A, 0xFF34C759, 0xFFFFFFFF, 0xFF000000, 0xFF9A3D58, 0xFF8E8E93};

    @Test public void contrastOfBlackOnWhiteIs21() {
        assertEquals(21.0, GlassBubbleHook.contrast(Color.BLACK, Color.WHITE), 0.01);
    }

    @Test public void everyTintCarriesAaTextInBothModes() {
        for (boolean dark : new boolean[]{true, false}) {
            for (int raw : TINTS) {
                int tint = GlassBubbleHook.readableTint(raw, dark);
                int text = GlassBubbleHook.textFor(tint, dark);
                float a = GlassBubbleHook.alphaFor(tint, text, dark);
                double worst = GlassBubbleHook.worstContrast(text, tint, a, dark);
                assertTrue(String.format("#%08X dark=%b -> #%08X a=%.2f worst=%.2f", raw, dark, tint, a, worst),
                        worst >= GlassBubbleHook.AA);
            }
        }
    }

    @Test public void darkBubblesStayGlassy() {
        // Instagram's dark received bubble needs no more than the base opacity
        int tint = GlassBubbleHook.readableTint(0xFF262626, true);
        assertEquals(GlassBubbleHook.BASE_ALPHA, GlassBubbleHook.alphaFor(tint, Color.WHITE, true), 0.001f);
    }

    @Test public void instagramBlueKeepsWhiteText() {
        int tint = GlassBubbleHook.readableTint(0xFF3797F0, false);
        assertEquals(Color.WHITE, GlassBubbleHook.textFor(tint, false));
    }

    @Test public void clampKeepsBackdropInBand() {
        float[] m = GlassBubbleHook.clampMatrix(true).getArray();
        int white = Math.round(255 * m[0] + m[4]);
        assertTrue(GlassBubbleHook.luminance(Color.rgb(white, white, white)) <= GlassBubbleHook.DARK_HI + 0.01);
        float[] l = GlassBubbleHook.clampMatrix(false).getArray();
        int black = Math.round(l[4]);
        assertTrue(GlassBubbleHook.luminance(Color.rgb(black, black, black)) >= GlassBubbleHook.LIGHT_LO - 0.01);
    }
}
