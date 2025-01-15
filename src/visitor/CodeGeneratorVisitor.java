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
import abstractSyntaxTree.NodeDereference;
import abstractSyntaxTree.NodeExpression;
import abstractSyntaxTree.NodeId;
import abstractSyntaxTree.NodePrint;
import abstractSyntaxTree.NodeProgram;
import compiler.CompilerError;
import compiler.CompilerException;
import symbolTable.SymbolTable;
import symbolTable.SymbolTableException;
import symbolTable.Attributes;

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
     * La lista degli errori rilevati durante la generazione del codice.
     * Ogni errore e' rappresentato da un oggetto {@link CompilerError}.
     */
	private final List<CompilerError> errors;
	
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
     * @param symbolTable la symbol table utilizzata per la generazione del codice (non puo' essere null)
     * @throws VisitorException se {@code symbolTable} e' null
     */
	public CodeGeneratorVisitor(SymbolTable symbolTable) throws VisitorException {
		super();
		
		if (symbolTable == null) throw new VisitorException("symbolTable non puo' essere null");
		
		this.symbolTable = symbolTable;
		this.errors 	 = new ArrayList<>();
		this.code		 = new StringBuilder();
		this.log 		 = new StringBuilder("+-------------------------------+\n"
				   				   		   + "|        Code Generator         |\n"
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
     * {@inheritDoc}
     */
	@Override
	public boolean hasErrors() {
		return errors.size() > 0;
	}
	
	/**
     * {@inheritDoc}
     */
	@Override
	public List<CompilerError> getErrors() {
		return List.copyOf(errors);
	}

	/**
     * Genera il codice per un nodo di assegnamento.
     * 
     * @param node il nodo di assegnamento da visitare
     */
	@Override
	public void visit(NodeAssign node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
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
			code.append(' ');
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
			
		}
		code.append(" s");
		id.accept(this);
		code.append(" 0 k\n");
		
		logMessage(String.format("[%d:%d] generazione assegnamento", line, column));
	}

	/**
     * Genera il codice per un nodo di operazione binaria.
     * 
     * @param node il nodo di operazione binaria da visitare
     */
	@Override
	public void visit(NodeBinaryOperation node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		node.getLeft().accept(this);
		node.getRight().accept(this);
		code.append(node.getOperator().toString()).append(' ');
		
		logMessage(String.format("[%d:%d] generazione operazione binaria", node.getLine(), node.getColumn()));
	}

	/**
     * Genera il codice per un nodo costante.
     * 
     * @param node il nodo costante da visitare
     */
	@Override
	public void visit(NodeConstant node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		if (node.getType() == LanguageType.STRING) code.append("[").append(node.getValue()).append("]");
		else code.append(node.getValue());
		
		code.append(' ');
	}

	/**
     * Genera il codice per un nodo di conversione di tipo.
     * 
     * @param node il nodo di conversione da visitare
     */
	@Override
	public void visit(NodeConvert node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		node.getExpression().accept(this);
		code.append("5 k ");
		
		logMessage(String.format("[%d:%d] generazione conversione in float", node.getLine(), node.getColumn()));
	}

	/**
     * Genera il codice per un nodo di dichiarazione.
     * 
     * @param node il nodo di dichiarazione da visitare
     */
	@Override
	public void visit(NodeDeclaration node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		NodeExpression initialization = node.getInitialization();
		
		if (initialization != null) {
			initialization.accept(this);
			code.append('s');
			node.getId().accept(this);
			code.append(" 0 k\n");
		}
		
		logMessage(String.format("[%d:%d] generazione dichiarazione", node.getLine(), node.getColumn()));
	}

	/**
     * Genera il codice per un nodo di dereferenziamento.
     * 
     * @param node il nodo di dereferenziamento da visitare
     */
	@Override
	public void visit(NodeDereference node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		code.append('l');
		node.getId().accept(this);
		code.append(' ');

		logMessage(String.format("[%d:%d] generazione dereferenziamento", node.getLine(), node.getColumn()));
	}

	/**
     * Genera il codice per un nodo identificatore.
     * 
     * @param node il nodo identificatore da visitare
     */
	@Override
	public void visit(NodeId node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		int line = node.getLine();
		int column = node.getColumn();
		Attributes attributes;
		
		try {
			attributes = symbolTable.get(node.getName());
			
		} catch (SymbolTableException e) {
			logError(line, column, e.getMessage());
		
			return;
		}
		
		if (attributes == null) {
			String errorMessage = String.format("[%d:%d] %s non e' definito", line, column, node.getName());
			logError(line, column, errorMessage);

			return;
		}

		code.append(attributes.getRegister()).append(' ');
		
		logMessage(String.format("[%d:%d] generazione id", line, column));
	}

	/**
     * Genera il codice per un nodo di stampa.
     * 
     * @param node il nodo di stampa da visitare
     */
	@Override
	public void visit(NodePrint node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		int line = node.getLine();
		int column = node.getColumn();
		Attributes attributes;
		
		try {
			attributes = symbolTable.get(node.getId().getName());
			
		} catch (SymbolTableException e) {
			logError(line, column, e.getMessage());
			return;
		}
		
		if (attributes == null) {
			String errorMessage = String.format("[%d:%d] %s non e' definito", line, column, node.getId().getName());
			logError(line, column, errorMessage);

			return;
		}
		
		code.append("l");
		node.getId().accept(this);
		code.append(attributes.getType().equals(LanguageType.STRING) ? " P\n" : " p P\n");

		logMessage(String.format("[%d:%d] generazione stampa", line, column));
	}

	/**
     * Genera il codice per il nodo principale del programma.
     * 
     * @param node il nodo programma da visitare
     */
	@Override
	public void visit(NodeProgram node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		node.getDeclarationsStatements().forEach(ds -> ds.accept(this));
		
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
     * Registra un errore con informazioni sulla posizione nel codice sorgente.
     * 
     * @param line la riga dell'errore
     * @param column la colonna dell'errore
     * @param errorMessage il messaggio di errore
     */
	private void logError(int line, int column, String errorMessage) {
		logError(errorMessage);

		try {
			errors.add(new CompilerError(line, column, errorMessage));
			
		} catch (CompilerException e) {
			logError(e.getMessage());
		}
	}
}
