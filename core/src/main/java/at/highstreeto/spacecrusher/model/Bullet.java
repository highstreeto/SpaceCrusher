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
 * Stellt einen Schuss eines Raumschiffes dar
 * 
 * @author Martin
 * 
 */
public class Bullet extends GameObject {

	private static int bulletCount = 0;
	private int id; // ID ist nur lokal eindeutig!
	private Body body;

	/**
	 * Erstellt ein neues Geschoss, das in Richtung dest fliegt
	 * 
	 * @param world
	 *              Box2D-Welt
	 * @param pos
	 *              Ausgangspunkt
	 * @param dest
	 *              Ziel des Geschoss
	 * @param angle
	 *              Ausrichtung des Geschoss (keine Auswirkung auf die Flugbahn!)
	 * @param util
	 *              Umrechner
	 */
	public Bullet(World world, Vector2 pos, Vector2 dest, float angle,
			Box2DUtil util) {
		this(world, pos, angle, util);

		dest.nor();
		body.applyLinearImpulse(dest.scl(1000), body.getPosition(), true);
	}

	/**
	 * Erstellt ein neues Geschoss, das still steht (fuer ueber Netz uebtragende
	 * GEschosse)
	 * 
	 * @param world
	 *              Box2D-Welt
	 * @param pos
	 *              Ausgangspunkt
	 * @param angle
	 *              Ausrichtung des Geschoss (keine Auswirkung auf die Flugbahn!)
	 * @param util
	 *              Umrechner
	 */
	public Bullet(World world, Vector2 pos, float angle, Box2DUtil util) {
		super(util);

		Vector2 size = new Vector2(20, 3);

		BodyDef def = new BodyDef();
		def.type = BodyType.DynamicBody;
		def.bullet = true;
		def.position.set(util.getMeterFromPixel(pos));
		def.angle = angle;

		body = world.createBody(def);
		body.setUserData(this);

		PolygonShape box = new PolygonShape();
		box.setAsBox(util.getMeterFromPixel(size.x / 2),
				util.getMeterFromPixel(size.y / 2));

		FixtureDef fixtureDef = new FixtureDef();
		fixtureDef.density = 0.5f;
		fixtureDef.shape = box;

		body.createFixture(fixtureDef);
		body.setUserData(this);

		setProperty("body", body);
		setProperty("body.size", size);

		id = bulletCount;
		bulletCount++;
	}

	/**
	 * Liefert die ID des Geschoss
	 * 
	 * @return ID
	 */
	public int getId() {
		return id;
	}
}
