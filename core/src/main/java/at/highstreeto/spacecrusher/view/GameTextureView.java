package at.highstreeto.spacecrusher.view;

import at.highstreeto.spacecrusher.Box2DUtil;
import at.highstreeto.spacecrusher.contract.Box2dBodyContract;
import at.highstreeto.spacecrusher.contract.SpriteContract;
import at.highstreeto.spacecrusher.contract.base.ContractViolationException;
import at.highstreeto.spacecrusher.model.base.GameObject;
import at.highstreeto.spacecrusher.view.base.GameObjectView;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;

/**
 * View das zur Darstellung auf einen Sprite zureckgreift und die Daten von
 * einem Box2D-Koerper liest. GameObject muss den Box2dBodyContract erfuellen!
 * 
 * @author Martin
 * 
 */
public class GameTextureView extends GameObjectView {
	private Box2dBodyContract bodyContract;
	private SpriteContract spriteContract;
	private Sprite sprite;

	/**
	 * Erstellt eine neue GameTextureView zur Darstellung von Box2D-Koerpern
	 * 
	 * @param gameObject
	 *                   Das zu zeichnende GameObject
	 * @param util
	 *                   Umrechner
	 * @param tex
	 *                   Texture, die zur Darstellung verwendet werden soll
	 * @throws ContractViolationException
	 */
	public GameTextureView(GameObject gameObject, Box2DUtil util, Texture tex)
			throws ContractViolationException {
		super(gameObject, util);
		bodyContract = new Box2dBodyContract();
		spriteContract = new SpriteContract();

		sprite = new Sprite(tex);
		spriteContract.setSprite(gameObject, sprite);
	}

	@Override
	public void render(SpriteBatch spriteBatch) {
		Box2DUtil util = getUtil();

		// Holen der Box2D-Daten
		Body body = bodyContract.getBody(getGameObject());
		Vector2 size = bodyContract.getSize(getGameObject());
		Vector2 pos = new Vector2(util.getPixelFromMeter(body.getPosition().x)
				- (size.x / 2),
				util.getPixelFromMeter(body.getPosition().y)
						- (size.y / 2));

		sprite.setPosition(pos.x, pos.y);
		sprite.setOrigin(size.x / 2, size.y / 2);
		sprite.setSize(size.x, size.y);
		sprite.setRotation(MathUtils.radiansToDegrees * body.getAngle());

		sprite.draw(spriteBatch);
	}

	public Sprite getSprite() {
		return sprite;
	}
}
