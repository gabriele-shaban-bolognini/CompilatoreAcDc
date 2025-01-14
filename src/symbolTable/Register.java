package symbolTable;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

public class Register {

	private static final List<Character>registers = List.of(
			'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z',
			'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z',
			'0', '1', '2', '3', '4', '5', '6', '7', '8', '9');

	private Iterator<Character> freeRegisters;
	
	public Register() {
		super();

		clear();
	}

	public char newRegister() {
		if (!freeRegisters.hasNext()) throw new NoSuchElementException("registri terminati");
		
		return freeRegisters.next();
	}
	
	public void clear() {
		freeRegisters = registers.iterator();
	}
}
