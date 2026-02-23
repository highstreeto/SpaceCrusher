package at.highstreeto.spacecrusher.model;

import at.highstreeto.spacecrusher.Box2DUtil;
import at.highstreeto.spacecrusher.GameEntity;
import at.highstreeto.spacecrusher.controller.GunController;
import at.highstreeto.spacecrusher.controller.MovementController;
import at.highstreeto.spacecrusher.view.GameTextureView;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;

/**
 * Fabrik zur Erzeugung von Schiffen
 * 
 * @author Martin
 * 
 */
public class ShipFactory {
	private Box2DUtil util;
	private Texture texture;
	private BulletFactory bulletFactory;

	/**
	 * Erstellt eine neue Fabrik mit der Schiffstexture texture und der
	 * Geschossfabrik
	 * 
	 * @param util
	 *                      Umrechner
	 * @param texture
	 *                      Texture der Schiffe
	 * @param bulletFactory
	 *                      Geschossfabrik
	 */
	public ShipFactory(Box2DUtil util, Texture texture,
			BulletFactory bulletFactory) {
		super();
		this.util = util;
		this.texture = texture;
		this.bulletFactory = bulletFactory;
	}

	public Box2DUtil getUtil() {
		return util;
	}

	public void setUtil(Box2DUtil util) {
		this.util = util;
	}

	public Texture getTexture() {
		return texture;
	}

	public void setTexture(Texture texture) {
		this.texture = texture;
	}

	public BulletFactory getBulletFactory() {
		return bulletFactory;
	}

	public void setBulletFactory(BulletFactory bulletFactory) {
		this.bulletFactory = bulletFactory;
	}

	/**
	 * Ersetllt ein neues Schiff, das kontolliert werden kann
	 * (MovementController, GunController)
	 * 
	 * @param pos
	 *            Ausgansposition des Schiffs
	 * @return GameEntity das das Schiff enthaelt
	 */
	public GameEntity newControllableShip(Vector2 pos) {
		GameEntity ship = new GameEntity(new PlayerShip(
				bulletFactory.getWorld(), pos, new Vector2(100, 150), util));
		ship.addView(new GameTextureView(ship.getObject(), util, texture));
		ship.addController(new MovementController(ship));
		ship.addController(new GunController(ship, bulletFactory));
		return ship;
	}

	/**
	 * Erstellt ein neues Schiff, das uebers Netzwerk kontrolliert wird
	 * 
	 * @param pos
	 *            Ausgansposition des Schiffs
	 * @return GameEntity das das Schiff enthaelt
	 */
	public GameEntity newNetworkShip(Vector2 pos) {
		GameEntity ship = new GameEntity(new PlayerShip(
				bulletFactory.getWorld(), pos, new Vector2(100, 150), util));
		ship.addView(new GameTextureView(ship.getObject(), util, texture));
		return ship;
	}
}
