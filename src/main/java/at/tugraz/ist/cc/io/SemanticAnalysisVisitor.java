package at.tugraz.ist.cc.io;

import at.tugraz.ist.cc.JovaBaseVisitor;
import at.tugraz.ist.cc.JovaParser;
import at.tugraz.ist.cc.error.semantic.CyclicInheritanceError;
import at.tugraz.ist.cc.error.semantic.IDUnknownError;
import at.tugraz.ist.cc.error.semantic.SemanticError;
import at.tugraz.ist.cc.error.warning.JovaWarning;
import at.tugraz.ist.cc.error.warning.OverrideWarning;
import org.antlr.v4.runtime.ParserRuleContext;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

public class SemanticAnalysisVisitor extends JovaBaseVisitor<Void> {
    ProgramScope programScopeTable;
    List<SemanticError> semanticErrors;
    List<JovaWarning> warnings;

    ArrayList<String> builtInMethods = new ArrayList<>(Arrays.asList("print+int", "print+bool", "print+string", "readInt", "readLine"));

    public SemanticAnalysisVisitor(ProgramScope programScopeTable, List<SemanticError> semanticErrors, List<JovaWarning> warnings) {
        this.programScopeTable = programScopeTable;
        this.semanticErrors = semanticErrors;
        this.warnings = warnings;
    }

    @Override
    public Void visitProgram(JovaParser.ProgramContext ctx) {
        return visitChildren(ctx);
    }

    @Override
    public Void visitClass_decl(JovaParser.Class_declContext ctx) {
        if (ctx.CLASS_ID().size() == 1) {
           if (programScopeTable.insertClassIntoProgramTable(new ClassTableEntry(ctx.CLASS_ID(0).getText(), ctx.start.getLine(), ctx.start.getCharPositionInLine()), semanticErrors)) {
               return visitChildren(ctx);
           }
        }
        else {
            if (programScopeTable.insertClassIntoProgramTable(new ClassTableEntry(ctx.CLASS_ID(0).getText(), ctx.start.getLine(), ctx.start.getCharPositionInLine(), ctx.CLASS_ID(1).getText()), semanticErrors)) {
                return visitChildren(ctx);
            }
        }
        return null;
    }

    @Override
    public Void visitMethod(JovaParser.MethodContext ctx) {
        List<String> params = new LinkedList<String>();
        StringBuilder methodID = new StringBuilder(ctx.ID().getText());

        if (ctx.param_list() != null) {
            JovaParser.Param_listContext paramListCtx = ctx.param_list();

            for (JovaParser.TypeContext typeCtx : paramListCtx.type()) {
                methodID.append("+").append(typeCtx.getText());
                params.add(typeCtx.getText());
            }
        }

        if(programScopeTable.insertMethodIntoProgramTable(new MethodTableEntry(methodID.toString(), ctx.ID().getText(), ctx.type().getText(), ctx.start.getLine(), ctx.start.getCharPositionInLine(), params), getParents(ctx), semanticErrors, builtInMethods)){
            return visitChildren(ctx);
        }

        return null;
    }

    @Override
    public Void visitDecl(JovaParser.DeclContext ctx) {
        programScopeTable.insertDeclIntoProgramTable(new DeclTableEntry(ctx.ID(0).getText(), ctx.type().getText(), ctx.start.getLine(), ctx.start.getCharPositionInLine()), getParents(ctx), semanticErrors);
        return visitChildren(ctx);
    }

    @Override public Void visitParam_list(JovaParser.Param_listContext ctx) {
        List<String> parents = getParents(ctx);
        for (int i = 0; i < ctx.ID().size(); ++i) {
            //TODO: have to fix problem with parameters possibly appearing on different lines and definitely appearing at a different position in a line
            programScopeTable.insertDeclIntoProgramTable(new DeclTableEntry(ctx.ID(i).getText(), ctx.type(i).getText(), ctx.start.getLine(), ctx.start.getCharPositionInLine()), parents, semanticErrors);
        }
        return visitChildren(ctx);
    }

