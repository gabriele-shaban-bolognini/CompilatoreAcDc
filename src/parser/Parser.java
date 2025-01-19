package parser;

import java.util.ArrayList;
import java.util.List;

import abstractSyntaxTree.ASTException;
import abstractSyntaxTree.LanguageOperator;
import abstractSyntaxTree.LanguageType;
import abstractSyntaxTree.NodeAST;
import abstractSyntaxTree.NodeAssign;
import abstractSyntaxTree.NodeBinaryOperation;
import abstractSyntaxTree.NodeConstant;
import abstractSyntaxTree.NodeDeclaration;
import abstractSyntaxTree.NodeDeclarationStatement;
import abstractSyntaxTree.NodeDereference;
import abstractSyntaxTree.NodeExpression;
import abstractSyntaxTree.NodeId;
import abstractSyntaxTree.NodePrint;
import abstractSyntaxTree.NodeProgram;
import abstractSyntaxTree.NodeStatement;
import compiler.CompilerException;
import scanner.LexicalException;
import scanner.Scanner;
import token.Token;
import token.TokenType;
import visitor.SemanticError;

/* Regole di produzione:
 * 
 * Num. 	LHS 	RHS 			Predict
 * 0. 		Prg 	DSs $ 			{ TYFLOAT, TYINT, TYSTRING, ID, PRINT, EOF }
 * 1. 		DSs 	Dcl DSs 		{ TYFLOAT, TYINT, TYSTRING }
 * 2. 		DSs 	Stm DSs 		{ ID, PRINT }
 * 3. 		DSs 	ε 				{ EOF }
 * 4. 		Dcl 	Ty id DclP 		{ TYFLOAT, TYINT, TYSTRING }
 * 5. 		DclP 	; 				{ SEMI }
 * 6. 		DclP 	= Exp; 			{ ASSIGN }
 * 7. 		Stm 	id Op Exp; 		{ ID }
 * 8. 		Stm 	print id; 		{ PRINT }
 * 9. 		Exp 	Tr ExpP 		{ ID, FLOAT, INT, STRING }
 * 10. 		ExpP 	+Tr ExpP 		{ PLUS }
 * 11. 		ExpP 	-Tr ExpP 		{ MINUS }
 * 12. 		ExpP 	ε 				{ SEMI }
 * 13. 		Tr 		Val TrP 		{ ID, FLOAT, INT, STRING }
 * 14. 		TrP 	*Val TrP 		{ TIMES }
 * 15. 		TrP 	/Val TrP 		{ DIVIDE }
 * 16. 		TrP 	ε 				{ MINUS, PLUS, SEMI }
 * 17. 		Ty 		float 			{ TYFLOAT }
 * 18. 		Ty 		int 			{ TYINT }
 * 19. 		Ty 		string 			{ TYSTRING }
 * 20. 		Val 	intVal 			{ INT }
 * 21. 		Val 	floatVal 		{ FLOAT }
 * 22. 		Val 	stringVal 		{ STRING }
 * 23. 		Val 	id 				{ ID }
 * 24.		Op		=				{ ASSIGN }
 * 25.		Op		opAss			{ OP_ASSIGN }
 */

