package at.highstreeto.spacecrusher.view.base;

import at.highstreeto.spacecrusher.Box2DUtil;
import at.highstreeto.spacecrusher.model.base.GameObject;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * Stellt eine GameObject grafisch dar
 * 
 * @author Martin
 * 
 */
public abstract class GameObjectView {
	private GameObject gameObject;
	private Box2DUtil util;

	/**
	 * Erstellt eine neue View mit dem GameObject, das gezeichent werdne soll
	 * 
	 * @param gameObject
	 *                   Das zu zeichnende GameObject
	 * @param util
	 *                   Umrechner
	 */
	public GameObjectView(GameObject gameObject, Box2DUtil util) {
		this.gameObject = gameObject;
		this.util = util;
	}

	public GameObject getGameObject() {
		return gameObject;
	}

	public void setGameObject(GameObject gameObject) {
		this.gameObject = gameObject;
	}

	public Box2DUtil getUtil() {
		return util;
	}

	public void setUtil(Box2DUtil util) {
		this.util = util;
	}

	/**
	 * Zeichnen des GameObjects mithilfe eines SpriteBatches
	 * 
	 * @param spriteBatch
	 *                    Der zu verwendete SpriteBatch
	 */
	public abstract void render(SpriteBatch spriteBatch);
}
