package at.highstreeto.spacecrusher.contract;

import at.highstreeto.spacecrusher.contract.base.ContractImpl;
import at.highstreeto.spacecrusher.contract.base.ContractObject;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;

/**
 * Vertrag der ein Objekt verpflichtet eienn Box2D-Koerper und dessen Groessen
 * (in Pixel) zu haben
 * 
 * @author Martin Hochstrasser
 * 
 */
public class Box2dBodyContract extends ContractImpl {

	public static final String PROP_BODY = "body";
	public static final String PROP_SIZE = "body.size";

	/**
	 * Erstellt einen neuen Box2dBodyContract
	 */
	public Box2dBodyContract() {
		addField(PROP_BODY, true, Body.class);
		addField(PROP_SIZE, true, Vector2.class);
	}

	/**
	 * Liefert den Box2D-Koerper von obj
	 * 
	 * @param obj
	 *            ContractObject von wo der Box2D-Koerper geladen werden soll
	 * @return Box2D-Koerper des ContractObjects obj
	 */
	public Body getBody(ContractObject obj) {
		check(obj);
		return obj.getProperty(PROP_BODY, Body.class);
	}

	/**
	 * Setzt den Box2D-Koerper von obj
	 * 
	 * @param obj
	 *             ContractObject, wo der Box2D-Koerper gesetzt werden soll
	 * @param body
	 *             Der zu seztende Koerper
	 */
	public void setBody(ContractObject obj, Body body) {
		obj.setProperty(PROP_BODY, body);
	}

	/**
	 * Liefert die Groesse des Koerpers in Pixel um diesen z.B. zeichen zu
	 * koennen
	 * 
	 * @param obj
	 *            ContractObject von wo die Groesse geladen werden soll
	 * @return Groesse des Box2D-Koerpers in Pixel
	 */
	public Vector2 getSize(ContractObject obj) {
		check(obj);
		return obj.getProperty(PROP_SIZE, Vector2.class);
	}

	/**
	 * Setzt die Groesse des Box2D-Koerps von obj
	 * 
	 * @param obj
	 *             ContractObject das geaendert werden soll
	 * @param size
	 *             Neue Groesse in Pixel
	 */
	public void setSize(ContractObject obj, Vector2 size) {
		obj.setProperty(PROP_SIZE, size);
	}
}
