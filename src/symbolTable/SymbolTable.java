package symbolTable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

/**
 * Classe che rappresenta una symbol table utilizzata per mantenere informazioni
 * sugli identificatori i loro attributi durante l'analisi semantica di un programma.
 * 
 * @see Attributes
 * @see SymbolTableException
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class SymbolTable {
	
	/** 
	 * La mappa che associa identificatori a oggetti {@link Attributes}. 
	 */
	private final Map<String, Attributes> table;

	/**
     * Costruttore per creare una nuova symbol table.
     */
	public SymbolTable() {
		super();

		this.table = new HashMap<>();
	}

	/**
     * Restituisce una rappresentazione testuale della tabella dei simboli.
     * 
     * @return rappresentazione testuale della tabella dei simboli
     */
	@Override
	public String toString() {
		List<Entry<String, Attributes>> entries = new ArrayList<>(table.entrySet());
		StringBuilder string = new StringBuilder("+-------------------------------+\n"
	   		 	 							   + "|         Symbol Table          |\n"
	   		 	 							   + "+-------------------------------+\n");
		
		entries.sort((entry1, entry2) -> Character.compare(entry1.getValue().getRegister(), entry2.getValue().getRegister()));
		entries.stream().forEach(entry -> string.append('<').append(entry.getKey()).append(", ").append(entry.getValue()).append(">\n"));
		
		return string.toString();
	}

	/**
     * Aggiunge un identificatore con i suoi attributi alla tabella dei simboli.
     * 
     * @param id l'identificatore (non puo' essere null)
     * @param attributes gli attributi associati all'identificatore (non puo' essere null)
     * @return gli attributi precedenti associati all'identificatore, o null se era nuovo
     * @throws SymbolTableException se {@code id} o {@code attributes} sono null
     * @throws SymbolTableException se {@code register} contenuto in {@code attributes} e' gia' stato assegnato
     */
	public Attributes put(String id, Attributes attributes) throws SymbolTableException {
		if (id == null) 		throw new SymbolTableException("id non puo' essere null");
		if (attributes == null) throw new SymbolTableException("attributes non puo' essere null");

		for (Attributes entryAttributes : table.values()) 
			if (Character.compare(entryAttributes.getRegister(), attributes.getRegister()) == 0)
				throw new SymbolTableException("registro gia' assegnato");
		
		return table.put(id, attributes);
	}
	
	/**
     * Restituisce gli attributi associati a un identificatore.
     * 
     * @param id l'identificatore (non puo' essere null)
     * @return gli attributi associati all'identificatore, o null se non trovato
     * @throws SymbolTableException se {@code id} e' null
     */
	public Attributes get(String id) throws SymbolTableException {
		if (id == null) throw new SymbolTableException("id non puo' essere null");
		
		return table.get(id);
	}
	
	/**
     * Restituisce la dimensione della symbol table.
     * 
     * @return il numero di identificatori presenti nella tabella
     */
	public int size() {
		return table.size();
	}
	
	/**
     * Svuota la tabella dei simboli, rimuovendo tutti gli identificatori e i loro attributi.
     */
	public void clear() {
		table.clear();
	}
	
}
