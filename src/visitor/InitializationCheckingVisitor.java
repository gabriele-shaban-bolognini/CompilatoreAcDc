package visitor;		

import java.util.ArrayList;
import java.util.List;

import abstractSyntaxTree.NodeAssign;
import abstractSyntaxTree.NodeBinaryOperation;
import abstractSyntaxTree.NodeConstant;
import abstractSyntaxTree.NodeConvert;
import abstractSyntaxTree.NodeDeclaration;
import abstractSyntaxTree.NodeDeclarationStatement;
import abstractSyntaxTree.NodeDereference;
import abstractSyntaxTree.NodeId;
import abstractSyntaxTree.NodePrint;
import abstractSyntaxTree.NodeProgram;
import compiler.CompilerError;
import compiler.CompilerException;
import symbolTable.SymbolTable;
import symbolTable.SymbolTableException;
import symbolTable.Attributes;

/**
 * Classe che implementa il Visitor per eseguire il controllo dell'inizializzazione delle variabili nell'abstract syntax tree (AST).
 * Verifica che tutte le variabili siano inizializzate prima di essere utilizzate.
 * 
 * @see Visitor
 * @see VisitorException
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class InitializationCheckingVisitor implements Visitor {

	/** 
     * Symbol table utilizzata per verificare lo stato di inizializzazione delle variabili. 
     */
	private final SymbolTable symbolTable;
	
	/**
     * La lista degli errori rilevati durante il controllo dell'inizializzazione.
     * Ogni errore e' rappresentato da un oggetto {@link CompilerError}.
     */
	private final List<CompilerError> errors;
	
	/**
     * Il log dei messaggi e degli errori generati durante il controllo dell'inizializzazione.
     */
	private final StringBuilder log;
	
	/**
     * Costruttore per creare un {@link Visitor} per il controllo dell'inizializzazione.
     * 
     * @param symbolTable la symbol table utilizzata per il controllo (non puo' essere null)
     * @throws VisitorException se {@code symbolTable} e' null
     */
	public InitializationCheckingVisitor(SymbolTable symbolTable) throws VisitorException {
		super();
		
		if (symbolTable == null) throw new VisitorException("symbolTable non puo' essere null");
		
		this.symbolTable = symbolTable;
		this.errors 	 = new ArrayList<>();
		this.log 		 = new StringBuilder("+-------------------------------+\n"
										   + "|    Initialization Checking    |\n"
										   + "+-------------------------------+\n");
	}
	
	/**
     * Restituisce la symbol table utilizzata dal Visitor.
     * 
     * @return la symbol table
     */
	public SymbolTable getSymbolTable() {
		return symbolTable;
	}
	
	/**
     * {@inheritDoc}
     */
	@Override
	public List<CompilerError> getErrors() {
		return errors;
	}
	
	/**
     * Restituisce il log del Visitor.
     * 
     * @return il log
     */
	@Override
	public String toString() {
		return log.toString();
	}

	/**
     * Verifica l'inizializzazione della variabile assegnata e aggiorna 
     * lo stato di inizializzazione dell'identificatore nel nodo {@link NodeAssign}.
     * 
     * @param node il nodo di assegnamento da visitare
	 * @throws VisitorException 
     */
	@Override
	public void visit(NodeAssign node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	
		int line = node.getLine();
		int column = node.getColumn();
		String id = node.getId().getName();
		Attributes attributes;
		
		try {
			attributes = symbolTable.get(id);
			
		} catch (SymbolTableException e) {
			logError(line, column, e.getMessage());
			
			throw new VisitorException(e.getMessage());
		}
		
		node.getExpression().accept(this);
		
		if (attributes == null) {
			String exMessage = String.format("[%d:%d] %s non e' definito", line, column, id);
			logError(line, column, exMessage);

			throw new VisitorException(exMessage);
		}

		if (!attributes.isInitialized()) {
			attributes.setInitialized(true);
			
			String message = String.format("[%d:%d] %s %s inizializzato (dichiarato [%d:%d])", 
					line, column, attributes.getType(), id, attributes.getDeclarationLine(), attributes.getDeclarationColumn());
			logMessage(message);
		}
	}

	/**
     * Verifica l'inizializzazione delle variabili utilizzate negli operandi dell'operazione binaria nel nodo {@link NodeBinaryOperation}.
     * 
     * @param node il nodo di operazione binaria da visitare
	 * @throws VisitorException 
     */
	@Override
	public void visit(NodeBinaryOperation node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	
		node.getLeft().accept(this);
		node.getRight().accept(this);
	}

	/**
     * {@inheritDoc}
	 * @throws VisitorException 
     */
	@Override
	public void visit(NodeConstant node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	}

	/**
     * Verifica l'inizializzazione delle variabili nel nodo {@link NodeConvert}.
     * 
     * @param node il nodo di conversione da visitare
	 * @throws VisitorException 
     */
	@Override
	public void visit(NodeConvert node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	
		node.getExpression().accept(this);
	}

	/**
     * Verifica e aggiorna lo stato di inizializzazione della variabile dichiarata nel nodo {@link NodeDeclaration}.
     * 
     * @param node il nodo di dichiarazione da visitare
	 * @throws VisitorException 
     */
	@Override
	public void visit(NodeDeclaration node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	
		int line = node.getLine();
		int column = node.getColumn();
		String id = node.getId().getName();
		Attributes attributes;
		
		try {
			attributes = symbolTable.get(id);
	
		} catch (SymbolTableException e) {
			logError(node.getLine(), node.getColumn(), e.getMessage());
			
			throw new VisitorException(e.getMessage());
		}
		
		if (attributes == null) {
			String exMessage = String.format("[%d:%d] %s non e' definito", line, column, id);
			logError(line, column, exMessage);

			throw new VisitorException(exMessage);
		}
		
		if (node.getInitialization() != null) {
			node.getInitialization().accept(this);
			attributes.setInitialized(true);
			
			String message = String.format("[%d:%d] %s %s inizializzato (dichiarato [%d:%d])", 
					line, column, attributes.getType(), id, attributes.getDeclarationLine(), attributes.getDeclarationColumn());
			logMessage(message);
		}
		else attributes.setInitialized(false);
	}

	/**
     * Verifica l'inizializzazione dell'identificatore dereferenziato nel nodo {@link NodeDereference}.
     * 
     * @param node il nodo di dereferenziazione da visitare
	 * @throws VisitorException 
     */
	@Override
	public void visit(NodeDereference node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	
		node.getId().accept(this);
	}

	/**
     * Verifica che l'identificatore rappresentato dal nodo {@link NodeId} sia stato inizializzato.
     * 
     * @param node il nodo identificatore da visitare
	 * @throws VisitorException 
     */
	@Override
	public void visit(NodeId node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	
		int line = node.getLine();
		int column = node.getColumn();
		String name = node.getName();
		Attributes attributes;
		
		try {
			attributes = symbolTable.get(name);
			
		} catch (SymbolTableException e) {
			logError(line, column, e.getMessage());
			
			throw new VisitorException(e.getMessage());
		}
		
		if (attributes == null) {
			String exMessage = String.format("[%d:%d] %s non e' definito", line, column, name);
			logError(line, column, exMessage);

			throw new VisitorException(exMessage);
		}
		
		if (!attributes.isInitialized()) {
			String errorMessage = String.format("[%d:%d] %s %s non inizializzato (dichiarato [%d:%d])", 
					line, column, attributes.getType(), name, attributes.getDeclarationLine(), attributes.getDeclarationColumn());
			logError(line, column, errorMessage);
		}
	}

	/**
     * Verifica l'inizializzazione della variabile utilizzata nell'istruzione di stampa rappresentata dal nodo {@link NodePrint}.
     * 
     * @param node il nodo di stampa da visitare
	 * @throws VisitorException 
     */
	@Override
	public void visit(NodePrint node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	
		node.getId().accept(this);
	}

	/**
     * Verifica l'inizializzazione delle variabili in tutte le dichiarazioni e istruzioni del programma rappresentato dal nodo {@link NodeProgram}.
     * 
     * @param node il nodo programma da visitare
	 * @throws VisitorException 
     */
	@Override
	public void visit(NodeProgram node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	
		for (NodeDeclarationStatement ds : node.getDeclarationsStatements()) ds.accept(this);
		
		logMessage("initialization checking concluso");
	}
	
	/**
     * Registra un messaggio nel log.
     * 
     * @param message il messaggio da registrare
     */

	private void logMessage(String message) {
		log.append("[+] ").append(message).append("\n");
	}
	
	/**
     * Registra un errore nel log.
     * 
     * @param errorMessage il messaggio di errore da registrare
     */
	private void logError(String errorMessage) {
		log.append("[-] ").append(errorMessage).append("\n");
	}
	
	/**
     * Registra un errore con informazioni sulla posizione nel codice sorgente.
     * 
     * @param line la riga dell'errore
     * @param column la colonna dell'errore
     * @param errorMessage il messaggio di errore
	 * @throws VisitorException 
     */
	private void logError(int line, int column, String errorMessage) throws VisitorException {
		logError(errorMessage);

		try {
			errors.add(new CompilerError(line, column, errorMessage));
			
		} catch (CompilerException e) {
			logError(e.getMessage());
			
			throw new VisitorException(e.getMessage(), e);
		}
	}
}
