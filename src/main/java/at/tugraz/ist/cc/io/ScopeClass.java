package at.tugraz.ist.cc.io;

import java.lang.foreign.MemorySegment;
import java.util.*;

public class ScopeClass {
    String id;
    int line;
    int position;
    List<String> parents;
    Map<String, ScopeClass> children;

    public ScopeClass() {
        id = "program";
        line = 0;
        position = 0;
        parents = new ArrayList<>();
        children = new HashMap<>();
    }

    public ScopeClass(String id, int line, int position, List<String> parents) {
        this.id = id;
        this.line = line;
        this.position = position;
        this.parents = parents;
        children = new HashMap<>();
    }
}

