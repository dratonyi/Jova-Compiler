package at.tugraz.ist.cc.io;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class ClassTableEntry {
    public String id;
    public int line;
    public int position;
    public String inheritsFrom = null;
    public Map<String, DeclTableEntry> vars = new HashMap<>();
    public Map<String, MethodTableEntry> methods = new HashMap<>();
    public ProgramScope parent = null;
    public File file = null;

    public ClassTableEntry(String id, int line, int position) {
        this.id = id;
        this.line = line;
        this.position = position;
    }

    public ClassTableEntry(String id, int line, int position, String inheritsFrom) {
        this.id = id;
        this.line = line;
        this.position = position;
        this.inheritsFrom = inheritsFrom;
    }
}
