package at.highstreeto.spacecrusher.contract.base;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

/**
 * Basis Implementierung von Contract mithilfe von Maps fuer die Klassen und
 * eine Map fuer die erforderlichen Felder
 * 
 * @author Martin
 * 
 */
public abstract class ContractImpl implements Contract {

	private Map<String, Class<?>> fields = new HashMap<String, Class<?>>();
	private Map<String, Boolean> requiredFields = new HashMap<String, Boolean>();

	public ContractImpl() {
	}

	/**
	 * Wird von den realen Klassen verwendet um sozusagen einen Vertrag zu
	 * erstellen
	 * 
	 * @param name
	 *                 Name des Felds
	 * @param required
	 *                 Pflicht?
	 * @param cl
	 *                 Klasse der Daten
	 */
	protected void addField(String name, boolean required, Class<?> cl) {
		fields.put(name, cl);
		requiredFields.put(name, required);
	}

	@Override
	public boolean fullfils(ContractObject obj) {
		for (Entry<String, Class<?>> i : fields.entrySet()) {
			if (requiredFields.get(i.getKey())) {
				if (obj.hasProperty(i.getKey())) {
					Class<? extends Object> classO = obj
							.getProperty(i.getKey()).getClass();
					if (classO != i.getValue()) {
						return false;
					}
				} else {
					return false;
				}
			}
		}
		return true;
	}

	@Override
	public void check(ContractObject obj) {
		for (Entry<String, Class<?>> i : fields.entrySet()) {
			if (requiredFields.get(i.getKey())) {
				if (obj.hasProperty(i.getKey())) {
					Class<?> classO = obj.getProperty(i.getKey()).getClass();
					if (classO != i.getValue()) {
						throw new ContractViolationException(
								String.format(
										"The ContractObject's '%s' field '%s' is from the wrong type! Excpeted: %s, Actual: %s",
										obj, i.getKey(), i.getValue(), classO),
								this, obj);
					}
				} else {
					throw new ContractViolationException(String.format(
							"The ContractObject '%s' has no field '%s'!", obj,
							i.getKey()), this, obj);
				}
			}
		}
	}
}
