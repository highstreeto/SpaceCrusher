package at.highstreeto.spacecrusher.model;

import at.highstreeto.spacecrusher.Box2DUtil;
import at.highstreeto.spacecrusher.model.base.GameObject;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.BodyDef.BodyType;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;

/**
 * Stellt ein Schiff eines Clients dar
 * 
 * @author Martin
 * 
 */
public class PlayerShip extends GameObject {
	private Body body;

	/**
	 * Erstellt ein neues Schiff
	 * 
	 * @param world
	 *              Box2D-Welt
	 * @param pos
	 *              Ausgansposition
	 * @param size
	 *              Groesse des Schiffs in Pixel
	 * @param util
	 *              Umrechner
	 */
	public PlayerShip(World world, Vector2 pos, Vector2 size, Box2DUtil util) {
		super(util);

		BodyDef def = new BodyDef();
		def.type = BodyType.DynamicBody;
		def.position.set(util.getMeterFromPixel(pos));
		def.angularDamping = 0.5f;

		body = world.createBody(def);
		body.setUserData(this);

		PolygonShape box = new PolygonShape();
		box.setAsBox(util.getMeterFromPixel(size.x / 2),
				util.getMeterFromPixel(size.y / 2));

		FixtureDef fixtureDef = new FixtureDef();
		fixtureDef.density = 0.5f;
		fixtureDef.shape = box;

		body.createFixture(fixtureDef);

		setProperty("body", body);
		setProperty("body.size", size);
	}
}
