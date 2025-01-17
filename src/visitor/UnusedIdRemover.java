package visitor;

import java.util.ArrayList;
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
import compiler.CompilerError;
import symbolTable.SymbolTable;
import symbolTable.SymbolTableException;

public class UnusedIdRemover implements Visitor {
	
	private final SymbolTable symbolTable;
	
	private final Set<String> usedIds;
	
	private final StringBuilder log;

	public UnusedIdRemover(SymbolTable symbolTable) throws VisitorException {
		super();
		
		if (symbolTable == null) throw new VisitorException("symbolTable non puo' essere null");
		
		this.symbolTable = symbolTable;
		this.usedIds = new HashSet<>();
		this.log 	 = new StringBuilder("+-------------------------------+\n"
				   					   + "|        Unused Id Remover      |\n"
				   					   + "+-------------------------------+\n");
	}

	/**
     * {@inheritDoc}
     */
	@Override
	public boolean hasErrors() {
		return false;
	}

	/**
     * {@inheritDoc}
     */
	@Override
	public List<CompilerError> getErrors() {
		return new ArrayList<>();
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

	@Override
	public void visit(NodeConstant node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	}

	@Override
	public void visit(NodeConvert node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	}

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

	@Override
	public void visit(NodeDereference node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
		
		node.getId().accept(this);
	}

	@Override
	public void visit(NodeId node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
		
		usedIds.add(node.getName()); 
	}

	@Override
	public void visit(NodePrint node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
		
		node.getId().accept(this);
	}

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

	private boolean removeUnusedIds(List<NodeDeclarationStatement> declarationsStatements) {
		List<NodeDeclarationStatement> unusedIdsDeclarations = declarationsStatements.stream()
				.filter(declaration -> declaration instanceof NodeDeclaration && !usedIds.contains(((NodeDeclaration) declaration).getId().getName()))
				.collect(Collectors.toList());

		unusedIdsDeclarations.forEach(unusedIdDeclaration -> {
			NodeDeclaration declaration = (NodeDeclaration) unusedIdDeclaration;
			NodeId unusedId = declaration.getId();
			int declarationLine = declaration.getLine();
			int declarationColumn = declaration.getColumn();
			
			try {
				symbolTable.remove(unusedId.getName());
				
			} catch (SymbolTableException e) {
				logError(e.getMessage());
				
				return;
			}
			
			logMessage(String.format("rimosso %s (dichiarato [%d:%d])", unusedId.getName(), declarationLine, declarationColumn));
		});
		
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
