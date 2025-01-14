package symbolTable;

import java.util.HashMap;
import java.util.Map;

public class SymbolTable {
	
	private final Map<String, Attributes> table;

	public SymbolTable() {
		super();

		this.table = new HashMap<>();
	}

	@Override
	public String toString() {
		StringBuilder string = new StringBuilder("+-------------------------------+\n"
	   		 	 							   + "|         Symbol Table          |\n"
	   		 	 							   + "+-------------------------------+\n");
		table.forEach((id, attributes) -> string.append("<").append(id).append(", ").append(attributes).append(">\n"));
		
		return string.toString();
	}

	public Attributes put(String id, Attributes attributes) throws SymbolTableException {
		if (id == null) 		throw new SymbolTableException("id non puo' essere null");
		if (attributes == null) throw new SymbolTableException("attributes non puo' essere null");
		
		return table.put(id, attributes);
	}
	
	public Attributes get(String id) throws SymbolTableException {
		if (id == null) throw new SymbolTableException("id non puo' essere null");
		
		return table.get(id);
	}
	
	public int size() {
		return table.size();
	}
	
	public void clear() {
		table.clear();
	}
	
}
