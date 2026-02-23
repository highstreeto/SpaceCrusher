package at.highstreeto.spacecrusher.model;

import at.highstreeto.spacecrusher.Box2DUtil;
import at.highstreeto.spacecrusher.GameEntity;
import at.highstreeto.spacecrusher.view.GameTextureView;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;

/**
 * Fabrik die zur Erzeugung von Geschossen dient
 * 
 * @author Martin Hochstrasser
 * 
 */
public class BulletFactory {
	private Box2DUtil util;
	private World world;
	private Texture texture;

	/**
	 * Ersetllt eine neue Fabrik mit der zu verwendeten Texture
	 * 
	 * @param util
	 *                Umrechner
	 * @param texture
	 *                Texture der Geschosse
	 * @param world
	 *                Box2D-Welt
	 */
	public BulletFactory(Box2DUtil util, Texture texture, World world) {
		this.util = util;
		this.world = world;
		this.texture = texture;
	}

	public Box2DUtil getUtil() {
		return util;
	}

	public void setUtil(Box2DUtil util) {
		this.util = util;
	}

	public World getWorld() {
		return world;
	}

	public void setWorld(World world) {
		this.world = world;
	}

	/**
	 * Ersetllt ein neues Geschoss mit der Postion pos (steht still!)
	 * 
	 * @param pos
	 *              Position des Geschoss
	 * @param angle
	 *              Winkel des Geschoss
	 * @return GameEntity das das Geschoss enthaelt
	 */
	public GameEntity newBullet(Vector2 pos, float angle) {
		GameEntity bullet = new GameEntity(new Bullet(world, pos, angle, util));

		GameTextureView view = new GameTextureView(bullet.getObject(), util,
				texture);
		view.getSprite().flip(true, false);
		bullet.addView(view);

		return bullet;
	}

	/**
	 * Ersetllt ein neues Geschoss mit der Postion pos und fliegt Richtung dest
	 * 
	 * @param pos
	 *              Ausgansposition
	 * @param dest
	 *              Ziel
	 * @param angle
	 *              Winkel
	 * @return GameEntity das das Geschoss enthaelt
	 */
	public GameEntity newBullet(Vector2 pos, Vector2 dest, float angle) {
		GameEntity bullet = new GameEntity(new Bullet(world, pos, dest, angle,
				util));

		GameTextureView view = new GameTextureView(bullet.getObject(), util,
				texture);
		view.getSprite().flip(true, false);
		bullet.addView(view);

		return bullet;
	}
}
