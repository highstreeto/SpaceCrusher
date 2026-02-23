package at.highstreeto.spacecrusher.contract.base;

/**
 * Wird eventuell von den Methoden der Schnittstelle Contract geworfen
 * 
 * @author Martin
 */
public class ContractViolationException extends RuntimeException {
	private static final long serialVersionUID = 2568695870084735982L;

	private Contract violatedContract;
	private ContractObject violationObject;

	/**
	 * Erstellt eine neue ContractViolationException mit dem nicht erfuellten
	 * Contract violatedContract und das entsprechende ContractObject
	 * 
	 * @param message
	 *                         Beschreibung des Fehlers
	 * @param violatedContract
	 *                         Nicht erfuellter Vertrag
	 * @param violationObject
	 *                         Vertragsbrechendes Objekt
	 */
	public ContractViolationException(String message,
			Contract violatedContract, ContractObject violationObject) {
		super(message);
		this.violatedContract = violatedContract;
		this.violationObject = violationObject;
	}

	/**
	 * Erstellt eine neue ContractViolationException mit dem nicht erfuellten
	 * Contract violatedContract und das entsprechende ContractObject und
	 * zusaetzlich einer inkultierten Execption
	 * 
	 * @param message
	 *                         Beschreibung des Fehlers
	 * @param cause
	 *                         Execption
	 * @param violatedContract
	 *                         Nicht erfuellter Vertrag
	 * @param violationObject
	 *                         Vertragsbrechendes Objekt
	 */
	public ContractViolationException(String message, Throwable cause,
			Contract violatedContract, ContractObject violationObject) {
		super(message, cause);
		this.violatedContract = violatedContract;
		this.violationObject = violationObject;
	}

	/**
	 * Liefert den nicht erfuellter Vertrag
	 * 
	 * @return Nicht erfuellter Vertrag
	 */
	public Contract getViolatedContract() {
		return violatedContract;
	}

	/**
	 * Liefert das vertragsbrechendes Objekt
	 * 
	 * @return Vertragsbrechendes Objekt
	 */
	public ContractObject getViolationObject() {
		return violationObject;
	}
}
