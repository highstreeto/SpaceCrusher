package at.highstreeto.spacecrusher.model.base;

import java.util.HashMap;
import java.util.Map;

import at.highstreeto.spacecrusher.Box2DUtil;
import at.highstreeto.spacecrusher.contract.base.ContractObject;

/**
 * Abstrakte Basisklasse aller Spielelemente
 * 
 * @author Martin
 * 
 */
public abstract class GameObject implements ContractObject {
	private Map<String, Object> properties = new HashMap<String, Object>();
	private Box2DUtil util;

	/**
	 * Erstellt ein neues GameObject mit Box2DUtil, um richtig umrechnen zu
	 * koennen
	 * 
	 * @param util
	 *             Box2DUtil zur Umrechnung von Einheiten (m <-> px)
	 */
	public GameObject(Box2DUtil util) {
		this.util = util;
	}

	/**
	 * Liefert das verwendete Box2DUtil
	 * 
	 * @return Box2DUtil
	 */
	public Box2DUtil getUtil() {
		return util;
	}

	/**
	 * Setzt das zu verwendete Box2DUtil
	 * 
	 * @param util
	 *             Box2DUtil
	 */
	public void setUtil(Box2DUtil util) {
		this.util = util;
	}

	@Override
	public void setProperty(String name, Object value) {
		properties.put(name, value);
	}

	@Override
	public Object getProperty(String name) {
		return properties.get(name);
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T> T getProperty(String name, Class<T> tClass) {
		return (T) getProperty(name);
	}

	@Override
	public boolean hasProperty(String name) {
		return properties.containsKey(name);
	}
}
