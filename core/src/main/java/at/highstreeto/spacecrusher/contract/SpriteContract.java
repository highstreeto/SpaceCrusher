package at.highstreeto.spacecrusher.contract;

import at.highstreeto.spacecrusher.contract.base.ContractImpl;
import at.highstreeto.spacecrusher.contract.base.ContractObject;

import com.badlogic.gdx.graphics.g2d.Sprite;

/**
 * Vertrag der ein Objekt verpflichtet ein Sprite zu haben
 * 
 * @author Martin
 */
public class SpriteContract extends ContractImpl {
	public static final String PROP_SPRITE = "sprite";

	/**
	 * Erstellt einen neuen SpriteContract
	 */
	public SpriteContract() {
		addField(PROP_SPRITE, false, Sprite.class);
	}

	/**
	 * Liefert den Sprite vom ContractObject obj
	 * 
	 * @param obj
	 *            ContractObject, das die Daten liefern soll
	 * @return Sprite im ContractObject obj
	 */
	public Sprite getSprite(ContractObject obj) {
		check(obj);
		return obj.getProperty(PROP_SPRITE, Sprite.class);
	}

	/**
	 * Setzt den Sprite vom ContractObject obj
	 * 
	 * @param obj
	 *               ContractObject, dessen Daten geaendert werden sollen
	 * @param sprite
	 *               Neuer Sprite
	 */
	public void setSprite(ContractObject obj, Sprite sprite) {
		obj.setProperty(PROP_SPRITE, sprite);
	}
}
