package symbolTable;

import abstractSyntaxTree.LanguageType;
import visitor.CodeGeneratorVisitor;
import visitor.InitializationCheckingVisitor;
import visitor.UnusedIdsRemoverVisitor;
import visitor.UsedIdsMarkerVisitor;

/**
 * Classe che rappresenta gli attributi associati a un identificatore nella symbol table.
 * 
 * @see SymbolTable
 * @see LanguageType
 * @see SymbolTableException
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class Attributes {
	
	/** 
	 * Il tipo dell'identificatore. 
	 */
	private final LanguageType type;
	
	/** 
	 * La riga del codice sorgente in cui e' dichiarato l'identificatore. 
	 */
	private final int declarationLine;
	
	/** 
	 * La colonna del codice sorgente in cui e' dichiarato l'identificatore. 
	 */
	private final int declarationColumn;
	
	/** 
	 * Il registro associato all'identificatore.  
	 * Utilizzato da {@link CodeGeneratorVisitor}.
	 */
	private char register;
	
	/** 
	 * Flag che indica se l'identificatore e' inizializzato.  
	 * Utilizzato da {@link InitializationCheckingVisitor}.  
	 */
	private boolean initialized;

	/** 
	 * Flag che indica se l'identificatore e' utilizzato.  
	 * Utilizzato da {@link UsedIdsMarkerVisitor} e {@link UnusedIdsRemoverVisitor}. 
	 */
	private boolean used;

	/** 
	 * La riga del codice sorgente in cui e' stato utilizzato per l'ultima volta l'identificatore.  
	 * Utilizzata da {@link UsedIdsMarkerVisitor} e {@link UnusedIdsRemoverVisitor}.  
	 */
	private int lastUsedLine;
	
	/** 
	 * La colonna del codice sorgente in cui e' stato utilizzato per l'ultima volta l'identificatore.  
	 * Utilizzata da {@link UsedIdsMarkerVisitor} e {@link UnusedIdsRemoverVisitor}. 
	 */
	private int lastUsedColumn;
	
	/**
     * Costruttore per creare un oggetto {@code Attributes}.
     * 
     * @param type il tipo dell'identificatore (non puo' essere {@code null})
     * @param declarationLine la riga della dichiarazione (deve essere maggiore o uguale a 1)
     * @param declarationColumn la colonna della dichiarazione (deve essere maggiore o uguale a 1)
     * @throws SymbolTableException se {@code type} e' {@code null}
     * @throws SymbolTableException se {@code declarationLine} o {@code declarationColumn} sono minori di 1
     */
	public Attributes(LanguageType type, int declarationLine, int declarationColumn) throws SymbolTableException {
		super();
		
		if (type == null) throw new SymbolTableException("type non puo' essere null");
		if (declarationColumn < 1) throw new SymbolTableException("declarationColumn non puo' essere minore di 1");
		if (declarationLine < 1)   throw new SymbolTableException("declarationLine non puo' essere minore di 1");
		
		this.type		 	   = type;
		this.declarationLine   = declarationLine;
		this.declarationColumn = declarationColumn;
		this.register	 	   = 0;
		this.initialized 	   = false;
		this.used		 	   = false;
		this.lastUsedLine 	   = 0;
		this.lastUsedColumn    = 0;
	}
	
	/**
     * Restituisce una rappresentazione testuale degli attributi.
     * 
     * @return rappresentazione testuale degli attributi
     */
	@Override
	public String toString() {
		return String.format("<type=%s, %s%sdeclaration=[%d:%d]%s>", 
				type, 
				register != 0 ? String.format("register=%c, ", register) : "", 
			    used ? "" : String.format("initialized=%s, ", initialized), 
			    declarationLine, 
			    declarationColumn,
			    used ? String.format(", lastUsed=[%d:%d]", lastUsedLine, lastUsedColumn) : "");
	}

	/**
     * Restituisce il tipo dell'identificatore.
     * 
     * @return il tipo dell'identificatore
     */
	public LanguageType getType() {
		return type;
	}

	/**
     * Restituisce il registro associato all'identificatore.
     * 
     * @return il registro associato
	 * @throws SymbolTableException se il registro non e' stato assegnato
     */
	public char getRegister() throws SymbolTableException {
		if (register == 0) throw new SymbolTableException("registro non assegnato");
		
		return register;
	}
	
	/**
     * Restituisce lo stato di inizializzazione dell'identificatore.
     * 
     * @return {@code true} se l'identificatore e' inizializzato, {@code false} altrimenti
     */
	public boolean isInitialized() {
		return initialized;
	}
	
	/**
     * Restituisce la riga del codice sorgente in cui e' dichiarato l'identificatore.
     * 
     * @return la riga della dichiarazione
     */
	public int getDeclarationLine() {
		return declarationLine;
	}

	/**
    * Restituisce la colonna del codice sorgente in cui e' dichiarato l'identificatore.
    * 
    * @return la colonna della dichiarazione
    */
	public int getDeclarationColumn() {
		return declarationColumn;
	}

	/**
     * Restituisce lo stato di utilizzo dell'identificatore.
     * 
     * @return {@code true} se l'identificatore e' utilizzato, {@code false} altrimenti
     */
	public boolean isUsed() {
		return used;
	}
	
	/**
     * Restituisce la riga del codice sorgente in cui e' stato utilizzato per l'ultima volta l'identificatore.
     * 
     * @return la riga in cui e' stato utilizzato per l'ultima volta l'identificatore
	 * @throws SymbolTableException se l'identificatore non e' stato utilizzato o la riga non e' stata impostata
     */
	public int getLastUsedLine() throws SymbolTableException {
		if (!used) 			   throw new SymbolTableException("identificatore non utilizzato");
		if (lastUsedLine == 0) throw new SymbolTableException("riga non assegnata");
		
		return lastUsedLine;
	}

	/**
	    * Restituisce la colonna del codice sorgente in cui e' stato utilizzato per l'ultima volta l'identificatore.
	    * 
	    * @return la colonna in cui e' stato utilizzato per l'ultima volta l'identificatore.
	    * @throws SymbolTableException se l'identificatore non e' stato utilizzato o la colonna non e' stata impostata
	    */
	public int getLastUsedColumn() throws SymbolTableException {
		if (!used) 			     throw new SymbolTableException("identificatore non utilizzato");
		if (lastUsedColumn == 0) throw new SymbolTableException("colonna non assegnata");
		
		return lastUsedColumn;
	}

	/**
     * Imposta lo stato di inizializzazione dell'identificatore.
     * 
     * @param initialized lo stato di inizializzazione da impostare
     */
	public void setInitialized(boolean initialized) {
		this.initialized = initialized;
	}

	/**
     * Imposta il registro associato.
     * 
     * @param register il registro da assegnare
     * @throws SymbolTableException se {@code register} non e' valido
     */
	public void setRegister(char register) throws SymbolTableException {
		if (!Registers.REGISTERS.contains(register)) throw new SymbolTableException("registro non valido");

		this.register = register;
	}

	/**
     * Imposta lo stato di utilizzo dell'identificatore.
     * 
     * @param used lo stato di utilizzo da impostare
     */
	public void setUsed(boolean used) {
		this.used = used;
	}
	
	/**
     * Imposta la riga e la colonna del codice sorgente in cui e' stato utilizzato per l'ultima volta l'identificatore.
     * 
     * @param line la riga in cui e' stato utilizzato per l'ultima volta l'identificatore (deve essere maggiore o uguale a 1)
     * @param column la colonna in cui e' stato utilizzato per l'ultima volta l'identificatore (deve essere maggiore o uguale a 1)
     * @throws SymbolTableException se {@code line} o {@code column} sono minori di 1
     */
	public void setLastUsed(int line, int column) throws SymbolTableException {
		if (line < 1) 	throw new SymbolTableException("line non puo' essere minore di 1");
		if (column < 1) throw new SymbolTableException("column non puo' essere minore di 1");

		if (!used) used = true;
		
		this.lastUsedLine   = line;
		this.lastUsedColumn = column;
	}
	
}