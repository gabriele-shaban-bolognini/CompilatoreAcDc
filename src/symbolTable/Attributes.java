package symbolTable;

import abstractSyntaxTree.LanguageType;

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
	 * Il registro associato all'identificatore. 
	 */
	private char register;
	
	/** 
	 * Stato di inizializzazione dell'identificatore. 
	 */
	private boolean initialized;

	/** 
	 * Stato di inizializzazione dell'identificatore. 
	 */
	private boolean used;
	
	/** 
	 * La riga del codice sorgente in cui e' dichiarato l'identificatore. 
	 */
	private int declarationLine;
	
	/** 
	 * La colonna del codice sorgente in cui e' dichiarato l'identificatore. 
	 */
	private int declarationColumn;
	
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
		
		setDeclarationLine(declarationLine);
		setDeclarationColumn(declarationColumn);
		
		this.type		 = type;
		this.register	 = 0;
		this.initialized = false;
		this.used		 = false;
	}
	
	/**
     * Restituisce una rappresentazione testuale degli attributi.
     * 
     * @return rappresentazione testuale degli attributi
     */
	@Override
	public String toString() {
		return String.format("<type=%s, %sinitialized=%s, declaration=[%d:%d]>", type, register != 0 ? String.format("register=%c, ", register) : "", initialized, declarationLine, declarationColumn);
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
     * Imposta la riga del codice sorgente in cui e' dichiarato l'identificatore.
     * 
     * @param declarationLine la riga della dichiarazione (deve essere maggiore o uguale a 1)
     * @throws SymbolTableException se {@code declarationLine} e' minore di 1
     */
	public void setDeclarationLine(int declarationLine) throws SymbolTableException {
		if (declarationLine < 1) throw new SymbolTableException("declarationLine non puo' essere minore di 1");
		
		this.declarationLine = declarationLine;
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
     * Imposta la colonna del codice sorgente in cui e' dichiarato l'identificatore.
     * 
     * @param declarationColumn la colonna della dichiarazione (deve essere maggiore o uguale a 1)
     * @throws SymbolTableException se {@code declarationColumn} e' minore di 1
     */
	public void setDeclarationColumn(int declarationColumn) throws SymbolTableException {
		if (declarationColumn < 1) throw new SymbolTableException("declarationColumn non puo' essere minore di 1");

		this.declarationColumn = declarationColumn;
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

	public boolean isUsed() {
		return used;
	}

	public void setUsed(boolean used) {
		this.used = used;
	}
	
}