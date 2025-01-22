package visitor;

import java.util.ArrayList;
import java.util.List;

import abstractSyntaxTree.LanguageOperator;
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
import symbolTable.SymbolTable;
import symbolTable.SymbolTableException;
import symbolTable.Attributes;
import symbolTable.Registers;

/**
 * Classe che implementa {@link Visitor} per generare il codice dc a partire da un abstract syntax tree (AST).
 * 
 * @see Visitor
 * @see VisitorException
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class CodeGeneratorVisitor implements Visitor {
	
	/**
     * La symbol table utilizzata per memorizzare informazioni sugli identificatori.
     */
	private final SymbolTable symbolTable;
	
	/**
	 * Gestore dei registri.
	 */
	private final Registers registers;
	
	/**
     * La lista degli errori rilevati durante la generazione del codice.
     * Ogni errore e' rappresentato da un oggetto {@link SemanticError}.
     */
	private final List<SemanticError> errors;
	
	/**
     * La rappresentazione testuale del codice generato.
     */
	private final StringBuilder code;
	
	/**
     * Il log dei messaggi e degli errori generati durante la generazione del codice.
     */
	private final StringBuilder log;

	/**
     * Costruttore per creare un Visitor per la generazione del codice.
     * 
     * @param symbolTable la symbol table utilizzata per la generazione del codice (non puo' essere {@code null}
     * @param registers l'oggetto Registers per la gestione dei registri (non puo' essere {@code null})
     * @throws VisitorException se {@code symbolTable} e' {@code null}
     */
	public CodeGeneratorVisitor(SymbolTable symbolTable, Registers registers) throws VisitorException {
		super();
		
		if (symbolTable == null) throw new VisitorException("symbolTable non puo' essere null");
		if (registers == null) 	 throw new VisitorException("registers non puo' essere null");
		
		this.symbolTable = symbolTable;
		this.registers 	 = registers;
		this.errors 	 = new ArrayList<>();
		this.code		 = new StringBuilder();
		this.log 		 = new StringBuilder("+-------------------------------+\n")
									 .append("|        Code Generator         |\n")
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
     * Restituisce il gestore dei registri.
     * 
     * @return il gestore dei registri
     */
	public Registers getRegisters() {
		return registers;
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
     * Restituisce il codice dc generato.
     * 
     * @return una stringa contenente il codice generato
     */
	public String getCode() {
		return code.toString();
	}
	
	/**
	 * Restituisce la lista di errori rilevati durante il controllo dell'inizializzazione delle variabili.
	 * 
	 * @return la lista di errori
	 */
	public List<SemanticError> getErrors() {
		return errors;
	}

	/**
     * Genera il codice per un nodo di assegnamento.
     * 
     * @param node il nodo di assegnamento da visitare
	 * @throws VisitorException se node e' {@code null}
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
		LanguageOperator operator = node.getOperator();
		NodeId id = node.getId();
		NodeExpression expression = node.getExpression();
		
		if (operator == null) expression.accept(this);
		else {
			code.append('l');
			id.accept(this);
			expression.accept(this);
			
			switch (operator) {
				case PLUS:  
					code.append('+');
					break;

				case MINUS:  
					code.append('-');
					break;

				case TIMES:  
					code.append('*');
					break;

				case DIVIDE:  
					code.append('/');
					break;

				default: 
					logError(line, column, String.format("[%d:%d] operatore %s non supportato", line, column, operator));
			}
			
			code.append(' ');
		}
		
		code.append('s');
		id.accept(this);
		code.append("0 k\n");
		
		logMessage(String.format("[%d:%d] generato assegnamento", line, column));
	}

	/**
     * Genera il codice per un nodo di operazione binaria.
     * 
     * @param node il nodo di operazione binaria da visitare
	 * @throws VisitorException se node e' {@code null}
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
		code.append(node.getOperator().toString()).append(" 0 k ");
		
		logMessage(String.format("[%d:%d] generato operazione binaria", node.getLine(), node.getColumn()));
	}

	/**
     * Genera il codice per un nodo costante.
     * 
     * @param node il nodo costante da visitare
	 * @throws VisitorException se node e' {@code null}
     */
	@Override
	public void visit(NodeConstant node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	
		if (node.getType() == LanguageType.STRING) code.append("[").append(node.getValue()).append("]");
		else code.append(node.getValue());
		
		code.append(' ');
	}

	/**
     * Genera il codice per un nodo di conversione di tipo.
     * 
     * @param node il nodo di conversione da visitare
	 * @throws VisitorException se node e' {@code null}
     */
	@Override
	public void visit(NodeConvert node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	
		node.getExpression().accept(this);
		code.append("5 k ");
		
		logMessage(String.format("[%d:%d] generato conversione in float", node.getLine(), node.getColumn()));
	}

	/**
     * Genera il codice per un nodo di dichiarazione.
     * 
     * @param node il nodo di dichiarazione da visitare
	 * @throws VisitorException se node e' {@code null}
	 * @throws VisitorException se si verificano errori con i registri o con la symbol table 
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
		NodeExpression initialization = node.getInitialization();
		String name = node.getId().getName();
		Attributes attributes;
		char register;
		
		try {
			attributes = symbolTable.get(name);
			
		} catch (SymbolTableException e) {
			String exMessage = e.getMessage();
			logError(line, column, exMessage);

			throw new VisitorException(exMessage, e);
		}
		
		if (attributes == null) {
			String errorMessage = String.format("[%d:%d] %s non e' definito", line, column, name);
			logError(errorMessage);
			
			return;
		}
		
		try {
			register = registers.newRegister();
			attributes.setRegister(register);
			
		} catch (SymbolTableException e) {
			logError(line, column, String.format("[%d:%d] %s (%s %s)", line, column, e.getMessage(), attributes.getType().toString(), name));
			
			return;
		}
		
		logMessage(String.format("[%d:%d] assegnato registro '%c' a %s %s", line, column, register, attributes.getType().toString(), name));
	
		if (initialization != null) {
			initialization.accept(this);
			code.append('s');
			node.getId().accept(this);
			code.append("0 k\n");
		}
		
		logMessage(String.format("[%d:%d] generato dichiarazione", line, column));
	}

	/**
     * Genera il codice per un nodo di dereferenziamento.
     * 
     * @param node il nodo di dereferenziamento da visitare
	 * @throws VisitorException se node e' {@code null}
     */
	@Override
	public void visit(NodeDereference node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	
		code.append('l');
		node.getId().accept(this);

		logMessage(String.format("[%d:%d] generato dereferenziamento", node.getLine(), node.getColumn()));
	}

	/**
     * Genera il codice per un nodo identificatore.
     * 
     * @param node il nodo identificatore da visitare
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
	
		int line = node.getLine();
		int column = node.getColumn();
		Attributes attributes;
		
		try {
			attributes = symbolTable.get(node.getName());
			
		} catch (SymbolTableException e) {
			String exMessage = String.format("[%d:%d] %s", line, column, e.getMessage());
			logError(line, column, exMessage);

			throw new VisitorException(exMessage, e);
		}
		
		if (attributes == null) {
			String errorMessage = String.format("[%d:%d] %s non e' definito", line, column, node.getName());
			logError(errorMessage);
			
			return;
		}

		try {
			code.append(attributes.getRegister()).append(' ');
			
		} catch (SymbolTableException e) {
			logError(line, column, e.getMessage());
		}
	}

	/**
     * Genera il codice per un nodo di stampa.
     * 
     * @param node il nodo di stampa da visitare
	 * @throws VisitorException se node e' {@code null}
	 * @throws VisitorException se si verificano errori con la symbol table 
     */
	@Override
	public void visit(NodePrint node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	
		NodeId id = node.getId();
		int line = node.getLine();
		int column = node.getColumn();
		Attributes attributes;
		
		try {
			attributes = symbolTable.get(id.getName());
			
		} catch (SymbolTableException e) {
			String exMessage = String.format("[%d:%d] %s", line, column, e.getMessage());
			logError(line, column, exMessage);

			throw new VisitorException(exMessage, e);
			
		}
		
		if (attributes == null) {
			String errorMessage = String.format("[%d:%d] %s non e' definito", line, column, id.getName());
			logError(errorMessage);
			
			return;
		}
		
		code.append("l");
		node.getId().accept(this);
		code.append(attributes.getType().equals(LanguageType.STRING) ? "P\n" : "p P\n");

		logMessage(String.format("[%d:%d] generato stampa", line, column));
	}

	/**
     * Genera il codice per il nodo principale del programma.
     * 
     * @param node il nodo programma da visitare
	 * @throws VisitorException se node e' {@code null}
     */
	@Override
	public void visit(NodeProgram node) throws VisitorException {
		if (node == null) {
			String exMessage = "node non puo' essere null";
			logError(exMessage);

			throw new VisitorException(exMessage);
		}
	
		for (NodeDeclarationStatement ds : node.getDeclarationsStatements()) ds.accept(this);
		
		logMessage("generazione codice conclusa");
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
