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
import symbolTable.Attributes;
import symbolTable.SymbolTable;
import symbolTable.SymbolTableException;

/**
 * Implementa {@link Visitor} per identificare e rimuovere identificatori inutilizzati dall'abstract syntax tree (AST).
 * 
 * @see Visitor
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class UnusedIdsRemoverVisitor implements Visitor {
	
	/**
     * La symbol table utilizzata per rimuovere gli identificatori non utilizzati.
     */
	private final SymbolTable symbolTable;
	
	/**
     * Il log che registra i messaggi e gli errori durante la visita.
     */
	private final StringBuilder log;

	/** 
	 * Lista di dichiarazioni e istruzioni da rimuovere dall'AST. 
	 */
	private List<NodeDeclarationStatement> declarationsStatementsToRemove;

	/**
     * Costruttore per creare un Visitor per la rimozione degli identificatori non utilizzati.
     * 
     * @param symbolTable la tabella dei simboli utilizzata (non puo' essere {@code null})
     * @throws VisitorException se {@code symbolTable} e' {@code null}
     */
	public UnusedIdsRemoverVisitor(SymbolTable symbolTable) throws VisitorException {
		super();
		
		if (symbolTable == null) throw new VisitorException("symbolTable non puo' essere null");
		
		this.symbolTable 					= symbolTable;
		this.declarationsStatementsToRemove = new ArrayList<>();
		this.log 	 	 					= new StringBuilder("+-------------------------------+\n")
									 					.append("|        Unused Id Remover      |\n")
									 					.append("+-------------------------------+\n");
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
	 * Visita un nodo di assegnamento e verifica se l'identificatore e' utilizzato.
	 * Se non e' utilizzato viene marcato per la rimozione.
	 * 
	 * @param node il nodo di assegnamento da visitare
	 * @throws VisitorException se il nodo e' null o si verifica un errore nella tabella dei simboli
	 */
	@Override
	public void visit(NodeAssign node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
		
		try {
			Attributes attributes = symbolTable.get(node.getId().getName());
			
			if (attributes != null && attributes.isUsed() && attributes.getLastDereferencedLine() >= node.getLine() && attributes.getLastDereferencedColumn() >= node.getColumn())
				return;
			
		} catch (SymbolTableException e) {
			String exMessage = e.getMessage();
			logError(exMessage);

			throw new VisitorException(exMessage, e);
		}
		
		declarationsStatementsToRemove.add(node);
		
		logMessage(node.toString() + " rimosso");
	}

	/**
	 * {@inheritDoc}
	 * 
	 * @throws VisitorException se il nodo e' null
	 */
	@Override
	public void visit(NodeBinaryOperation node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	}

	/**
	 * {@inheritDoc}
	 * 
	 * @throws VisitorException se il nodo e' null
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
	 * {@inheritDoc}
	 * 
	 * @throws VisitorException se il nodo e' null
	 */
	@Override
	public void visit(NodeConvert node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	}

	/**
	 * Visita un nodo di dichiarazione. Se l'identificatore non e' utilizzato 
	 * lo rimuove dalla symbol table e marca il nodo per la rimozione.
	 * 
	 * @param node il nodo di dichiarazione da visitare
	 * @throws VisitorException se il nodo e' null o si verifica un errore nella tabella dei simboli
	 */
	@Override
	public void visit(NodeDeclaration node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
		
		String name = node.getId().getName();
		
		try {
			if (symbolTable.get(name).isUsed()) return;
			else symbolTable.remove(name);
			
		} catch (SymbolTableException e) {
			String exMessage = e.getMessage();
			logError(exMessage);

			throw new VisitorException(exMessage, e);
		}
		
		declarationsStatementsToRemove.add(node);
		
		logMessage(node.toString() + " rimosso");
	}

	/**
	 * {@inheritDoc}
	 * 
	 * @throws VisitorException se il nodo e' null
	 */
	@Override
	public void visit(NodeDereference node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	}

	/**
	 * {@inheritDoc}
	 * 
	 * @throws VisitorException se il nodo e' null
	 */
	@Override
	public void visit(NodeId node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	}

	/**
	 * {@inheritDoc}
	 * 
	 * @throws VisitorException se il nodo e' null
	 */
	@Override
	public void visit(NodePrint node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	}

	/**
	 * Visita il nodo principale del programma e rimuove tutte gli identificatori
	 * non utilizzati dall'AST e dalla tabella dei simboli.
	 * 
	 * @param node il nodo programma da visitare
	 * @throws VisitorException se il nodo e' null
	 */
	@Override
	public void visit(NodeProgram node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
		
		List<NodeDeclarationStatement> declarationsStatements = node.getDeclarationsStatements();
		
		for (NodeDeclarationStatement ds : declarationsStatements) ds.accept(this);
		
		node.getDeclarationsStatements().removeAll(declarationsStatementsToRemove);
		
		logMessage("rimozione id non utilizzati conclusa");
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
	
}