    private List<String> getParents(ParserRuleContext ctx) {
        List<String> parents = new LinkedList<>();

        ParserRuleContext parent = ctx.getParent();

        while (true) {
            if (parent instanceof JovaParser.Class_declContext class_parent) {
                parents.add(class_parent.CLASS_ID(0).getText());
            } else if (parent instanceof  JovaParser.MethodContext method_parent) {
                StringBuilder methodID = new StringBuilder(method_parent.ID().getText());

                if (method_parent.param_list() != null) {
                    JovaParser.Param_listContext paramListCtx = method_parent.param_list();

                    for (JovaParser.TypeContext typeCtx : paramListCtx.type()) {
                        methodID.append("+").append(typeCtx.getText());
                    }
                }

                parents.add(methodID.toString());
            } else if (parent instanceof JovaParser.ProgramContext) {
                break;
            }

            parent = parent.getParent();
        }

        return parents;
    }

    public void findCyclicInheritance() {
        List<String> errorsFound = new ArrayList<>();

        for (ClassTableEntry entry: programScopeTable.classes.values()) {
            if(entry.inheritsFrom == null || !programScopeTable.classes.containsKey(entry.inheritsFrom)) {
                continue;
            }

            ClassTableEntry prev = entry;
            ClassTableEntry current = programScopeTable.classes.get(entry.inheritsFrom);
            ArrayList<String> visited = new ArrayList<>();

            if(current == null) { continue; }

            while (current.inheritsFrom != null && programScopeTable.classes.containsKey(current.inheritsFrom)) {
                if(current.id.equals(entry.id) || visited.contains(current.id)) {
                    //CyclicInheritance
                    if(errorsFound.contains(prev.id)) {
                        break;
                    }
                    CyclicInheritanceError newError = new CyclicInheritanceError(entry.id, entry.line);
                    errorsFound.add(entry.id);
                    semanticErrors.add(newError);
                    break;
                }
                visited.add(current.id);
                prev = programScopeTable.classes.get(prev.inheritsFrom);
                current = programScopeTable.classes.get(current.inheritsFrom);
                //i++;

                if(current == null) { break; }
            }
        }
    }

    public void findUnknownId() {
        ArrayList<String> defaultTypes = new ArrayList<>(Arrays.asList("int", "bool", "string"));

        for (ClassTableEntry entry: programScopeTable.classes.values()) {
            if(!programScopeTable.classes.containsKey(entry.inheritsFrom) && entry.inheritsFrom != null) {
                //IDUnknownError
                semanticErrors.add(new IDUnknownError(entry.inheritsFrom, entry.line));
            }

            for(DeclTableEntry declaration: entry.vars.values()) {
                if(!programScopeTable.classes.containsKey(declaration.type) && !defaultTypes.contains(declaration.type)) {
                    //IDUnknownError
                    semanticErrors.add(new IDUnknownError(declaration.type, declaration.line));
                }
            }

            for(MethodTableEntry method: entry.methods.values()) {
                if(!programScopeTable.classes.containsKey(method.type) && !defaultTypes.contains(method.type)) {
                    //IDUnknownError
                    semanticErrors.add(new IDUnknownError(method.type, method.line));
                }

                for(DeclTableEntry declaration: method.vars.values()) {
                    if(!programScopeTable.classes.containsKey(declaration.type) && !defaultTypes.contains(declaration.type)) {
                        //IDUnknownError
                        semanticErrors.add(new IDUnknownError(declaration.type, declaration.line));
                    }
                }
            }
        }
    }

    public void findOverrideWarnings() {
        for (ClassTableEntry entry: programScopeTable.classes.values()) {
            if(entry.inheritsFrom == null || !programScopeTable.classes.containsKey(entry.inheritsFrom)) {
                continue;
            }

            ClassTableEntry current = entry;
            ArrayList<String> visited = new ArrayList<>();

            while(current.inheritsFrom != null && programScopeTable.classes.containsKey(current.inheritsFrom)) {
                for (MethodTableEntry method: current.methods.values()) {
                    if(programScopeTable.classes.get(current.inheritsFrom).methods.containsKey(method.id)) {
                        if(programScopeTable.classes.get(current.inheritsFrom).methods.get(method.id).type.equals(method.type)) {
                            //OverrideWarning
                            warnings.add(new OverrideWarning(method.name, method.parameters, method.line, method.position));
                        }
                    }
                }

                visited.add(current.id);
                current = programScopeTable.classes.get(current.inheritsFrom);

                if(visited.contains(current.id)) {
                    break;
                }
            }

        }
    }
}
