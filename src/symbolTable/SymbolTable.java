package symbolTable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class SymbolTable {
	
	private final Map<String, Attributes> table;

	public SymbolTable() {
		super();

		this.table = new HashMap<>();
	}

	@Override
	public String toString() {
		List<Entry<String, Attributes>> entries = new ArrayList<>(table.entrySet());
		StringBuilder string = new StringBuilder("+-------------------------------+\n"
	   		 	 							   + "|         Symbol Table          |\n"
	   		 	 							   + "+-------------------------------+\n");
		
		entries.sort((entry1, entry2) -> Character.compare(entry1.getValue().getRegister(), entry2.getValue().getRegister()));
		entries.stream().forEach(entry -> string.append("<").append(entry.getKey()).append(", ").append(entry.getValue()).append(">\n"));
		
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
