package symbolTable;

import java.util.Iterator;
import java.util.List;

/**
 * Classe che rappresenta la gestione dei registri disponibili.
 * 
 * @see SymbolTable
 * @see SymbolTableException
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class Registers {

	/** 
	 * La lista di tutti i registri. 
	 */
	public static final List<Character> REGISTERS = List.of(
			'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z',
			'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z',
			'0', '1', '2', '3', '4', '5', '6', '7', '8', '9');

	/** 
	 * Iteratore per gestire i registri liberi. 
	 */
	private Iterator<Character> freeRegisters;
	
	/**
     * Costruttore per inizializzare un oggetto {@code Registers} con tutti i registri liberi.
     */
	public Registers() {
		super();

		clear();
	}

	/**
     * Allocazione di un nuovo registro.
     * 
     * @return il prossimo registro libero
     * @throws SymbolTableException se non ci sono registri liberi
     */
	public char newRegister() throws SymbolTableException {
		if (!freeRegisters.hasNext()) throw new SymbolTableException("registri terminati");
		
		return freeRegisters.next();
	}
	
	/**
     * Reimposta lo stato dei registri, rendendoli tutti nuovamente disponibili.
     */
	public void clear() {
		freeRegisters = REGISTERS.iterator();
	}
}
