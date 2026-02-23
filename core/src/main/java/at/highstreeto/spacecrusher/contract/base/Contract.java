package at.highstreeto.spacecrusher.contract.base;

/**
 * Interface fuer alle Contracts. Bezieht sich immer auf ein ContractObject (das
 * Daten liefert) und prueft, ob das uebergeben ContractObject die benoetigten
 * Daten enthaelt
 * 
 * @author Martin
 * 
 */
public interface Contract {
	/**
	 * �berpr�ft, ob das �bergebene ContractObject diesen Vertrag erf�llt
	 * 
	 * @param obj
	 *            Das zu �berpr�fende ContractObject
	 * @return true ... ContractObject erf�llt diesen Vertrag und liefert alle
	 *         richtigen Felder<br>
	 *         false ... ContractObject erf�llt NICHT diesen Vertrag
	 */
	boolean fullfils(ContractObject obj);

	/**
	 * �hnlich wie fullfils(), wirft aber eine ContractViolationException wenn
	 * das ContractObject diesen Vetrag nicht erf�llt
	 * 
	 * @param obj
	 *            ContractObject Das zu �berpr�fende ContractObject
	 */
	void check(ContractObject obj);
}
