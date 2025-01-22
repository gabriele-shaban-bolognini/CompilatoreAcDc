package visitor;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import abstractSyntaxTree.LanguageType;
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
public class UsedIdsMarkerVisitor implements Visitor {
	
	/**
     * La symbol table utilizzata per rimuovere gli identificatori non utilizzati.
     */
	private final SymbolTable symbolTable;
	
	/**
     * L'insieme degli identificatori utilizzati.
     */
	private final Set<String> usedIds;
	
	private final Map<String, Set<String>> dependecies;
	
	private final Set<String> visitDependecies;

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
	public UsedIdsMarkerVisitor(SymbolTable symbolTable) throws VisitorException {
		super();
		
		if (symbolTable == null) throw new VisitorException("symbolTable non puo' essere null");
		
		this.symbolTable 	  = symbolTable;
		this.usedIds 	   	  = new HashSet<>();
		this.dependecies 	  = new HashMap<>();
		this.visitDependecies = new HashSet<>();
		this.log 	 	 	  = new StringBuilder("+-------------------------------+\n")
								          .append("|        Used Ids Marker        |\n")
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
		
		String target = node.getId().getName();
		
		dependecies.putIfAbsent(target, new HashSet<String>());

		visitDependecies.clear();
		node.getExpression().accept(this);
		
		Set<String> targetDependecies = dependecies.get(target);
		
		for (String dependency : visitDependecies) {
			if (targetDependecies.add(dependency)) {
				LanguageType targetType;
				LanguageType dependencyType;
				
				try {
					targetType = symbolTable.get(target).getType();
					dependencyType = symbolTable.get(dependency).getType();
				
				} catch (SymbolTableException e) {
					String exMessage = e.getMessage();
					logError(exMessage);

					throw new VisitorException(exMessage, e);
				}

				logMessage(String.format("[%d:%d] aggiunta dipendenza per %s %s: %s %s", node.getLine(), node.getColumn(), targetType.toString(), target, dependencyType.toString(), dependency));
			}
		}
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
		
		node.getExpression().accept(this);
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
		
		String target = node.getId().getName();
		NodeExpression initialization = node.getInitialization();
		
		dependecies.putIfAbsent(target, new HashSet<String>());

		if (initialization == null) return;

		visitDependecies.clear();
		initialization.accept(this);
		
		Set<String> targetDependecies = dependecies.get(target);
		
		for (String dependency : visitDependecies) {
			if (targetDependecies.add(dependency)) {
				LanguageType targetType;
				LanguageType dependencyType;
				
				try {
					targetType = symbolTable.get(target).getType();
					dependencyType = symbolTable.get(dependency).getType();
				
				} catch (SymbolTableException e) {
					String exMessage = e.getMessage();
					logError(exMessage);

					throw new VisitorException(exMessage, e);
				}

				logMessage(String.format("[%d:%d] aggiunta dipendenza per %s %s: %s %s", node.getLine(), node.getColumn(), targetType.toString(), target, dependencyType.toString(), dependency));
			}
		}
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
		
		String name = node.getName();
		
		visitDependecies.add(name);
		
		try {
			symbolTable.get(name).setLastUsed(node.getLine(), node.getColumn());
			
		} catch (SymbolTableException e) {
			String exMessage = e.getMessage();
			logError(exMessage);

			throw new VisitorException(exMessage, e);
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
		
		String target = node.getId().getName();
		
		try {
			symbolTable.get(target).setLastUsed(node.getLine(), node.getColumn());
			
		} catch (SymbolTableException e) {
			String exMessage = e.getMessage();
			logError(exMessage);

			throw new VisitorException(exMessage, e);
		}
		
		if (usedIds.add(target)) {
			LanguageType targetType;
			
			try {
				targetType = symbolTable.get(target).getType();
				
			} catch (SymbolTableException e) {
				String exMessage = e.getMessage();
				logError(exMessage);

				throw new VisitorException(exMessage, e);
			}

			logMessage(String.format("[%d:%d] aggiunto %s %s agli id utilizzati", node.getLine(), node.getColumn(), targetType.toString(), target));
		}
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
		
		for (NodeDeclarationStatement ds : node.getDeclarationsStatements()) ds.accept(this);
		
		for (String id : usedIds) resolveDependencies(id);
		
		logMessage("ricerca id utilizzati conclusa");
	}

	/**
	 * Resolves all transitive dependencies for a given identifier.
	 * 
	 * @param id The identifier whose dependencies should be resolved.
	 * @throws VisitorException If any dependency is missing in the symbol table.
	 */
	private void resolveDependencies(String id) throws VisitorException {
	    resolveDependenciesRecursive(id, new HashSet<>());
	}

	/**
	 * Recursively resolves dependencies for a given identifier.
	 * 
	 * @param id The current identifier.
	 * @param visited The set of already visited identifiers to avoid infinite loops.
	 * @throws VisitorException If any dependency is missing in the symbol table.
	 */
	private void resolveDependenciesRecursive(String id, Set<String> visited) throws VisitorException {
	    if (visited.contains(id)) return;
	    
	    visited.add(id);
	    
	    try {
	    	symbolTable.get(id).setUsed(true);
	    	
	    } catch (SymbolTableException e) {
	    	String exMessage = e.getMessage();
			logError(exMessage);

			throw new VisitorException(exMessage, e);
		}
	    
	    for (String dependency : dependecies.get(id)) resolveDependenciesRecursive(dependency, visited);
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
