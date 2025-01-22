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
 * Implementazione di {@link Visitor} per tracciare e risolvere le dipendenze degli identificatori  
 * utilizzati in un abstract syntax tree (AST).
 * 
 * @see Visitor
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class UsedIdsMarkerVisitor implements Visitor {
	
	/**
	 * La symbol table utilizzata per memorizzare e gestire gli identificatori.
	 */
	private final SymbolTable symbolTable;
	
	/**
	 * L'insieme degli identificatori utilizzati direttamente nel programma.
	 */
	private final Set<String> usedIds;
	
	/**
	 * Una mappa che collega ogni identificatore alle sue dipendenze dirette.
	 */
	private final Map<String, Set<String>> dependecies;
	
	/**
	 * Un insieme temporaneo per tenere traccia delle dipendenze durante una visita.
	 */
	private final Set<String> visitDependecies;

	/**
     * Il log che registra i messaggi e gli errori durante la visita.
     */
	private final StringBuilder log;
	
	/**
     * Costruttore per creare un Visitor per tracciare e risolvere le dipendenze degli identificatori.
     * 
     * @param symbolTable la symbol table utilizzata (non puo' essere {@code null})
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
	 * Visita un nodo di assegnamento e registra le dipendenze dell'identificatore target.
	 * 
	 * @param node il nodo di assegnamento da visitare
	 * @throws VisitorException se il nodo e' null o se si verifica un errore nella gestione della symbol table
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
     * Visita un nodo di operazione binaria, traccia le dipendenze nei sotto-nodi sinistro e destro.
     * 
     * @param node il nodo di operazione binaria da visitare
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
     * Visita un nodo costante.
     * 
     * @param node il nodo costante da visitare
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
     * Visita un nodo di conversione, tracciando le dipendenze nel sotto-nodo contenuto.
     * 
     * @param node il nodo di conversione da visitare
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
     * Visita un nodo di dichiarazione e registra le dipendenze.
     * 
     * @param node il nodo di dichiarazione da visitare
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
	 * Visita un nodo di dereferenziamento, tracciando la dipendenza dell'identificatore referenziato.
	 * 
	 * @param node il nodo di dereferenziamento da visitare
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
	 * Visita un nodo identificatore, aggiungendolo all'insieme delle dipendenze visitate
	 * e aggiornando la sua ultima posizione di utilizzo nella symbol table.
	 * 
	 * @param node il nodo identificatore da visitare
	 * @throws VisitorException se il nodo e' null o l'identificatore non e' presente nella symbol table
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
	 * Visita un nodo di stampa, registrando l'identificatore stampato come utilizzato.
	 * 
	 * @param node il nodo di stampa da visitare
	 * @throws VisitorException se il nodo e' null o l'identificatore non e' presente nella symbol table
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
	 * Visita il nodo principale del programma, tracciando e risolvendo le dipendenze
	 * di tutti gli identificatori utilizzati.
	 * 
	 * @param node il nodo principale del programma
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
	 * Risolve tutte le dipendenze transitive per un dato identificatore.
	 * 
	 * @param id l'identificatore le cui dipendenze devono essere risolte
	 * @throws VisitorException se una dipendenza non e' presente nella symbol table
	 */
	private void resolveDependencies(String id) throws VisitorException {
	    resolveDependenciesRecursive(id, new HashSet<>());
	}

	/**
	 * Risolve ricorsivamente le dipendenze di un dato identificatore.
	 * 
	 * @param id l'identificatore corrente
	 * @param visited l'insieme degli identificatori già visitati
	 * @throws VisitorException se una dipendenza non e' presente nella symbol table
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
