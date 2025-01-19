package symbolTable;

import abstractSyntaxTree.LanguageType;

/**
 * Classe che rappresenta gli attributi associati a un identificatore nella symbol table.
 * 
 * @see SymbolTable
 * @see LanguageType
 * @see AttributesException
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
     * @param type il tipo dell'identificatore (non puo' essere null)
     * @param register il registro associato all'identificatore
     * @param declarationLine la riga della dichiarazione (deve essere maggiore o uguale a 1)
     * @param declarationColumn la colonna della dichiarazione (deve essere maggiore o uguale a 1)
     * @throws AttributesException se {@code type} e' null
     * @throws AttributesException se {@code register} non e' valido
     * @throws AttributesException se {@code declarationLine} o {@code declarationColumn} sono minori di 1
     */
	public Attributes(LanguageType type, int declarationLine, int declarationColumn) throws AttributesException {
		super();
		
		if (type == null) throw new AttributesException("type non puo' essere null");
		
		setDeclarationLine(declarationLine);
		setDeclarationColumn(declarationColumn);
		
		this.type		 		= type;
		this.register			= 0;
		this.initialized 		= false;
	}
	
	/**
     * Restituisce una rappresentazione testuale degli attributi.
     * 
     * @return rappresentazione testuale degli attributi
     */
	@Override
	public String toString() {
		return String.format("<type=%s, register=%c, initialized=%s, declaration=[%d:%d]>", type, register, initialized, declarationLine, declarationColumn);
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
	 * @throws AttributesException 
     */
	public char getRegister() throws AttributesException {
		if (register == 0) throw new AttributesException("registro non assegnato");
		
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
     * @throws AttributesException se {@code declarationLine} e' minore di 1
     */
	public void setDeclarationLine(int declarationLine) throws AttributesException {
		if (declarationLine < 1) throw new AttributesException("declarationLine non puo' essere minore di 1");
		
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
     * @throws AttributesException se {@code declarationColumn} e' minore di 1
     */
	public void setDeclarationColumn(int declarationColumn) throws AttributesException {
		if (declarationColumn < 1) throw new AttributesException("declarationColumn non puo' essere minore di 1");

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

	public void setRegister(char register) throws AttributesException {
		if (!Registers.REGISTERS.contains(register)) throw new AttributesException("registro non valido");

		this.register = register;
	}
	
}