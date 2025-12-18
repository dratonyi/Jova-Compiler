package at.tugraz.ist.cc.io;

import at.tugraz.ist.cc.error.semantic.IDDoubleDeclError;
import at.tugraz.ist.cc.error.semantic.MethodDoubleDefError;
import at.tugraz.ist.cc.error.semantic.SemanticError;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProgramScope {
    public Map<String, ClassTableEntry> classes = new HashMap<>();

    public boolean insertClassIntoProgramTable(ClassTableEntry entry, List<SemanticError> semanticErrors) {
        if(this.classes.containsKey(entry.id)) {
            //IDDoubleDeclError
            semanticErrors.add(new IDDoubleDeclError(entry.id, entry.line));
            return false;
        }

        entry.parent = this;
        entry.parent.classes.put(entry.id, entry);
        return true;
    }

    public boolean insertMethodIntoProgramTable(MethodTableEntry entry, List<String> parents, List<SemanticError> semanticErrors, ArrayList<String> builtInMethods) {
        entry.parent = this.classes.get(parents.getLast());

        if(builtInMethods.contains(entry.id) || entry.parent.methods.containsKey(entry.id)) {
            //MethodDoubleDefError
            semanticErrors.add(new MethodDoubleDefError(entry.name, entry.parameters, entry.line));
            return false;
        }

        this.classes.get(entry.parent.id).methods.put(entry.id, entry);
        return true;
    }

    public boolean insertDeclIntoProgramTable(DeclTableEntry entry, List<String> parents, List<SemanticError> semanticErrors) {
        if(parents.size() == 2) {
            entry.parentClass = this.classes.get(parents.getLast());
            entry.parentMethod = entry.parentClass.methods.get(parents.getFirst());

            if(entry.parentMethod.vars.containsKey(entry.id)) {
                //IDDoubleDeclError
                semanticErrors.add(new IDDoubleDeclError(entry.id, entry.line));
                return false;
            }

            entry.parentMethod.vars.put(entry.id, entry);
        }
        else {
            entry.parentClass = this.classes.get(parents.getLast());

            if(entry.parentClass.vars.containsKey(entry.id)) {
                //IDDoubleDeclError
                semanticErrors.add(new IDDoubleDeclError(entry.id, entry.line));
                return false;
            }

            entry.parentClass.vars.put(entry.id, entry);
            entry.parentMethod = null;
        }

        return true;
    }

    public DeclTableEntry findDeclTableEntry(String id, String class_id) {
        return this.classes.get(class_id).vars.get(id);
    }

    public DeclTableEntry findDeclTableEntry(String id, String class_id, String method_id) {
        if(this.classes.get(class_id).methods.get(method_id).vars.get(id) != null) {
            //get id from method
            return this.classes.get(class_id).methods.get(method_id).vars.get(id);
        }

        if(this.classes.get(class_id).vars.get(id) != null) {
            //get from class
            return this.classes.get(class_id).vars.get(id);
        }

        if(classes.get(class_id).inheritsFrom != null) {
            return findDeclTableEntryInClass(id, classes.get(class_id).inheritsFrom);
        }

        return null;
    }

    public DeclTableEntry findDeclTableEntryInClass(String id, String class_id) {
        if(classes.get(class_id).vars.get(id) != null) {
            return classes.get(class_id).vars.get(id);
        }

        if(classes.get(class_id).inheritsFrom != null) {
            return findDeclTableEntryInClass(id, classes.get(class_id).inheritsFrom);
        }

        return null;
    }

    public MethodTableEntry findMethodTableEntry(String id, String class_id) {
        if(this.classes.get(class_id).methods.containsKey(id)) {
            return this.classes.get(class_id).methods.get(id);
        }
        else if(this.classes.get(class_id).inheritsFrom == null) {
            return null;
        }
        else {
            return findMethodTableEntry(id, this.classes.get(class_id).inheritsFrom);
        }
    }
}
