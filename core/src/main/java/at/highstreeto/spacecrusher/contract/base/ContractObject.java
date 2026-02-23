package at.highstreeto.spacecrusher.contract.base;

/**
 * Interface fuer Objekte die Daten bereistellen in der From Schluessel-Wert
 * 
 * @author Martin
 * 
 */
public interface ContractObject {
	/**
	 * Setzt das Feld mit dem Namen name auf den Wert value
	 * 
	 * @param name
	 *              Name des Felds
	 * @param value
	 *              Neuer Wert
	 */
	void setProperty(String name, Object value);

	/**
	 * Liefert den Wert des Feldes mit dem Namen name
	 * 
	 * @param name
	 *             Name des Feldes
	 * @return Wert des Feldes name
	 */
	Object getProperty(String name);

	/**
	 * Liefert den Wert als T des Feldes mit dem Namen name
	 * 
	 * @param name
	 *               Name des Feldes
	 * @param tClass
	 *               Klassentyp, in dem der Wert konvertiert werden soll
	 * @return Wert als T
	 */
	<T> T getProperty(String name, Class<T> tClass);

	/**
	 * Prueft ob diese Objekt ein Feld mit dem Namen name hat
	 * 
	 * @param name
	 *             Name des Feldes
	 * @return true -> vorhanden, false -> nicht vorhadnen
	 */
	boolean hasProperty(String name);
}
