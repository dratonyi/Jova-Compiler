package at.tugraz.ist.cc;

import java.util.*;

public class SymbolTable {
    private final Map<String, SymbolInfo> table = new LinkedHashMap<>();

    private String generateKey(String id, Collection<String> parentIdentifiers) {
        return id + "@" + String.join(",", parentIdentifiers);
    }

    private String generateKeyMethods(String id, List<String> parentIdentifiers,Collection<String> paramTypes) {
        return id + "@" + String.join(",", parentIdentifiers) + String.join(",", paramTypes) + "method";
    }

    public boolean addSymbol(String id, List<String> parentIdentifiers, int line, Collection<String> paramTypes,boolean isMethod) {
        if (isMethod){
            String key = generateKeyMethods(id, parentIdentifiers, paramTypes);
            if (table.containsKey(key)) {
                return false; // Entry already exists, do not add
            }
            table.put(key, new SymbolInfo(id, parentIdentifiers, line, (List<String>) paramTypes));
            return true; // added
        }

        String key = generateKey(id, parentIdentifiers);
        if (table.containsKey(key)) {
            return false; // Entry already exists, do not add
        }
        table.put(key, new SymbolInfo(id, parentIdentifiers, line, (List<String>) paramTypes));
        return true; // added
    }

    static class SymbolInfo {
        String id;
        List<String> parentIdentifiers;
        int line;

        List<String> paramTypes;

        public SymbolInfo(String id, List<String> parentIdentifiers, int line, List<String> paramTypes) {
            this.id = id;
            this.parentIdentifiers = new ArrayList<>(parentIdentifiers);
            this.line = line;
            this.paramTypes = paramTypes;
        }
    }
}
