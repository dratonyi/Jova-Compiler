package at.tugraz.ist.cc;
import java.util.*;

import at.tugraz.ist.cc.error.lexandparse.SyntaxError;
import at.tugraz.ist.cc.error.semantic.*;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.TerminalNode;

public class SemanticAnalysisVisitor extends JovaBaseVisitor<Void> {

    private final SymbolTable symbolTable;
    private final List<SemanticError> semantic_errors;

    public List<String> class_names ;

    public SemanticAnalysisVisitor(SymbolTable symbolTable, List<SemanticError> semantic_errors,List<String> class_names) {
        this.symbolTable = symbolTable;
        this.semantic_errors = semantic_errors;
        this.class_names = class_names;
    }

    @Override
    public Void visitProgram(JovaParser.ProgramContext ctx) {
        return visitChildren(ctx);
    }

    @Override
    public Void visitClass_decl(JovaParser.Class_declContext ctx) {

        List<String> parent_identifiers = new ArrayList<>();

        ParserRuleContext parent = ctx.getParent();
        while (parent != null) {
            for (TerminalNode classId : parent.getTokens(JovaParser.CLASS_ID)) {
                parent_identifiers.add(classId.getText());
            }
            for (TerminalNode id : parent.getTokens(JovaParser.ID)) {
                parent_identifiers.add(id.getText());
            }
            parent = parent.getParent();
        }

        //class_names.add(ctx.CLASS_ID(0).getText());

        String className = ctx.CLASS_ID(0).getText();
        int lineNumber = ctx.getStart().getLine();

        boolean added = symbolTable.addSymbol(className, parent_identifiers, lineNumber, new ArrayList<>(),false);
        if (!added) {
            semantic_errors.add(new IDDoubleDeclError(ctx.CLASS_ID(0).getText(), lineNumber));
        }

        return visitChildren(ctx);
    }

    @Override
    public Void visitMethod(JovaParser.MethodContext ctx) {
        Collection<String> paramTypes = new ArrayList<>();

        if (ctx.param_list() != null) {
            JovaParser.Param_listContext paramListCtx = ctx.param_list();

            for (JovaParser.TypeContext typeCtx : paramListCtx.type()) {
                paramTypes.add(typeCtx.getText());
            }
        }

        List<String> parent_identifiers = new ArrayList<>();

        ParserRuleContext parent = ctx.getParent();
        while (parent != null) {
            for (TerminalNode classId : parent.getTokens(JovaParser.CLASS_ID)) {
                parent_identifiers.add(classId.getText());
            }
            for (TerminalNode id : parent.getTokens(JovaParser.ID)) {
                parent_identifiers.add(id.getText());
            }
            parent = parent.getParent();
        }

        String className = ctx.ID().getText();
        String methodType = ctx.type().getText();
        int lineNumber = ctx.getStart().getLine();

        if (!methodType.equals("int") && !methodType.equals("string") && !methodType.equals("bool") && !class_names.contains(methodType)){
            semantic_errors.add(new IDUnknownError(methodType,lineNumber));
        }

        if ((className.equals("print") && (paramTypes.size() == 1) && (Objects.equals(paramTypes.iterator().next(), "int")))
                || ((className.equals("print") && (paramTypes.size() == 1) && (Objects.equals(paramTypes.iterator().next(), "bool")))
                || (className.equals("print") && (paramTypes.size() == 1) && (Objects.equals(paramTypes.iterator().next(), "string"))
                || className.equals("readLine") && (paramTypes.isEmpty()) || className.equals("readInt") && (paramTypes.isEmpty())))){

            semantic_errors.add(new MethodDoubleDefError(ctx.ID().getText(),paramTypes,lineNumber));
        }
        else{

            boolean added = symbolTable.addSymbol(className, parent_identifiers, lineNumber, paramTypes,true);
            if (!added) {

                semantic_errors.add(new MethodDoubleDefError(ctx.ID().getText(), paramTypes, lineNumber));

            }
        }

        return visitChildren(ctx);
    }

    @Override
    public Void visitDecl(JovaParser.DeclContext ctx) {

        List<String> parent_identifiers = new ArrayList<>();

        ParserRuleContext parent = ctx.getParent();
        while (parent != null) {
            for (TerminalNode classId : parent.getTokens(JovaParser.CLASS_ID)) {
                parent_identifiers.add(classId.getText());
            }

            for (TerminalNode id : parent.getTokens(JovaParser.ID)) {
                parent_identifiers.add(id.getText());
            }
            parent = parent.getParent();
        }

        String declType = ctx.type().getText();
        int lineNumber = ctx.getStart().getLine();

        if (!declType.equals("int") && !declType.equals("string") && !declType.equals("bool") && !class_names.contains(declType)){
            semantic_errors.add(new IDUnknownError(declType,lineNumber));
        }

        for (int i = 0; i < ctx.ID().size(); i++) {
            boolean added = symbolTable.addSymbol(ctx.ID(i).getText(), parent_identifiers, lineNumber,new ArrayList<>(),false);
            if (!added) {
                semantic_errors.add(new IDDoubleDeclError(ctx.ID(i).getText(), lineNumber));
            }
        }



        return visitChildren(ctx);
    }

    @Override
    public Void visitParam_list(JovaParser.Param_listContext ctx) {
        List<String> paramNames = new ArrayList<>();

        for (int i = 0; i < ctx.ID().size(); i++) {
            paramNames.add(ctx.ID(i).getText());
        }

        List<String> parent_identifiers = new ArrayList<>();

        ParserRuleContext parent = ctx.getParent();
        while (parent != null) {
            for (TerminalNode classId : parent.getTokens(JovaParser.CLASS_ID)) {
                parent_identifiers.add(classId.getText());
            }
            for (TerminalNode id : parent.getTokens(JovaParser.ID)) {
                parent_identifiers.add(id.getText());
            }
            parent = parent.getParent();
        }

        int lineNumber = ctx.getStart().getLine();

        for (int i = 0; i < ctx.type().size(); i++){
            if (!ctx.type(i).getText().equals("int") && !ctx.type(i).getText().equals("string") && !ctx.type(i).getText().equals("bool") && !class_names.contains(ctx.type(i).getText())){
                semantic_errors.add(new IDUnknownError(ctx.type(i).getText(),lineNumber));
            }
        }

        for (int i = 0; i < ctx.ID().size(); i++) {

            boolean added = symbolTable.addSymbol(ctx.ID(i).getText(), parent_identifiers, lineNumber,new ArrayList<>(),false);
            if (!added) {
                semantic_errors.add(new IDDoubleDeclError(ctx.ID(i).getText(), lineNumber));
            }

        }
        return visitChildren(ctx);
    }

}