/**
 * La classe Parser si occupa della parte di parsing del codice sorgente, 
 * trasformando i token generati dallo scanner in un abstract syntax tree (AST).
 * Implementa un parser top-down a discesa ricorsiva con le seguenti regole di produzione:
 * 
 * <table border="1">
 *   <thead>
 *     <tr>
 *       <th>Num.</th>
 *       <th>LHS</th>
 *       <th>RHS</th>
 *       <th>Predict</th>
 *     </tr>
 *   </thead>
 *   <tbody>
 *     <tr>
 *       <td>0.</td>
 *       <td>Prg</td>
 *       <td>DSs $</td>
 *       <td>{ TYFLOAT, TYINT, TYSTRING, ID, PRINT, EOF }</td>
 *     </tr>
 *     <tr>
 *       <td>1.</td>
 *       <td>DSs</td>
 *       <td>Dcl DSs</td>
 *       <td>{ TYFLOAT, TYINT, TYSTRING }</td>
 *     </tr>
 *     <tr>
 *       <td>2.</td>
 *       <td>DSs</td>
 *       <td>Stm DSs</td>
 *       <td>{ ID, PRINT }</td>
 *     </tr>
 *     <tr>
 *       <td>3.</td>
 *       <td>DSs</td>
 *       <td>&epsilon;</td>
 *       <td>{ ID, PRINT }</td>
 *     </tr>
 *     <tr>
 *       <td>4.</td>
 *       <td>Dcl</td>
 *       <td>Ty id DclP</td>
 *       <td>{ TYFLOAT, TYINT, TYSTRING }</td>
 *     </tr>
 *     <tr>
 *       <td>5.</td>
 *       <td>DclP</td>
 *       <td>;</td>
 *       <td>{ SEMI }</td>
 *     </tr>
 *     <tr>
 *       <td>6.</td>
 *       <td>DclP</td>
 *       <td>= Exp;</td>
 *       <td>{ ASSIGN }</td>
 *     </tr>
 *     <tr>
 *       <td>7.</td>
 *       <td>Stm</td>
 *       <td>id Op Exp;</td>
 *       <td>{ ID }</td>
 *     </tr>
 *     <tr>
 *       <td>8.</td>
 *       <td>Stm</td>
 *       <td>print id;</td>
 *       <td>{ PRINT }</td>
 *     </tr>
 *     <tr>
 *       <td>9.</td>
 *       <td>Exp</td>
 *       <td>Tr ExpP</td>
 *       <td>{ ID, FLOAT, INT, STRING }</td>
 *     </tr>
 *     <tr>
 *       <td>10.</td>
 *       <td>ExpP</td>
 *       <td>+Tr ExpP</td>
 *       <td>{ PLUS }</td>
 *     </tr>
 *     <tr>
 *       <td>11.</td>
 *       <td>ExpP</td>
 *       <td>-Tr ExpP</td>
 *       <td>{ MINUS }</td>
 *     </tr>
 *     <tr>
 *       <td>12.</td>
 *       <td>ExpP</td>
 *       <td>&epsilon;</td>
 *       <td>{ SEMI }</td>
 *     </tr>
 *     <tr>
 *       <td>13.</td>
 *       <td>Tr</td>
 *       <td>Val TrP</td>
 *       <td>{ ID, FLOAT, INT, STRING }</td>
 *     </tr>
 *     <tr>
 *       <td>14.</td>
 *       <td>TrP</td>
 *       <td>*Val TrP</td>
 *       <td>{ TIMES }</td>
 *     </tr>
 *     <tr>
 *       <td>15.</td>
 *       <td>TrP</td>
 *       <td>/Val TrP</td>
 *       <td>{ DIVIDE }</td>
 *     </tr>
 *     <tr>
 *       <td>16.</td>
 *       <td>TrP</td>
 *       <td>&epsilon;</td>
 *       <td>{ MINUS, PLUS, SEMI }</td>
 *     </tr>
 *     <tr>
 *       <td>17.</td>
 *       <td>Ty</td>
 *       <td>float</td>
 *       <td>{ TYFLOAT }</td>
 *     </tr>
 *     <tr>
 *       <td>18.</td>
 *       <td>Ty</td>
 *       <td>int</td>
 *       <td>{ TYINT }</td>
 *     </tr>
 *     <tr>
 *       <td>19.</td>
 *       <td>Ty</td>
 *       <td>string</td>
 *       <td>{ TYSTRING }</td>
 *     </tr>
 *     <tr>
 *       <td>20.</td>
 *       <td>Val</td>
 *       <td>intVal</td>
 *       <td>{ INT }</td>
 *     </tr>
 *     <tr>
 *       <td>21.</td>
 *       <td>Val</td>
 *       <td>floatVal</td>
 *       <td>{ FLOAT }</td>
 *     </tr>
 *     <tr>
 *       <td>22.</td>
 *       <td>Val</td>
 *       <td>stringVal</td>
 *       <td>{ STRING }</td>
 *     </tr>
 *     <tr>
 *       <td>23.</td>
 *       <td>Val</td>
 *       <td>id</td>
 *       <td>{ ID }</td>
 *     </tr>
 *     <tr>
 *       <td>24.</td>
 *       <td>Op</td>
 *       <td>=</td>
 *       <td>{ ASSIGN }</td>
 *     </tr>
 *     <tr>
 *       <td>25.</td>
 *       <td>Op</td>
 *       <td>opAss</td>
 *       <td>{ OP_ASSIGN }</td>
 *     </tr>
 *   </tbody>
 * </table>
 *
 * 
 * @see Scanner
 * @see NodeAST
 * @see SyntacticException
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class Parser {

	/**
	 * La lista degli errori di compilazione rilevati durante l'analisi sintattica.
	 */
	private final List<SemanticError> errors;
	
	/**
	 * Lo scanner per leggere i {@link Token}
	 */
	private final Scanner scanner;
	
	/**
	 * Il log delle operazioni del parser, utilizzato per tracciare gli errori e gli eventi.
	 */
	private	final StringBuilder log;

	/**
     * Costruttore della classe Parser.
     * 
     * @param scanner lo scanner che fornisce i token da analizzare.
     * @throws SyntacticException se lo scanner e' null.
     */
	public Parser(Scanner scanner) throws SyntacticException {
		super();
		
		if (scanner == null) throw new SyntacticException(0, 0, "scanner non puo' essere null");
		
		this.scanner 	= scanner;
		this.errors 	= new ArrayList<>();	
		this.log 		= new StringBuilder("+-------------------------------+\n"
				   				   		  + "|            Parser             |\n"
				   				   		  + "+-------------------------------+\n");
	}
	
	/**
     * Verifica se ci sono errori di sintassi durante il parsing.
     * 
     * @return true se ci sono errori, false altrimenti.
     */
	public boolean hasErrors() {
		return errors.size() > 0;
	}
	
	/**
     * Restituisce la lista di errori di compilazione riscontrati durante il parsing.
     * 
     * @return la lista di errori di compilazione
     */
	public List<SemanticError> getErrors() {
		return List.copyOf(errors);
	}
	
	/**
     * Restituisce il log del parser.
     * 
     * @return log del parser
     */
	@Override
	public String toString() {
		return log.toString();
	}

	/**
     * Esegue il parsing del programma.
     * 
     * @return AST del programma.
     * @throws SyntacticException se si verificano errori sintattici.
     * @throws LexicalException se si verificano errori lessicali durante il parsing.
     */
	public NodeProgram parse() throws SyntacticException {
		try {
			NodeProgram program = parsePrg();
			scanner.close();
			
			logMessage("programma riconosciuto");
			
			return program;
			
		} catch (LexicalException e) {
			String exMessage = "errore scanner: " + e.getMessage();
			logError(exMessage);
			throw new SyntacticException(0, 0, exMessage, e);
		} catch (ASTException e) {
			String exMessage = "errore AST: " + e.getMessage();
			logError(exMessage);
			throw new SyntacticException(0, 0, exMessage, e);
		}
	}
	
	/**
     * Confronta il tipo del token corrente con il tipo previsto e consuma il token se corrispondono.
     * 
     * @param type il tipo di token previsto.
     * @return il token che e' stato consumato.
     * @throws SyntacticException se il tipo del token non corrisponde al tipo previsto.
     * @throws LexicalException se si verificano errori lessicali.
     */
	private Token match(TokenType type) throws SyntacticException, LexicalException {
		Token token = scanner.peekToken();

		if (type.equals(token.getType())) return scanner.nextToken();

		scanner.close();
		String exMessage = "token non riconosciuto: " + token.toString() + " (tipo token aspettato: " + type + ")";
		logError(token.getLine(), token.getColumn(), exMessage);
		throw new SyntacticException(token.getLine(), token.getColumn(), exMessage);
	}
	
	/**
	 * Analizza la struttura di un programma. Implementa la regola:
	 * 
     * <table border="1">
	 *   <thead>
	 *     <tr>
	 *       <th>Num.</th>
	 *       <th>LHS</th>
	 *       <th>RHS</th>
	 *       <th>Predict</th>
	 *     </tr>
	 *   </thead>
	 *   <tbody>
	 *     <tr>
	 *       <td>0.</td>
	 *       <td>Prg</td>
	 *       <td>DSs $</td>
	 *       <td>{ TYFLOAT, TYINT, TYSTRING, ID, PRINT, EOF }</td>
	 *     </tr>
	 *   </tbody>
	 * </table>
     * 
     * @return un nodo rappresentante il programma.
     * @throws SyntacticException se si verificano errori sintattici.
     * @throws LexicalException se si verificano errori lessicali.
	 * @throws ASTException se si verificano errori durante la creazione dell'abstract syntax tree (AST).
     */
	private NodeProgram parsePrg() throws SyntacticException, LexicalException, ASTException {
		Token token = scanner.peekToken();
		List<NodeDeclarationStatement> declarationsStatements;

		switch (token.getType()) {
			case TYFLOAT:
			case TYINT:
			case TYSTRING:
			case ID:
			case PRINT:
			case EOF:
				declarationsStatements = parseDSs();
				match(TokenType.EOF);
				break;

			default:
				scanner.close();
				String exMessage = "token non riconosciuto: " + token.toString();
				logError(token.getLine(), token.getColumn(), exMessage);
				throw new SyntacticException(token.getLine(), token.getColumn(), exMessage);
		}

		return new NodeProgram(token.getLine(), token.getColumn(), declarationsStatements);
	}
	
	/**
     * Analizza una lista di dichiarazioni e/o istruzioni. Implementa le regole:
     * 
     * <table border="1">
	 *   <thead>
	 *     <tr>
	 *       <th>Num.</th>
	 *       <th>LHS</th>
	 *       <th>RHS</th>
	 *       <th>Predict</th>
	 *     </tr>
	 *   </thead>
	 *   <tbody>
	 *     <tr>
	 *       <td>1.</td>
	 *       <td>DSs</td>
	 *       <td>Dcl DSs</td>
	 *       <td>{ TYFLOAT, TYINT, TYSTRING }</td>
	 *     </tr>
	 *     <tr>
	 *       <td>2.</td>
	 *       <td>DSs</td>
	 *       <td>Stm DSs</td>
	 *       <td>{ ID, PRINT }</td>
	 *     </tr>
	 *     <tr>
	 *       <td>3.</td>
	 *       <td>DSs</td>
	 *       <td>&epsilon;</td>
	 *       <td>{ ID, PRINT }</td>
	 *     </tr>
	 *   </tbody>
	 * </table>
     * 
     * @return una lista di dichiarazioni e istruzioni.
     * @throws SyntacticException se si verificano errori sintattici.
     * @throws LexicalException se si verificano errori lessicali.
	 * @throws ASTException se si verificano errori durante la creazione dell'abstract syntax tree (AST).
     */
	private List<NodeDeclarationStatement> parseDSs() throws SyntacticException, LexicalException, ASTException {
		Token token = scanner.peekToken();
		List<NodeDeclarationStatement> declarationsStatements = new ArrayList<>();

		switch (token.getType()) {
			case TYFLOAT:
			case TYINT:
			case TYSTRING:
				declarationsStatements.add(parseDcl());
				declarationsStatements.addAll(parseDSs());
				break;

			case ID:
			case PRINT:
				declarationsStatements.add(parseStm());
				declarationsStatements.addAll(parseDSs());
				break;

			case EOF:
				break;

			default:
				scanner.close();
				String exMessage = "token non riconosciuto: " + token.toString();
				logError(token.getLine(), token.getColumn(), exMessage);
				throw new SyntacticException(token.getLine(), token.getColumn(), exMessage);
		}

		return declarationsStatements;
	}
	
	/**
     * Analizza una dichiarazione. Implementa la regola:
     * 
     * <table border="1">
	 *   <thead>
	 *     <tr>
	 *       <th>Num.</th>
	 *       <th>LHS</th>
	 *       <th>RHS</th>
	 *       <th>Predict</th>
	 *     </tr>
	 *   </thead>
	 *   <tbody>
	 *     <tr>
	 *       <td>4.</td>
	 *       <td>Dcl</td>
	 *       <td>Ty id DclP</td>
	 *       <td>{ TYFLOAT, TYINT, TYSTRING }</td>
	 *     </tr>
	 *   </tbody>
	 * </table> 
     * 
     * @return il nodo dichiarativo.
     * @throws SyntacticException se si verificano errori sintattici.
     * @throws LexicalException se si verificano errori lessicali.
	 * @throws ASTException se si verificano errori durante la creazione dell'abstract syntax tree (AST).
     */
	private NodeDeclaration parseDcl() throws SyntacticException, LexicalException, ASTException {
		Token token = scanner.peekToken();
		NodeId id;
		NodeDeclaration declaration;
		NodeExpression expression;

		switch (token.getType()) {
			case TYFLOAT: 
				parseTy();
				id = new NodeId(scanner.peekToken().getLine(), scanner.peekToken().getColumn(), match(TokenType.ID).getValue());
				expression = parseDclP();
				declaration = new NodeDeclaration(token.getLine(), token.getColumn(), LanguageType.FLOAT, id, expression);
				break;
			
			case TYINT: 
				parseTy();
				id = new NodeId(scanner.peekToken().getLine(), scanner.peekToken().getColumn(), match(TokenType.ID).getValue());
				expression = parseDclP();
				declaration = new NodeDeclaration(token.getLine(), token.getColumn(), LanguageType.INT, id, expression);
				break;
		
			case TYSTRING: 
				parseTy();
				id = new NodeId(scanner.peekToken().getLine(), scanner.peekToken().getColumn(), match(TokenType.ID).getValue());
				expression = parseDclP();
				declaration = new NodeDeclaration(token.getLine(), token.getColumn(), LanguageType.STRING, id, expression);
				break;
		
			default: 
				scanner.close();
				String exMessage = "dichiarazione non riconosciuta: " + token.toString();
				logError(token.getLine(), token.getColumn(), exMessage);
				throw new SyntacticException(token.getLine(), token.getColumn(), exMessage);
		
		}

		logMessage(declaration.toString());

		return declaration;
	}
	
	/**
     * Analizza la parte successiva a una dichiarazione. Implementa le regole:
     * 
     * <table border="1">
	 *   <thead>
	 *     <tr>
	 *       <th>Num.</th>
	 *       <th>LHS</th>
	 *       <th>RHS</th>
	 *       <th>Predict</th>
	 *     </tr>
	 *   </thead>
	 *   <tbody>
	 *     <tr>
	 *       <td>5.</td>
	 *       <td>DclP</td>
	 *       <td>;</td>
	 *       <td>{ SEMI }</td>
	 *     </tr>
	 *     <tr>
	 *       <td>6.</td>
	 *       <td>DclP</td>
	 *       <td>= Exp;</td>
	 *       <td>{ ASSIGN }</td>
	 *     </tr>
	 *   </tbody>
	 * </table> 
     * 
     * @return l'espressione da assegnare, se presente.
     * @throws SyntacticException se si verificano errori sintattici.
     * @throws LexicalException se si verificano errori lessicali.
	 * @throws ASTException se si verificano errori durante la creazione dell'abstract syntax tree (AST).
     */
	private NodeExpression parseDclP() throws SyntacticException, LexicalException, ASTException {
		Token token = scanner.peekToken();
		NodeExpression expression;

		switch (token.getType()) {
			case SEMI: 
				match(TokenType.SEMI);
				expression = null;
				break;
		
			case ASSIGN: 
				match(TokenType.ASSIGN);
				expression = parseExp();
				match(TokenType.SEMI);
				break;
		
			default: 
				scanner.close();
				String exMessage = "dichiarazione non riconosciuta: " + token.toString();
				logError(token.getLine(), token.getColumn(), exMessage);
				throw new SyntacticException(token.getLine(), token.getColumn(), exMessage);
		}

		return expression;
	}

	/**
     * Analizza un'istruzione. Implementa le regole:
     * 
     * <table border="1">
	 *   <thead>
	 *     <tr>
	 *       <th>Num.</th>
	 *       <th>LHS</th>
	 *       <th>RHS</th>
	 *       <th>Predict</th>
	 *     </tr>
	 *   </thead>
	 *   <tbody>
	 *     <tr>
	 *       <td>7.</td>
	 *       <td>Stm</td>
	 *       <td>id Op Exp;</td>
	 *       <td>{ ID }</td>
	 *     </tr>
	 *     <tr>
	 *       <td>8.</td>
	 *       <td>Stm</td>
	 *       <td>print id;</td>
	 *       <td>{ PRINT }</td>
	 *     </tr>
	 *   </tbody>
	 * </table> 
     * 
     * @return il nodo dell'istruzione.
     * @throws SyntacticException se si verificano errori sintattici.
     * @throws LexicalException se si verificano errori lessicali.
	 * @throws ASTException se si verificano errori durante la creazione dell'abstract syntax tree (AST).
     */
	private NodeStatement parseStm() throws SyntacticException, LexicalException, ASTException {
		Token token = scanner.peekToken();
		NodeId id;
		LanguageOperator operator;
		NodeExpression expression;
		NodeStatement statement;

		switch (token.getType()) {
			case ID: 
				id = new NodeId(token.getLine(), token.getColumn(), match(TokenType.ID).getValue());
				operator = parseOp();
				expression = parseExp();
				match(TokenType.SEMI);
				statement = new NodeAssign(token.getLine(), token.getColumn(), id, operator, expression);
				break;
		
			case PRINT: 
				match(TokenType.PRINT);
				id = new NodeId(scanner.peekToken().getLine(), scanner.peekToken().getColumn(), match(TokenType.ID).getValue());
				match(TokenType.SEMI);
				statement = new NodePrint(token.getLine(), token.getColumn(), id);
				break;
		
			default: 
				scanner.close();
				String exMessage = "istruzione non riconosciuta: " + token.toString();
				logError(token.getLine(), token.getColumn(), exMessage);
				throw new SyntacticException(token.getLine(), token.getColumn(), exMessage);
		}

		logMessage(statement.toString());

		return statement;
	}

	/**
     * Analizza un'espressione. Implementa la regola:
     * 
     * <table border="1">
	 *   <thead>
	 *     <tr>
	 *       <th>Num.</th>
	 *       <th>LHS</th>
	 *       <th>RHS</th>
	 *       <th>Predict</th>
	 *     </tr>
	 *   </thead>
	 *   <tbody>
	 *     <tr>
	 *       <td>9.</td>
	 *       <td>Exp</td>
	 *       <td>Tr ExpP</td>
	 *       <td>{ ID, FLOAT, INT, STRING }</td>
	 *     </tr>
	 *   </tbody>
	 * </table> 
     * 
     * @return il nodo dell'espressione.
     * @throws SyntacticException se si verificano errori sintattici.
     * @throws LexicalException se si verificano errori lessicali.
	 * @throws ASTException se si verificano errori durante la creazione dell'abstract syntax tree (AST).
     */
	private NodeExpression parseExp() throws SyntacticException, LexicalException, ASTException {
		Token token = scanner.peekToken();
		NodeExpression left;
		NodeExpression expression;

		switch (token.getType()) {
			case ID:
			case FLOAT:
			case INT:
			case STRING: 
				left = parseTr();
				expression = parseExpP(left);
				break;
		
			default: 
				scanner.close();
				String exMessage = "espressione non riconosciuta: " + token.toString();
				logError(token.getLine(), token.getColumn(), exMessage);
				throw new SyntacticException(token.getLine(), token.getColumn(), exMessage);
		}

		return expression;
	}
	
	/**
     * Analizza un'espressione. Implementa le regole:
     * 
     * <table border="1">
	 *   <thead>
	 *     <tr>
	 *       <th>Num.</th>
	 *       <th>LHS</th>
	 *       <th>RHS</th>
	 *       <th>Predict</th>
	 *     </tr>
	 *   </thead>
	 *   <tbody>
	 *     <tr>
	 *       <td>10.</td>
	 *       <td>ExpP</td>
	 *       <td>+Tr ExpP</td>
	 *       <td>{ PLUS }</td>
	 *     </tr>
	 *     <tr>
	 *       <td>11.</td>
	 *       <td>ExpP</td>
	 *       <td>-Tr ExpP</td>
	 *       <td>{ MINUS }</td>
	 *     </tr>
	 *     <tr>
	 *       <td>12.</td>
	 *       <td>ExpP</td>
	 *       <td>&epsilon;</td>
	 *       <td>{ SEMI }</td>
	 *     </tr>
	 *   </tbody>
	 * </table> 
     * 
     * @return il nodo del termine.
     * @throws SyntacticException se si verificano errori sintattici.
     * @throws LexicalException se si verificano errori lessicali.
	 * @throws ASTException se si verificano errori durante la creazione dell'abstract syntax tree (AST).
     */
	private NodeExpression parseExpP(NodeExpression left) throws SyntacticException, LexicalException, ASTException {
		Token token = scanner.peekToken();
		NodeExpression right;
		NodeExpression expression;

		switch (token.getType()) {
			case PLUS: 
				match(TokenType.PLUS);
				right = parseTr();
				expression = parseExpP(new NodeBinaryOperation(token.getLine(), token.getColumn(), left, LanguageOperator.PLUS, right));
				break;
		
			case MINUS: 
				match(TokenType.MINUS);
				right = parseTr();
				expression = parseExpP(new NodeBinaryOperation(token.getLine(), token.getColumn(), left, LanguageOperator.MINUS, right));
				break;
		
			case SEMI: 
				expression = left;
				break;
		
			default: 
				scanner.close();
				String exMessage = "espressione non riconosciuta: " + token.toString();
				logError(token.getLine(), token.getColumn(), exMessage);
				throw new SyntacticException(token.getLine(), token.getColumn(), exMessage);
		}

		return expression;
	}

	/**
     * Analizza un'espressione. Implementa la regola:
     * 
     * <table border="1">
	 *   <thead>
	 *     <tr>
	 *       <th>Num.</th>
	 *       <th>LHS</th>
	 *       <th>RHS</th>
	 *       <th>Predict</th>
	 *     </tr>
	 *   </thead>
	 *   <tbody>
	 *     <tr>
	 *       <td>13.</td>
	 *       <td>Tr</td>
	 *       <td>Val TrP</td>
	 *       <td>{ ID, FLOAT, INT, STRING }</td>
	 *     </tr>
	 *   </tbody>
	 * </table> 
     * 
     * @return il nodo del termine.
     * @throws SyntacticException se si verificano errori sintattici.
     * @throws LexicalException se si verificano errori lessicali.
	 * @throws ASTException se si verificano errori durante la creazione dell'abstract syntax tree (AST).
     */
	private NodeExpression parseTr() throws SyntacticException, LexicalException, ASTException {
		Token token = scanner.peekToken();
		NodeExpression left;
		NodeExpression expression;

		switch (token.getType()) {
			case ID:
			case FLOAT:
			case INT:
			case STRING: 
				left = parseVal();
				expression = parseTrP(left);
				break;
		
			default: 
				scanner.close();
				String exMessage = "espressione non riconosciuta: " + token.toString();
				logError(token.getLine(), token.getColumn(), exMessage);
				throw new SyntacticException(token.getLine(), token.getColumn(), exMessage);
		}

		return expression;
	}

	/**
	 * Analizza un'espressione. Implementa le regole:
	 * 
	 * <table border="1">
	 *   <thead>
	 *     <tr>
	 *       <th>Num.</th>
	 *       <th>LHS</th>
	 *       <th>RHS</th>
	 *       <th>Predict</th>
	 *     </tr>
	 *   </thead>
	 *   <tbody>
	 *     <tr>
	 *       <td>14.</td>
	 *       <td>TrP</td>
	 *       <td>*Val TrP</td>
	 *       <td>{ TIMES }</td>
	 *     </tr>
	 *     <tr>
	 *       <td>15.</td>
	 *       <td>TrP</td>
	 *       <td>/Val TrP</td>
	 *       <td>{ DIVIDE }</td>
	 *     </tr>
	 *     <tr>
	 *       <td>16.</td>
	 *       <td>TrP</td>
	 *       <td>&epsilon;</td>
	 *       <td>{ MINUS, PLUS, SEMI }</td>
	 *     </tr>
	 *   </tbody>
	 * </table> 
	 * 
	 * @param left il nodo di input che rappresenta il lato sinistro del termine.
	 * @return un nodo che rappresenta l'operazione binaria analizzata.
	 * @throws SyntacticException se si verificano errori sintattici.
     * @throws LexicalException se si verificano errori lessicali.
	 * @throws ASTException se si verificano errori durante la creazione dell'abstract syntax tree (AST).
	 * 
	 */
	private NodeExpression parseTrP(NodeExpression left) throws SyntacticException, LexicalException, ASTException {
		Token token = scanner.peekToken();
		NodeExpression right;
		NodeExpression expression;

		switch (token.getType()) {
			case TIMES: 
				match(TokenType.TIMES);
				right = parseVal();
				expression = parseTrP(new NodeBinaryOperation(token.getLine(), token.getColumn(), left, LanguageOperator.TIMES, right));
				break;
		
			case DIVIDE: 
				match(TokenType.DIVIDE);
				right = parseVal();
				expression = parseTrP(new NodeBinaryOperation(token.getLine(), token.getColumn(), left, LanguageOperator.DIVIDE, right));
				break;
		
			case MINUS:
			case PLUS:
			case SEMI: 
				expression = left;
				break;
				
			default: 
				scanner.close();
				String exMessage = "espressione non riconosciuta: " + token.toString();
				logError(token.getLine(), token.getColumn(), exMessage);
				throw new SyntacticException(token.getLine(), token.getColumn(), exMessage);
		}

		return expression;
	}

	/**
     * Analizza un tipo di dato (float, int, string). Implementa la regole:
     * 
     * <table border="1">
	 *   <thead>
	 *     <tr>
	 *       <th>Num.</th>
	 *       <th>LHS</th>
	 *       <th>RHS</th>
	 *       <th>Predict</th>
	 *     </tr>
	 *   </thead>
	 *   <tbody>
	 *     <tr>
	 *       <td>17.</td>
	 *       <td>Ty</td>
	 *       <td>float</td>
	 *       <td>{ TYFLOAT }</td>
	 *     </tr>
	 *     <tr>
	 *       <td>18.</td>
	 *       <td>Ty</td>
	 *       <td>int</td>
	 *       <td>{ TYINT }</td>
	 *     </tr>
	 *     <tr>
	 *       <td>19.</td>
	 *       <td>Ty</td>
	 *       <td>string</td>
	 *       <td>{ TYSTRING }</td>
	 *     </tr>
	 *   </tbody>
	 * </table> 
     * 
     * @throws SyntacticException se si verificano errori sintattici.
     * @throws LexicalException se si verificano errori lessicali.
     */
	private void parseTy() throws SyntacticException, LexicalException {
		Token token = scanner.peekToken();

		switch (token.getType()) {
			case TYFLOAT: 
				match(TokenType.TYFLOAT);
				break;
		
			case TYINT: 
				match(TokenType.TYINT);
				break;
		
			case TYSTRING: 
				match(TokenType.TYSTRING);
				break;
		
			default: 
				scanner.close();
				String exMessage = "tipo non riconosciuto: " + token.toString();
				logError(token.getLine(), token.getColumn(), exMessage);
				throw new SyntacticException(token.getLine(), token.getColumn(), exMessage);
		}
	}

	/**
	 * Analizza un valore. Implementa le regole:
	 * 
	 * <table border="1">
	 *   <thead>
	 *     <tr>
	 *       <th>Num.</th>
	 *       <th>LHS</th>
	 *       <th>RHS</th>
	 *       <th>Predict</th>
	 *     </tr>
	 *   </thead>
	 *   <tbody>
	 *     <tr>
	 *       <td>20.</td>
	 *       <td>Val</td>
	 *       <td>intVal</td>
	 *       <td>{ INT }</td>
	 *     </tr>
	 *     <tr>
	 *       <td>21.</td>
	 *       <td>Val</td>
	 *       <td>floatVal</td>
	 *       <td>{ FLOAT }</td>
	 *     </tr>
	 *     <tr>
	 *       <td>22.</td>
	 *       <td>Val</td>
	 *       <td>stringVal</td>
	 *       <td>{ STRING }</td>
	 *     </tr>
	 *     <tr>
	 *       <td>23.</td>
	 *       <td>Val</td>
	 *       <td>id</td>
	 *       <td>{ ID }</td>
	 *     </tr>
	 *   </tbody>
	 * </table> 
	 * 
	 * @return il nodo del valore.
	 * @throws SyntacticException se si verificano errori sintattici.
     * @throws LexicalException se si verificano errori lessicali.
	 * @throws ASTException se si verificano errori durante la creazione dell'abstract syntax tree (AST).
	 */
	private NodeExpression parseVal() throws SyntacticException, LexicalException, ASTException {
		Token token = scanner.peekToken();
		String value;
		NodeExpression expression;

		switch (token.getType()) {
			case INT:
				value = match(TokenType.INT).getValue();
				expression = new NodeConstant(token.getLine(), token.getColumn(), LanguageType.INT, value);
				break;

			case FLOAT:
				value = match(TokenType.FLOAT).getValue();
				expression = new NodeConstant(token.getLine(), token.getColumn(), LanguageType.FLOAT, value);
				break;
				
			case STRING:
				value = match(TokenType.STRING).getValue();
				expression = new NodeConstant(token.getLine(), token.getColumn(), LanguageType.STRING, value);
				break;
				
			case ID:
				expression = new NodeDereference(token.getLine(), token.getColumn(), new NodeId(token.getLine(), token.getColumn(), match(TokenType.ID).getValue()));
				break;

			default:
				scanner.close();
				String exMessage = "valore non riconosciuto: " + token.toString();
				logError(token.getLine(), token.getColumn(), exMessage);
				throw new SyntacticException(token.getLine(), token.getColumn(), exMessage);
		}

		return expression;
	}
	
	/**
	 * Analizza un operatore di assegnamento. Implementa le regole:
	 * 
	 * <table border="1">
	 *   <thead>
	 *     <tr>
	 *       <th>Num.</th>
	 *       <th>LHS</th>
	 *       <th>RHS</th>
	 *       <th>Predict</th>
	 *     </tr>
	 *   </thead>
	 *   <tbody>
	 *     <tr>
	 *       <td>24.</td>
	 *       <td>Op</td>
	 *       <td>=</td>
	 *       <td>{ ASSIGN }</td>
	 *     </tr>
	 *     <tr>
	 *       <td>25.</td>
	 *       <td>Op</td>
	 *       <td>opAss</td>
	 *       <td>{ OP_ASSIGN }</td>
	 *     </tr>
	 *   </tbody>
	 * </table> 
	 * 
	 * @return l'operatore di assegnamento.
	 * @throws SyntacticException se si verificano errori sintattici.
     * @throws LexicalException se si verificano errori lessicali.
	 */
	private LanguageOperator parseOp() throws SyntacticException, LexicalException {
		Token token = scanner.peekToken();
		LanguageOperator operator;

		switch (token.getType()) {
			case ASSIGN: 
				match(TokenType.ASSIGN);
				operator = null;
				break;
		
			case OP_ASSIGN: 
				operator = LanguageOperator.getLanguageOperator(match(TokenType.OP_ASSIGN).getValue());
				break;
		
			default: 
				scanner.close();
				String exMessage = "operatore non riconosciuto: " + token.toString();
				logError(token.getLine(), token.getColumn(), exMessage);
				throw new SyntacticException(token.getLine(), token.getColumn(), exMessage);
		}

		return operator;
	}

	/**
	 * Aggiunge un messaggio al log.
	 * 
	 * @param message il messaggio da aggiungere
	 */
	private void logMessage(String message) {
		log.append("[+] ").append(message).append("\n");
	}
	
	/**
	 * Aggiunge un errore al log.
	 * 
	 * @param errorMessage il messaggio dell'errore
	 */
	private void logError(String errorMessage) {
		log.append("[-] ").append(errorMessage).append("\n");
	}
	
	/**
	 * Aggiunge un errore al log con informazioni su riga e colonna.
	 * 
	 * @param line la riga dell'errore
	 * @param column la colonna dell'errore
	 * @param errorMessage il messaggio dell'errore
	 */
	private void logError(int line, int column, String errorMessage) {
		logError(errorMessage);
		
		try {
			errors.add(new SemanticError(line, column, errorMessage));
			
		} catch (CompilerException e) {
			logError(e.getMessage());
		}
	}
	
}
