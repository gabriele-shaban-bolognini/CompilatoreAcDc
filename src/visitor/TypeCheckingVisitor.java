package visitor;

import java.util.ArrayList;
import java.util.List;

import abstractSyntaxTree.ASTException;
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
import compiler.CompilerException;
import symbolTable.Attributes;
import symbolTable.SymbolTable;
import symbolTable.SymbolTableException;

/**
 * Classe che implementa {@link Visitor} per eseguire il type checking sull'abstract syntax tree (AST).
 * Verifica che le operazioni nel programma siano semanticamente corrette in termini di compatibilità di tipi.
 * 
 * @see Visitor
 * @see VisitorException
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class TypeCheckingVisitor implements Visitor {
	
	/**
     * Enumera i tipi utilizzati durante il type checking.
     */
	private static enum TypeDescriptor {
		
		/**
		 * Rappresenta il tipo int.
		 */
		INT,
		
		/**
		 * Rappresenta il tipo float.
		 */
		FLOAT,
		
		/**
		 * Rappresenta il tipo string.
		 */
		STRING,
		
		/**
		 * Rappresenta un istruzione corretta.
		 */
		OK,
		
		/**
		 * Rappresenta un errore.
		 */
		ERROR;
		
		/**
         * Verifica se il tipo corrente e' compatibile con un altro tipo.
         * 
         * @param typeDescriptor il tipo da confrontare
         * @return {@code true} se i tipi sono compatibili, {@code false} altrimenti
         */
		public boolean isCompatibleWith(TypeDescriptor typeDescriptor) {
			if (this.equals(INT) && (typeDescriptor.equals(INT) || typeDescriptor.equals(FLOAT))) return true; 
			if (this.equals(FLOAT) &&  typeDescriptor.equals(FLOAT)) return true; 
			if (this.equals(STRING) &&  typeDescriptor.equals(STRING)) return true; 
			
			return false;
		}
	}
	
	
	
	/**
	 * Symbol table utilizzata per il type checking.
	 */
	private final SymbolTable symbolTable;
	
	/**
     * Lista degli errori rilevati durante il type checking.
     * Ogni errore e' rappresentato da un oggetto {@link SemanticError}.
     */
	private final List<SemanticError> errors;
	
	/**
     * Il log dei messaggi e degli errori generati durante il type checking.
     */
	private final StringBuilder log;
	
	/**
     * Il risultato del type checking per l'ultimo nodo visitato.
     * Puo' essere uno dei valori definiti in {@link TypeDescriptor}.
     */
	private TypeDescriptor visitResult;
	
	/**
     * Costruttore per creare un {@link Visitor} per il type checking.
     * 
     * @param symbolTable la symbol table utilizzata per il type checking (non puo' essere null)
     * @throws VisitorException se {@code symbolTable} o {@code registers} sono {@code null}
     */
	public TypeCheckingVisitor(SymbolTable symbolTable) throws VisitorException {
		super();
		
		if (symbolTable == null) throw new VisitorException("symbolTable non puo' essere null");
		
		this.symbolTable = symbolTable;
		this.errors 	 = new ArrayList<>();
		this.log 		 = new StringBuilder("+-------------------------------+\n")
									 .append("|         Type Checking         |\n")
									 .append("+-------------------------------+\n");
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
     * Restituisce la lista di errori rilevati durante il type checking.
     * 
     * @return la lista di errori
     */
	public List<SemanticError> getErrors() {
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
     * Visita un nodo di assegnamento e verifica la compatibilità tra il tipo della variabile e il tipo del valore assegnato.
     * 
     * @param node il nodo da visitare
	 * @throws VisitorException se node e' {@code null}
	 * @throws VisitorException se si verificano errori con la symbol table
	 * @throws VisitorException se si verificano errori durante la creazione del nodo di conversione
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
		String name = node.getId().getName();
		Attributes attributes;
		LanguageType type;
		
		try {
			attributes = symbolTable.get(name);
			
		} catch (SymbolTableException e) {
			String exMessage = e.getMessage();
			logError(line, column, exMessage);

			throw new VisitorException(exMessage, e);
		}
		
		if (attributes == null) {
			String errorMessage = String.format("[%d:%d] %s non e' definito", line, column, name);
			logError(line, column, errorMessage);
			
			visitResult = TypeDescriptor.ERROR;
			return;
		}
		
		type = attributes.getType();
		
		node.getId().accept(this);
		TypeDescriptor id = visitResult;
		if (id.equals(TypeDescriptor.ERROR)) {
			visitResult = id;
			return;
		}
		
		node.getExpression().accept(this);
		TypeDescriptor expression = visitResult;
		if (expression.equals(TypeDescriptor.ERROR)) {
			visitResult = expression;
			return;
		}
		
		if (id.equals(TypeDescriptor.STRING) || expression.equals(TypeDescriptor.STRING)) {
			if (!id.isCompatibleWith(expression)) {
				String errorMessage = String.format("[%d:%d] %s %s non e' compatibile con il valore assegnato", line, column, type.toString(), name);
				logError(line, column, errorMessage);
				
				visitResult = TypeDescriptor.ERROR;
				return;
			}
			
			if (node.getOperator() != null) {
				String errorMessage = String.format("[%d:%d] operazioni su stringhe non permesse", line, column); 
				logError(line, column, errorMessage);
				
				visitResult = TypeDescriptor.ERROR;
				return;
			}
		}
		
		if (!id.isCompatibleWith(expression)) { // float = int -> visitResult = id
			String message = String.format("%s convertito in %s", node.getExpression().toString(), LanguageType.FLOAT.toString());
			
			try {
				node.setExpression(new NodeConvert(line, column, node.getExpression()));
				
			} catch (ASTException e) {
				String exMessage = e.getMessage();
				logError(line, column, exMessage);

				throw new VisitorException(exMessage, e);
			}
			
			logMessage(message);
			
			visitResult = id;
			return;
		}
		
		if (!expression.isCompatibleWith(id)) { // int = float -> visitResult = error
			String errorMessage = String.format("[%d:%d] %s %s non e' compatibile con il valore assegnato", line, column, type.toString(), name);
			logError(line, column, errorMessage);
			
			visitResult = TypeDescriptor.ERROR;
			return;
		}
		
		visitResult = id; // int = int || float = float || string = string -> visitResult = id
	}

	/**
     * Visita un nodo di operazione binaria e verifica la compatibilità tra i tipi degli operandi.
     * 
     * @param node il nodo da visitare
	 * @throws VisitorException se node e' {@code null}
	 * @throws VisitorException se si verificano errori durante la creazione del nodo di conversione 
     */
	@Override
	public void visit(NodeBinaryOperation node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	
		int line = node.getLine();
		int column = node.getColumn();
		
		node.getLeft().accept(this);
		TypeDescriptor left = visitResult;
		if (left.equals(TypeDescriptor.ERROR)) {
			visitResult = left;
			return;
		}
		
		node.getRight().accept(this);
		TypeDescriptor right = visitResult;
		if (right.equals(TypeDescriptor.ERROR)) {
			visitResult = right;
			return;
		}
		
		if (left.equals(TypeDescriptor.STRING) || right.equals(TypeDescriptor.STRING)) {
			String errorMessage = String.format("[%d:%d] operazioni su stringhe non permesse", line, column); 
			logError(line, column, errorMessage);
			
			visitResult = TypeDescriptor.ERROR;
			return;
		}
		
		if (!left.isCompatibleWith(right)) { // float OP int -> visitResult = left
			String message = String.format("%s convertito in %s", node.getRight().toString(), LanguageType.FLOAT.toString());
			
			try {
				node.setRight(new NodeConvert(line, column, node.getRight()));
				
			} catch (ASTException e) {
				String exMessage = e.getMessage();
				logError(line, column, exMessage);

				throw new VisitorException(exMessage, e);
			}
			
			logMessage(message);
			
			visitResult = left;
			return;
		}
		
		if (!right.isCompatibleWith(left)) { // int OP float -> visitResult = right
			String message = String.format("%s convertito in %s", node.getLeft().toString(), LanguageType.FLOAT.toString());
			
			try {
				node.setLeft(new NodeConvert(line, column, node.getLeft()));
				
			} catch (ASTException e) {
				String exMessage = e.getMessage();
				logError(line, column, exMessage);

				throw new VisitorException(exMessage, e);
			}
			
			logMessage(message);
			
			visitResult = right;
			return;
		}
		
		visitResult = left; // leftType == rightType -> visitResult = left
	}

	/**
     * Visita un nodo costante e assegna il tipo corretto in base al valore.
     * 
     * @param node il nodo da visitare
	 * @throws VisitorException se node e' {@code null}
     */
	@Override
	public void visit(NodeConstant node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	
		LanguageType type = node.getType();
		int line = node.getLine();
		int column = node.getColumn();
		
		switch (type) {
			case INT: 
				visitResult = TypeDescriptor.INT;
				break;
			
			case FLOAT: 
				visitResult = TypeDescriptor.FLOAT;
				break;
			
			case STRING: 
				visitResult = TypeDescriptor.STRING;
				break;
			
			default: 
				String errorMessage = String.format("[%d:%d] %s non e' supportato", type.toString(), line, column);
				logError(line, column, errorMessage);
				
				visitResult = TypeDescriptor.ERROR;
		}
	}

	/**
     * Visita un nodo di conversione di tipo.
     * 
     * @param node il nodo da visitare
	 * @throws VisitorException se node e' {@code null}
     */
	@Override
	public void visit(NodeConvert node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	
		visitResult = TypeDescriptor.FLOAT;
	}

	/**
     * Visita un nodo di dichiarazione e verifica la compatibilità del tipo con l'inizializzazione (se presente).
     * 
     * @param node il nodo da visitare
	 * @throws VisitorException se node e' {@code null}
	 * @throws VisitorException se si verificano errori con la symbol table
	 * @throws VisitorException se si verificano errori durante la creazione del nodo di conversione
     */
	@Override
	public void visit(NodeDeclaration node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	
		LanguageType type = node.getType();
		String id = node.getId().getName();
		NodeExpression initialization = node.getInitialization();
		int line = node.getLine();
		int column = node.getColumn();
		TypeDescriptor declaredType;
		Attributes attributes;
		
		try {
			attributes = symbolTable.get(id);
			
		} catch (SymbolTableException e) {
			String exMessage = e.getMessage();
			logError(line, column, exMessage);

			throw new VisitorException(exMessage, e);
		}
		
		if (attributes != null) {
			String errorMessage = String.format("[%d:%d] %s %s e' gia' stato dichiarato (dichiarato [%d:%d])", line, column, attributes.getType().toString(), id, attributes.getDeclarationLine(), attributes.getDeclarationColumn());
			logError(line, column, errorMessage);
			
			visitResult = TypeDescriptor.ERROR;
			return;
		}
		
		try {
			switch (type) {
				case INT: 
					declaredType = TypeDescriptor.INT;
					break;
				
				case FLOAT: 
					declaredType = TypeDescriptor.FLOAT;
					break;
				
				case STRING: 
					declaredType = TypeDescriptor.STRING;
					break;
				
				default: 
					String errorMessage = String.format("[%d:%d] %s non e' supportato", line, column, type.toString());
					logError(line, column, errorMessage);
					
					visitResult = TypeDescriptor.ERROR;
					return;
			}
			
			symbolTable.put(id, new Attributes(type, line, column));
			
		} catch (SymbolTableException e) {
			String exMessage = String.format("[%d:%d] %s", line, column, e.getMessage());
			logError(line, column, exMessage);
			
			throw new VisitorException(exMessage, e);
		}
		
		if (initialization != null) {
			initialization.accept(this);
			
			if (visitResult.equals(TypeDescriptor.ERROR)) return;
			
			if (!declaredType.isCompatibleWith(visitResult) && (declaredType.equals(TypeDescriptor.STRING) || visitResult.equals(TypeDescriptor.STRING))) {
				String errorMessage = String.format("[%d:%d] %s %s non e' compatibile con il valore assegnato", line, column, type, id);
				logError(line, column, errorMessage);
				
				visitResult = TypeDescriptor.ERROR;
				return;
			}
			
			if (!declaredType.isCompatibleWith(visitResult)) {// float = int-> visitResult = declaredType
				String message = String.format("%s convertito in %s", node.getInitialization().toString(), LanguageType.FLOAT.toString());
				try {
					node.setInitialization(new NodeConvert(line, column, node.getInitialization()));
					
				} catch (ASTException e) {
					String exMessage = e.getMessage();
					logError(line, column, exMessage);

					throw new VisitorException(exMessage, e);
				}
				
				logMessage(message);
				visitResult = declaredType;
				return;
			}
			
			if (!visitResult.isCompatibleWith(declaredType)) {// int = float -> visitResult = error
				String errorMessage = String.format("[%d:%d] %s %s non e' compatibile con il valore assegnato", line, column, type, id);
				logError(line, column, errorMessage);
				
				visitResult = TypeDescriptor.ERROR;
			}
		}
	}

	/**
     * Visita un nodo di dereferenziamento e verifica che l'identificatore sia valido.
     * 
     * @param node il nodo da visitare
	 * @throws VisitorException se node e' {@code null}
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
     * Visita un nodo identificatore e verifica che sia stato dichiarato.
     * 
     * @param node il nodo da visitare
	 * @throws VisitorException se node e' {@code null}
	 * @throws VisitorException se si verificano errori con la symbol table
     */
	@Override
	public void visit(NodeId node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	
		String id = node.getName();
		LanguageType type;
		Attributes attributes;
		int line = node.getLine();
		int column = node.getColumn();
		
		try {
			attributes = symbolTable.get(id);
			
		} catch (SymbolTableException e) {
			String exMessage = e.getMessage();
			logError(line, column, exMessage);

			throw new VisitorException(exMessage, e);
		}
		
		if (attributes == null) {
			String errorMessage = String.format("[%d:%d] %s non e' definito", line, column, id);
			logError(line, column, errorMessage);
			
			visitResult = TypeDescriptor.ERROR;
			return;
		}
		
		type = attributes.getType();
		
		switch (type) {
			case INT: 
				visitResult = TypeDescriptor.INT;
				break;
			
			case FLOAT: 
				visitResult = TypeDescriptor.FLOAT;
				break;
			
			case STRING: 
				visitResult = TypeDescriptor.STRING;
				break;
			
			default: 
				String errorMessage = String.format("[%d:%d] %s non e' supportato", line, column, type.toString());
				logError(node.getLine(), node.getColumn(), errorMessage);
				
				visitResult = TypeDescriptor.ERROR;
		}
	}

	/**
     * Visita un nodo di stampa e verifica che l'identificatore da stampare sia valido.
     * 
     * @param node il nodo da visitare
	 * @throws VisitorException se node e' {@code null}
     */
	@Override
	public void visit(NodePrint node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	
		node.getId().accept(this);
		if (!visitResult.equals(TypeDescriptor.ERROR)) visitResult = TypeDescriptor.OK;
	}

	/**
     * Visita il nodo radice del programma e controlla il tipo di ciascuna dichiarazione e istruzione.
     * 
     * @param node il nodo da visitare se node e' {@code null}
     */
	@Override
	public void visit(NodeProgram node) throws VisitorException {
		if (node == null) {
			logError("node non puo' essere null");

			visitResult = TypeDescriptor.ERROR;
			return;
		}
	
		for (NodeDeclarationStatement ds : node.getDeclarationsStatements()) ds.accept(this);
		
		logMessage("type checking concluso");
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
     * Registra un errore nel log e aggiunge un nuovo {@link SemanticError} alla lista.
     * 
     * @param line la riga dell'errore
     * @param column la colonna dell'errore
     * @param errorMessage il messaggio di errore
	 * @throws VisitorException se si verificano errori durante la creazione del {@link SemanticError}
     */
	private void logError(int line, int column, String errorMessage) throws VisitorException {
		logError(errorMessage);

		try {
			errors.add(new SemanticError(line, column, errorMessage));
			
		} catch (CompilerException e) {
			logError(e.getMessage());

			throw new VisitorException(e.getMessage(), e);
		}
	}
}
