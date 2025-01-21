package symbolTable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

/**
 * Classe che rappresenta una symbol table utilizzata per mantenere informazioni
 * sugli identificatori e i loro attributi durante l'analisi semantica di un programma.
 * 
 * @see Attributes
 * @see SymbolTableException
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class SymbolTable {
	
	/** 
	 * La mappa che associa identificatori ad {@link Attributes}. 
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
     * Restituisce una rappresentazione testuale della symbol table.
     * 
     * @return rappresentazione testuale della symbol table
     */
	@Override
	public String toString() {
		List<Entry<String, Attributes>> entries = new ArrayList<>(table.entrySet());
		StringBuilder string = new StringBuilder("+-------------------------------+\n")
										 .append("|         Symbol Table          |\n")
										 .append("+-------------------------------+\n");
		
		entries.sort((entry1, entry2) -> {
			int lineComparison = Integer.compare(entry1.getValue().getDeclarationLine(), entry2.getValue().getDeclarationLine());
			int columnComparison = Integer.compare(entry1.getValue().getDeclarationColumn(), entry2.getValue().getDeclarationColumn());
			
			return lineComparison != 0 ? lineComparison : columnComparison;
		});
		entries.stream().forEach(entry -> string.append('<').append(entry.getKey()).append(", ").append(entry.getValue()).append(">\n"));
		
		return string.toString();
	}

	/**
     * Aggiunge un identificatore con i suoi attributi alla symbol table.
     * 
     * @param id l'identificatore (non puo' essere {@code null})
     * @param attributes gli attributi associati all'identificatore (non puo' essere {@code null})
     * @return gli attributi precedenti associati all'identificatore, o {@code null} se era nuovo
     * @throws SymbolTableException se {@code id} o {@code attributes} sono {@code null}
     */
	public Attributes put(String id, Attributes attributes) throws SymbolTableException {
		if (id == null) 		throw new SymbolTableException("id non puo' essere null");
		if (attributes == null) throw new SymbolTableException("attributes non puo' essere null");

		return table.put(id, attributes);
	}
	
	/**
     * Restituisce gli attributi associati a un identificatore.
     * 
     * @param id l'identificatore (non puo' essere {@code null})
     * @return gli attributi associati all'identificatore, o {@code null} se non trovato
     * @throws SymbolTableException se {@code id} e' {@code null}
     */
	public Attributes get(String id) throws SymbolTableException {
		if (id == null) throw new SymbolTableException("id non puo' essere null");
		
		return table.get(id);
	}
	
	public Attributes remove(String id) throws SymbolTableException {
		if (id == null) throw new SymbolTableException("id non puo' essere null");
		
		return table.remove(id);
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
     * Svuota la symbol table, rimuovendo tutti gli identificatori e i loro attributi.
     */
	public void clear() {
		table.clear();
	}
	
}
