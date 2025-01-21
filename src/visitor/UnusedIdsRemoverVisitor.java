package visitor;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import abstractSyntaxTree.NodeAssign;
import abstractSyntaxTree.NodeBinaryOperation;
import abstractSyntaxTree.NodeConstant;
import abstractSyntaxTree.NodeConvert;
import abstractSyntaxTree.NodeDeclaration;
import abstractSyntaxTree.NodeDeclarationStatement;
import abstractSyntaxTree.NodeDereference;
import abstractSyntaxTree.NodeExpression;
import abstractSyntaxTree.NodeId;
import abstractSyntaxTree.NodePrint;
import abstractSyntaxTree.NodeProgram;
import symbolTable.SymbolTable;
import symbolTable.SymbolTableException;

/**
 * Classe che implementa {@link Visitor} per rimuovere dichiarazioni di identificatori non utilizzati
 * dall'abstract syntax tree (AST).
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
     * L'insieme degli identificatori dereferenziati durante l'analisi dell'AST.
     */
	private final Set<String> usedIds;
	
	/**
     * Il log che registra i messaggi e gli errori durante la visita.
     */
	private final StringBuilder log;

	/**
     * Costruttore per creare un Visitor per la rimozione degli identificatori non utilizzati.
     * 
     * @param symbolTable la tabella dei simboli utilizzata (non può essere {@code null})
     * @throws VisitorException se {@code symbolTable} e' {@code null}
     */
	public UnusedIdsRemoverVisitor(SymbolTable symbolTable) throws VisitorException {
		super();
		
		if (symbolTable == null) throw new VisitorException("symbolTable non puo' essere null");
		
		this.symbolTable = symbolTable;
		this.usedIds 	 = new HashSet<>();
		this.log 	 	 = new StringBuilder("+-------------------------------+\n")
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
	 * {@inheritDoc}
	 * 
	 * @throws VisitorException se il nodo e' null
	 */
	@Override
	public void visit(NodeAssign node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
		
		node.getId().accept(this);
		node.getExpression().accept(this);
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
		
		node.getLeft().accept(this);
		node.getRight().accept(this);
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
	 * {@inheritDoc}
	 * 
	 * @throws VisitorException se il nodo e' null
	 */
	@Override
	public void visit(NodeDeclaration node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
		
		NodeExpression initialization = node.getInitialization();
		
		if (initialization != null) initialization.accept(this);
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
		
		node.getId().accept(this);
	}

	/**
	 * {@inheritDoc}<br> 
	 * Aggiunge node all'insieme dei nodi dereferenziati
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
		
		usedIds.add(node.getName()); 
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
		
		node.getId().accept(this);
	}

	/**
     * Visita il nodo principale del programma {@link NodeProgram} e rimuove gli identificatori inutilizzati.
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
		boolean removed = false;

		do {
			for (NodeDeclarationStatement ds : node.getDeclarationsStatements()) ds.accept(this);
			removed = removeUnusedIds(declarationsStatements);
			usedIds.clear();
		
		} while (removed);
		
		logMessage("rimozione id non utilizzati conclusa");
	}

	/**
     * Rimuove le dichiarazioni di identificatori inutilizzati dall'AST e dalla symbol table.
     * 
     * @param declarationsStatements la lista delle dichiarazioni e istruzioni del programma
     * @return {@code true} se sono state rimosse dichiarazioni, {@code false} altrimenti
     * @throws VisitorException se si verificano errori con la symbol table
     */
	private boolean removeUnusedIds(List<NodeDeclarationStatement> declarationsStatements) throws VisitorException {
		List<NodeDeclarationStatement> unusedIdsDeclarations = declarationsStatements.stream()
				.filter(declaration -> declaration instanceof NodeDeclaration && !usedIds.contains(((NodeDeclaration) declaration).getId().getName()))
				.collect(Collectors.toList());

		for (NodeDeclarationStatement unusedIdDeclaration : unusedIdsDeclarations) {
			NodeDeclaration declaration = (NodeDeclaration) unusedIdDeclaration;
			NodeId unusedId = declaration.getId();
			
			try {
				symbolTable.remove(unusedId.getName());
				
			} catch (SymbolTableException e) {
				logError(e.getMessage());
				
				throw new VisitorException(e.getMessage(), e);
			}
			
			logMessage(String.format("[%d:%d] rimosso %s", declaration.getLine(), declaration.getColumn(), unusedId.getName()));
		}
		
		return declarationsStatements.removeAll(unusedIdsDeclarations);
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
