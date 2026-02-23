package at.highstreeto.spacecrusher.controller;

import at.highstreeto.spacecrusher.Box2DUtil;
import at.highstreeto.spacecrusher.GameEntity;
import at.highstreeto.spacecrusher.contract.Box2dBodyContract;
import at.highstreeto.spacecrusher.controller.base.Controller;
import at.highstreeto.spacecrusher.model.BulletFactory;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;

/**
 * Uebernimmt die Steuerung der Waffen von Schiffen
 * 
 * @author Martin
 * 
 */
public class GunController extends Controller {
	private float waitTime = 0.2f;
	private float currentWaitTime = 0f;
	private Box2dBodyContract bodyContract;
	private BulletFactory factory;

	/**
	 * Erstellt einen neuen GunController mit der GameEntity gameEntity als
	 * Basis (muss den Box2dBodyContract erfuellen!) und der zu verwendeten
	 * BulletFactory
	 * 
	 * @param gameEntity
	 *                   Das zu verwendente GameEntity
	 * @param factory
	 *                   Fabrik zur Erzeugung von Bullets
	 */
	public GunController(GameEntity gameEntity, BulletFactory factory) {
		super(gameEntity);
		this.factory = factory;
		bodyContract = new Box2dBodyContract();
	}

	@Override
	public void update() {
		Box2DUtil util = getGameEntity().getObject().getUtil();

		Body body = bodyContract.getBody(getGameEntity());
		Vector2 pos = new Vector2(util.getPixelFromMeter(body.getPosition().x),
				util.getPixelFromMeter(body.getPosition().y));
		// Nur nach der Wartezeit kann wieder geschossen werden
		if (Gdx.input.isButtonPressed(Buttons.LEFT) && currentWaitTime <= 0) {
			// Holen der Mauskoordinaten und Umrechung auf Welt-Koordinaten
			Vector2 mousePos = new Vector2(Gdx.input.getX()
					- (Gdx.graphics.getWidth() / 2),
					Gdx.input.getY()
							- (Gdx.graphics.getHeight() / 2));

			Vector2 size = new Vector2(
					bodyContract.getSize(getGameEntity()).x / 2,
					bodyContract.getSize(getGameEntity()).y / 2);
			float r = (float) Math.sqrt(size.x * size.x + size.y * size.y);

			float bAngle = body.getAngle() - MathUtils.PI / 2;
			pos.add(r * MathUtils.cos(bAngle), r * MathUtils.sin(bAngle));

			float angle = MathUtils.atan2(mousePos.y, mousePos.x);

			GameEntity bullet = factory.newBullet(pos, mousePos, angle);
			getGameEntity().addChild(bullet);

			currentWaitTime = waitTime;
		} else {
			currentWaitTime -= Gdx.graphics.getDeltaTime();
		}
	}
}
