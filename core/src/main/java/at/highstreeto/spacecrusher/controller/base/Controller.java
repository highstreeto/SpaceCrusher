package at.highstreeto.spacecrusher.controller.base;

import at.highstreeto.spacecrusher.GameEntity;

/**
 * Diese Klasse wird periodisch von Hauptteil des Spiels aufgerufen und erlaubt
 * die Reaigerung auf Ereignise wie z.B. Tastatureingabe, Mausbeweungen, etc.
 * 
 * @author Martin
 */
public abstract class Controller {
	private GameEntity gameEntity;

	/**
	 * Erstellt einen neuen Controller mit der GameEntity gameEntity als Basis
	 * 
	 * @param gameEntity
	 */
	public Controller(GameEntity gameEntity) {
		this.gameEntity = gameEntity;
	}

	/**
	 * Liefert das verwendete GameEntity
	 * 
	 * @return GameEntity
	 */
	public GameEntity getGameEntity() {
		return gameEntity;
	}

	/**
	 * Setzt das verwendet GameEntity
	 * 
	 * @param gameEntity
	 *                   GameEntity
	 */
	public void setGameEntity(GameEntity gameEntity) {
		this.gameEntity = gameEntity;
	}

	/**
	 * Ueberprueft auf Ereignisse und aendert das GameEntity entsprechend
	 */
	public abstract void update();
}
