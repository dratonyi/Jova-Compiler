package at.tugraz.ist.cc.io;

import java.util.*;

public class MethodTableEntry {
    public String id;
    public String name;
    public String type;
    public Collection<String> parameters;
    public int line;
    public int position;
    public Map<String, DeclTableEntry> vars = new HashMap<>();
    public ClassTableEntry parent = null;
    public List<ExpressionNode> expessionRoots = new ArrayList<>();
    public int methodStackSize = 0;

    /*public MethodTableEntry(String id, String name, String type, int line, int position) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.line = line;
        this.position = position;
        this.parameters = Collections.emptyList();
    }*/

    public MethodTableEntry(String id, String name, String type, int line, int position, Collection<String> parameters) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.line = line;
        this.position = position;
        this.parameters = parameters;
    }

    public void updateMaxStackSize(int newSize){
        if(newSize > this.methodStackSize) {
            this.methodStackSize = newSize;
        }
    }
}
