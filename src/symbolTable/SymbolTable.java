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
		List<Entry<String, Attributes>> entries = new ArrayList<>();
		StringBuilder string = new StringBuilder("+-------------------------------+\n"
	   		 	 							   + "|         Symbol Table          |\n"
	   		 	 							   + "+-------------------------------+\n");
		
		for (Entry<String, Attributes> entry : table.entrySet()) entries.add(entry);
		entries.sort((entry1, entry2) -> {
			int lineComparison = Integer.compare(entry1.getValue().getDeclarationLine(), entry2.getValue().getDeclarationLine());
			int columnComparison = Integer.compare(entry1.getValue().getDeclarationColumn(), entry2.getValue().getDeclarationColumn());
			
			return lineComparison != 0 ? lineComparison : columnComparison;
		});
		for (Entry<String, Attributes> entry : entries) string.append("<").append(entry.getKey()).append(", ").append(entry.getValue()).append(">\n");
		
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
