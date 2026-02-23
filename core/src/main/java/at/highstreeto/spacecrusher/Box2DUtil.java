package at.highstreeto.spacecrusher;

import com.badlogic.gdx.math.Vector2;

/**
 * Hilfsklasse zum Umrechen von Meter zu Pixeln und umgekehrt
 *
 * @author Martin
 *
 */
public class Box2DUtil {

    private float scale; // 1 px = scale m

    /***
     * Erstellt eine neue Insatnz mit der angeben Umrechnung
     *
     * @param scale
     *              Pixel zu Meter
     */
    public Box2DUtil(float scale) {
        this.scale = scale;
    }

    /**
     * Verwandelt die uebergeben Groesse in Meter
     *
     * @param pxSize
     *               Pixel
     * @return pxSize in Meter
     */
    public float getMeterFromPixel(float pxSize) {
        return pxSize * scale;
    }

    /**
     * Verwandelt die uebergeben Groesse in Meter
     *
     * @param pxSize
     *               Pixel
     * @return pxSize in Meter
     */
    public Vector2 getMeterFromPixel(Vector2 pxSize) {
        return pxSize.scl(scale);
    }

    /**
     * Verwandelt die uebergeben Groesse in Pixel
     *
     * @param mSize
     *              Meter
     * @return mSize in Pixel
     */
    public float getPixelFromMeter(float mSize) {
        return mSize * (1 / scale);
    }

    /**
     * Verwandelt die uebergeben Groesse in Pixel
     *
     * @param mSize
     *              Meter
     * @return mSize in Pixel
     */
    public Vector2 getPixelFromMeter(Vector2 mSize) {
        return mSize.scl(1 / scale);
    }
}
