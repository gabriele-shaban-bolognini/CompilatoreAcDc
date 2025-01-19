package scanner;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.PushbackReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import compiler.CompilerException;
import token.Token;
import token.TokenException;
import token.TokenType;
import visitor.SemanticError;

/**
 * Classe per analizzare un file sorgente e generare i relativi token.
 * 
 * Lo Scanner legge carattere per carattere il file sorgente e lo suddivide in token
 * in base al tipo (identificatori, numeri, stringhe, operatori, ecc.).
 * I token sono poi utilizzati per la fase di parsing.
 * 
 * @see Token
 * @see TokenType
 * @see LexicalException
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class Scanner {
	
	/**
     * Larghezza predefinita della tabulazione.
     */
	static public final int DEFAULT_TAB_WIDTH = 4;

	/**
     * Carattere di fine file.
     */
	static private final char EOF = (char) -1; 

	/**
     * Delimitatore per le stringhe.
     */
	static private final char STRING_DELIMITER = '"'; 

	/**
     * Caratteri da ignorare durante l'analisi (es. spazi, tabulazioni, ritorni a capo).
     */
	static private final List<Character> SKIP_CHARS = List.of(
			' ', '\n', '\t', '\r');			
	
	/**
	 * Lista di caratteri che rappresentano le lettere dell'alfabeto (sia maiuscole che minuscole).
	 */
	static private final List<Character> LETTERS = List.of(
			'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z',
			'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z');
	
	/**
	 * Lista di caratteri che rappresentano le cifre numeriche.
	 */
	static private final List<Character> DIGITS = List.of(
			'0', '1', '2', '3', '4', '5', '6', '7', '8', '9');
	
	/**
	 * Lista di caratteri extra utilizzati nelle stringhe.
	 */
	static private final List<Character> STRINGS_EXTRA_CHARS= List.of(
			'!', '#', '$', '%', '&', '(', ')', '*', '+', ',', '-', '.', '/', ':', ';', '<', '=', '>', '?', '@', '\\', '^', '`', '{', '|', '}', '~', ' ', '\r', '\t');
	
	/**
	 * Mappa che associa ogni operatore a un tipo di token corrispondente.
	 * Utilizzata per riconoscere gli operatori matematici nel linguaggio.
	 */
	static private final Map<Character, TokenType> OPERATOR_TOKENTYPE = Map.of(	
			'+',		TokenType.PLUS,
			'-', 	 	TokenType.MINUS,
			'*', 	 	TokenType.TIMES,
			'/', 	 	TokenType.DIVIDE); 
	
	/**
	 * Mappa che associa ogni delimitatore a un tipo di token corrispondente.
	 * Utilizzata per riconoscere i delimitatori nel linguaggio.
	 */
	static private final Map<Character, TokenType> DELIMITER_TOKENTYPE = Map.of(
			'=',  		TokenType.ASSIGN, 
			';',     	TokenType.SEMI,
			EOF,		TokenType.EOF);
	
	/**
	 * Mappa che associa ogni parola chiave a un tipo di token corrispondente.
	 * Utilizzata per riconoscere le parole chiave nel linguaggio.
	 */
	static private final Map<String, TokenType>	KEYWORDS_TOKENTYPE = Map.of(
			"int",   	TokenType.TYINT,
			"float", 	TokenType.TYFLOAT,
			"string", 	TokenType.TYSTRING,
			"print", 	TokenType.PRINT); 
	
	
	
	/**
	 * Il lettore utilizzato per leggere il file sorgente.
	 */
	private final PushbackReader reader;
	
	/**
	 * Il nome del file sorgente da cui vengono letti i dati.
	 */
	private final String fileName;
	
	/**
	 * La larghezza della tabulazione utilizzata nel file sorgente.
	 */
	private final int tabWidth; 
	
	/**
	 * Il log delle operazioni dello scanner, utilizzato per tracciare gli errori e gli eventi.
	 */
	private final StringBuilder log;
	
	/**
	 * La lista degli errori di compilazione rilevati durante l'analisi lessicale.
	 */
	private final List<SemanticError> errors;
	
	/**
	 * Il numero di riga corrente nel file sorgente.
	 */
	private int line;
	
	/**
	 * Il numero di colonna corrente nel file sorgente.
	 */
	private int column;
	
	/**
	 * Il prossimo token da restituire.
	 */
	private	Token nextToken;
	
	/**
	 * Il numero di riga in cui è stato trovato l'attuale token.
	 */
	private int lineOfCurrentToken;
	
	/**
	 * La colonna di inizio dell'attuale token.
	 */
	private int firstColumnOfCurrentToken;
	
	/**
     * Crea uno Scanner per il file specificato.
     * 
     * @param fileName il nome del file sorgente
     * @param tabWidth la larghezza della tabulazione
     * @throws LexicalException se il file non puo' essere aperto o il tabWidth e' invalido
     */
	public Scanner(String fileName, int tabWidth) throws LexicalException {
		super();
		
		if (tabWidth < 1) throw new LexicalException(0, 0, "tabWidth deve essere maggiore di 0");

		try {
			reader = new PushbackReader(new FileReader(fileName));
		} catch (NullPointerException e) {
			throw new LexicalException(0, 0, "fileName non puo' essere null", e);
		} catch (FileNotFoundException e) {
			throw new LexicalException(0, 0, "errore apertura file: " + e.getMessage(), e);
		}
		
		this.fileName 	= fileName;
		this.tabWidth 	= tabWidth;
		this.line 		= 1;
		this.column		= 1;
		this.nextToken 	= null;
		this.errors 	= new ArrayList<>();
		this.log 		= new StringBuilder("+-------------------------------+\n"
			   		  					  + "|            Scanner            |\n"
			   		  					  + "+-------------------------------+\n");
		
		logMessage("file = \"" + fileName + "\"");
		logMessage("tab = " + tabWidth);
	}
	
	/**
     * Crea uno Scanner per il file specificato con una larghezza di tabulazione predefinita.
     * 
     * @param fileName il nome del file sorgente
     * @throws LexicalException se il file non puo' essere aperto
     */
	public Scanner(String fileName) throws LexicalException {
		this(fileName, DEFAULT_TAB_WIDTH);
	}
	
	/**
     * Verifica se ci sono errori nel processo di scansione.
     * 
     * @return true se ci sono errori, false altrimenti
     */
	public boolean hasErrors() {
		return errors.size() > 0;
	}
	
	/**
     * Restituisce la lista degli errori riscontrati durante la scansione.
     * 
     * @return lista di errori
     */
	public List<SemanticError> getErrors() {
		return List.copyOf(errors);
	}
	
	/**
     * Restituisce il log dello scanner.
     * 
     * @return log dello scanner
     */
	@Override
	public String toString() {
		return log.toString();
	}

	/**
     * Restituisce il nome del file sorgente analizzato.
     * 
     * @return nome del file sorgente
     */
	public String getFileName() {
		return fileName;
	}

	/**
     * Restituisce la larghezza della tabulazione utilizzata.
     * 
     * @return larghezza della tabulazione
     */
	public int getTabWidth() {
		return tabWidth;
	}

	/**
     * Restituisce il numero della riga corrente.
     * 
     * @return numero della riga
     */
	public int getLine() {
		return line;
	}

	/**
     * Restituisce il numero della colonna corrente.
     * 
     * @return numero della colonna
     */
	public int getColumn() {
		return column;
	}

	/**
     * Chiude lo scanner e rilascia le risorse.
     * 
     * @throws LexicalException se si verifica un errore durante la chiusura dello scanner
     */
	public void close() throws LexicalException {
		try {
	        reader.close();
	        logMessage("scanner chiuso");
	    } catch (IOException e) {
	    	String exMessage = "errore chiusura scanner:" + e.getMessage() + "\n";
	        logError(exMessage);
	        throw new LexicalException(0, 0, exMessage, e);
	    }
	}
	
	/**
     * Restituisce e consuma il prossimo token disponibile nel file sorgente.
     * 
     * @return il prossimo {@link Token}
     * @throws LexicalException se si verifica un errore durante l'analisi
     */
	public Token nextToken() throws LexicalException  {
		if (nextToken != null) {
			Token currentToken = nextToken;
			nextToken = null;
			
			return currentToken;
		}
		
		try {
			Token token = null;
			char nextChar = peekChar();
			
			while (SKIP_CHARS.contains(nextChar)) {
				readChar();
				nextChar = peekChar();
			}

			lineOfCurrentToken = line;
			firstColumnOfCurrentToken = column;
			
			if (nextChar == STRING_DELIMITER) 						token = scanString();
			else if (LETTERS.contains(nextChar) || nextChar == '_') token = scanId();
			else if (DIGITS.contains(nextChar)) 					token = scanNumber();
			else if (OPERATOR_TOKENTYPE.containsKey(nextChar)) 		token = scanOperator();
			else if (DELIMITER_TOKENTYPE.containsKey(nextChar)) 	token = scanDelimiter();
			
			if (token == null) {
				String exMessage = String.format("[%d:%d] carattere non riconosciuto ('%c')", lineOfCurrentToken, firstColumnOfCurrentToken, nextChar);
				readChar();
				throw new LexicalException(lineOfCurrentToken, firstColumnOfCurrentToken, exMessage);
			}
			
			logMessage(token.toString());
			
			return token;
			
		} catch (IOException e) {
			String exMessage = "errore lettura file: " + (e.getMessage() == "Stream closed" ? "scanner chiuso" : e.getMessage());
			logError(exMessage);
			throw new LexicalException(lineOfCurrentToken, firstColumnOfCurrentToken, exMessage, e);
			
		} catch (TokenException e) {
			String exMessage = "errore creazione token: " + e.getMessage();
			logError(exMessage);
			throw new LexicalException(lineOfCurrentToken, firstColumnOfCurrentToken, exMessage, e);

		} catch (LexicalException e) {
			logError(lineOfCurrentToken, firstColumnOfCurrentToken, e.getMessage());
			throw e;
		} 

	}

	/**
     * Restituisce il prossimo token disponibile nel file sorgente senza consumarlo.
     * 
     * @return il prossimo {@link Token}
     * @throws LexicalException se si verifica un errore durante l'analisi
     */
	public Token peekToken() throws LexicalException {
		if (nextToken != null) return nextToken;
		
		nextToken = nextToken();
		return nextToken;
	}
	
	/**
	 * Analizza una stringa e crea il relativo token.
	 * 
	 * @return il token di tipo stringa
	 * @throws LexicalException se la stringa non è riconosciuta
	 * @throws IOException se si verifica un errore di lettura
	 * @throws TokenException se si verficano errori durante la creazione del token.
	 */
	private Token scanString() throws LexicalException, IOException, TokenException {
		StringBuilder value = new StringBuilder();
		readChar();
		char nextChar = peekChar();

		while (LETTERS.contains(nextChar) || DIGITS.contains(nextChar) || STRINGS_EXTRA_CHARS.contains(nextChar)) {
			if (nextChar == '\\') {
				readChar();
				nextChar = peekChar();

				switch (nextChar) {
				case 'n':
					readChar();
					value.append('\n');
					nextChar = peekChar();
					continue;
					
				case 't':
					readChar();
					value.append('\t');
					nextChar = peekChar();
					continue;
					
				case 'r':
					readChar();
					value.append('\r');
					nextChar = peekChar();
					continue;
					
				case '\\':
				case STRING_DELIMITER:
					value.append(readChar());
					nextChar = peekChar();
					continue;
				}

				value.append('\\');

				while (nextChar != EOF && nextChar != STRING_DELIMITER) {
					value.append(readChar());
					nextChar = peekChar();
				}
				readChar();

				throw new LexicalException(lineOfCurrentToken, firstColumnOfCurrentToken, String.format("[%d:%d] stringa non riconosciuta (\"%s\"): dopo '\\' va inserito '\\' o '%c'", lineOfCurrentToken, firstColumnOfCurrentToken, value.toString(), STRING_DELIMITER));
			}

			value.append(readChar());
			nextChar = peekChar();
		}

		if (nextChar == STRING_DELIMITER) {
			readChar();
			return new Token(lineOfCurrentToken, firstColumnOfCurrentToken, TokenType.STRING, value.toString());
		}

		while (nextChar != EOF && nextChar != STRING_DELIMITER) {
			value.append(readChar());
			nextChar = peekChar();
		}
		readChar();

		throw new LexicalException(lineOfCurrentToken, firstColumnOfCurrentToken, String.format("[%d:%d] stringa non riconosciuta (\"%s\")", lineOfCurrentToken, firstColumnOfCurrentToken, value.toString()));

	}
	
	/**
	 * Analizza un identificatore e crea il relativo token.
	 * 
	 * @return il token di tipo identificatore
	 * @throws LexicalException se l'identificatore non è riconosciuto
	 * @throws IOException se si verifica un errore di lettura
	 * @throws TokenException  se si verficano errori durante la creazione del token.
	 */
    private Token scanId() throws LexicalException, IOException, TokenException {
		StringBuilder value = new StringBuilder();
		char nextChar = peekChar();

		while (LETTERS.contains(nextChar) || DIGITS.contains(nextChar) || nextChar == '_') {
			value.append(readChar());
			nextChar = peekChar();
		}

		if (DELIMITER_TOKENTYPE.containsKey(nextChar) || OPERATOR_TOKENTYPE.containsKey(nextChar) || SKIP_CHARS.contains(nextChar))
			return new Token(lineOfCurrentToken, firstColumnOfCurrentToken, KEYWORDS_TOKENTYPE.getOrDefault(value.toString(), TokenType.ID), value.toString());

		while (!DELIMITER_TOKENTYPE.containsKey(nextChar) && !OPERATOR_TOKENTYPE.containsKey(nextChar) && !SKIP_CHARS.contains(nextChar)) {
			value.append(readChar());
			nextChar = peekChar();
		}

		throw new LexicalException(lineOfCurrentToken, firstColumnOfCurrentToken, String.format("[%d:%d] id non riconosciuto (\"%s\")", lineOfCurrentToken, firstColumnOfCurrentToken, value.toString()));
	}
	
    /**
     * Analizza un operatore e crea il relativo token.
     * 
     * @return il token dell'operatore
     * @throws LexicalException se l'operatore non è riconosciuto
     * @throws IOException se si verifica un errore di lettura
     * @throws TokenException se si verficano errori durante la creazione del token.
     */
	private Token scanOperator() throws LexicalException, IOException, TokenException {
		char currentChar = readChar();

		if (peekChar() == '=') {
			readChar();
			return new Token(lineOfCurrentToken, firstColumnOfCurrentToken, TokenType.OP_ASSIGN, String.valueOf(currentChar));
		} 
		else return new Token(lineOfCurrentToken, firstColumnOfCurrentToken, OPERATOR_TOKENTYPE.get(currentChar));
	}

	/**
	 * Analizza un delimitatore e crea il relativo token.
	 * 
	 * @return il token del delimitatore
	 * @throws LexicalException se il delimitatore non è riconosciuto
	 * @throws IOException se si verifica un errore di lettura
	 * @throws TokenException se si verficano errori durante la creazione del token.
	 */
	private Token scanDelimiter() throws LexicalException, IOException, TokenException {
		return new Token(line, firstColumnOfCurrentToken, DELIMITER_TOKENTYPE.get(readChar()));
	}

	/**
	 * Analizza un numero e crea il relativo token.
	 * 
	 * @return il token del numero
	 * @throws LexicalException se il numero non è riconosciuto
	 * @throws IOException se si verifica un errore di lettura
	 * @throws TokenException se si verficano errori durante la creazione del token. 
	 */
	private Token scanNumber() throws LexicalException, IOException, TokenException {
		StringBuilder value = new StringBuilder();
		char nextChar = peekChar();

		while (DIGITS.contains(nextChar)) {
			value.append(readChar());
			nextChar = peekChar();
		}

		if (nextChar == '.') {
			value.append(readChar());
			nextChar = peekChar();
			int decimalsCount = 0;

			while (DIGITS.contains(nextChar)) {
				value.append(readChar());
				if (++decimalsCount > 5) 
					throw new LexicalException(lineOfCurrentToken, firstColumnOfCurrentToken, String.format("[%d:%d] numero non riconosciuto (%s): piu' di 5 cifre decimali", lineOfCurrentToken, firstColumnOfCurrentToken, value.toString()));

				nextChar = peekChar();
			}
		}

		if (value.length() > 1 && value.charAt(0) == '0' && value.charAt(1) != '.')
			throw new LexicalException(lineOfCurrentToken, firstColumnOfCurrentToken, String.format("[%d:%d] numero non riconosciuto (%s): inizia per 0", lineOfCurrentToken, firstColumnOfCurrentToken, value.toString()));

		if (nextChar == EOF || OPERATOR_TOKENTYPE.containsKey(nextChar) || DELIMITER_TOKENTYPE.containsKey(nextChar) || SKIP_CHARS.contains(nextChar))
			return new Token(lineOfCurrentToken, firstColumnOfCurrentToken, value.toString().contains(".") ? TokenType.FLOAT : TokenType.INT, value.toString());

		while (!DELIMITER_TOKENTYPE.containsKey(nextChar) && !SKIP_CHARS.contains(nextChar)) {
			value.append(readChar());
			nextChar = peekChar();
		}

		throw new LexicalException(lineOfCurrentToken, firstColumnOfCurrentToken, String.format("[%d:%d] numero non riconosciuto (%s)", lineOfCurrentToken, firstColumnOfCurrentToken, value.toString()));
	}
	
	/**
	 * Legge e consuma un carattere dal file sorgente.
	 * 
	 * @return il carattere letto
	 * @throws IOException se si verifica un errore di lettura
	 */
	private char readChar() throws IOException {
		char character = (char) reader.read();
		
		switch (character) {
			case '\n': {
				++line;
				column = 1;
				break;
			}
			case '\t': {
				column += tabWidth - ((column - 1) % tabWidth);
				break;
			}
			case EOF: {
				break;
			}
			default: {
				++column;
				break;
			}
		}
		
		return character;
	}

	/**
	 * Legge un carattere dal file sorgente senza consumarlo.
	 * 
	 * @return il carattere letto
	 * @throws IOException se si verifica un errore di lettura
	 */
	private char peekChar() throws IOException {
		char c = (char) reader.read();
		
		reader.unread(c);
		
		return c;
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
