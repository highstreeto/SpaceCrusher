package at.highstreeto.spacecrusher.controller;

import at.highstreeto.spacecrusher.GameEntity;
import at.highstreeto.spacecrusher.contract.Box2dBodyContract;
import at.highstreeto.spacecrusher.controller.base.Controller;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;

/**
 * Uebernimmt dei Steuerung des Schiffs. (WASD zum Bewegen, SPACE zum stehen
 * bleiben)
 * 
 * @author Martin
 * 
 */
public class MovementController extends Controller {
	private Box2dBodyContract bodyContract;

	/**
	 * Erstellt einen neuen MovementController fuer das GameEntity gameEntity
	 * 
	 * @param gameEntity
	 *                   GameEntity, das gesteuert werden soll
	 */
	public MovementController(GameEntity gameEntity) {
		super(gameEntity);
		bodyContract = new Box2dBodyContract();
	}

	@Override
	public void update() {
		Body body = bodyContract.getBody(getGameEntity());
		float angle = body.getAngle() + (MathUtils.PI / 2);
		Vector2 dir = new Vector2(MathUtils.cos(angle), MathUtils.sin(angle));

		if (Gdx.input.isKeyPressed(Keys.W)) {
			body.applyLinearImpulse(dir.scl(-5), body.getPosition(), true);
		}
		if (Gdx.input.isKeyPressed(Keys.S)) {
			body.applyLinearImpulse(dir.scl(5), body.getPosition(), true);
		}

		if (Gdx.input.isKeyPressed(Keys.A)) {
			body.applyAngularImpulse(-4, true);
		}
		if (Gdx.input.isKeyPressed(Keys.D)) {
			body.applyAngularImpulse(4, true);
		}

		if (Gdx.input.isKeyPressed(Keys.SPACE)) {
			body.applyLinearImpulse(body.getLinearVelocity().scl(-1),
					body.getPosition(), true);
			body.setAngularDamping(10f);
		}
		if (!Gdx.input.isKeyPressed(Keys.SPACE)) {
			body.setAngularDamping(0);
		}
	}
}
