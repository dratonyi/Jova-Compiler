package at.tugraz.ist.cc.io;

public class DeclTableEntry {
    public String id;
    public String type;
    public int line;
    public int position;
    public MethodTableEntry parentMethod = null;
    public ClassTableEntry parentClass = null;
    public int localArrayIndex;

    public DeclTableEntry(String id, String type, int line, int position) {
        this.id = id;
        this.type = type;
        this.line = line;
        this.position = position;
    }
}
