package at.tugraz.ist.cc.io;

import at.tugraz.ist.cc.JovaBaseVisitor;
import at.tugraz.ist.cc.JovaParser;
import at.tugraz.ist.cc.error.semantic.SemanticError;
import at.tugraz.ist.cc.error.warning.JovaWarning;
import org.antlr.v4.runtime.ParserRuleContext;

import java.util.*;

public class TypeCheckVisitor extends JovaBaseVisitor<Void> {
    ProgramScope programScopeTable;
    List<SemanticError> semanticErrors;

    public List<ExpressionNode> expressionRoots;// = new ArrayList<ExpressionNode>();

    //List<ExpressionNode> expressionNodeRoots;

    public TypeCheckVisitor(ProgramScope programScopeTable, List<SemanticError> semanticErrors, List<ExpressionNode> expressionNodeRoots) {
        this.programScopeTable = programScopeTable;
        this.semanticErrors = semanticErrors;
        this.expressionRoots = expressionNodeRoots;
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

    @Override
    public Void visitBlock(JovaParser.BlockContext ctx) {
        return visitChildren(ctx);
    }

    @Override
    public Void visitLiteral_(JovaParser.Literal_Context ctx) {

        ExpressionNode literalNode = new ExpressionNode();

        /*if(ctx.parent != null && ctx.parent instanceof JovaParser.If_stmtContext){
            literalNode.isIfStatement = true;
        }

        if(ctx.parent != null && ctx.parent instanceof JovaParser.Return_stmtContext){
            literalNode.isReturnStatement = true;
        }*/

        return this.visitChildren(ctx);
    }

    public Void visitInt_(JovaParser.Int_Context ctx) {

        ExpressionNode literalNode = new ExpressionNode();
        literalNode.dataType = "int";
        literalNode.expressionType = "literal";
        literalNode.class_scope = getParents(ctx).get(1);
        literalNode.method_scope = getParents(ctx).getFirst();
        literalNode.charNum = ctx.start.getCharPositionInLine();
        literalNode.numChildren = 0;
        literalNode.lineNum = ctx.start.getLine();
        literalNode.symbol = ctx.getText();
        literalNode.childrenExpressions =
                new ArrayList<ExpressionNode>(Collections.nCopies(literalNode.numChildren,(ExpressionNode) null));

        if(ctx.parent != null && ctx.parent.parent != null && ctx.parent.parent instanceof JovaParser.If_stmtContext){
            literalNode.isIfStatement = true;
        }

        if(ctx.parent != null && ctx.parent.parent != null && ctx.parent.parent instanceof JovaParser.Return_stmtContext){
            literalNode.isReturnStatement = true;
        }
        

        if(expressionRoots.isEmpty()){
            expressionRoots.add(literalNode);
        }
        else {
            if(!expressionRoots.getLast().Insert(literalNode)) {
                expressionRoots.add(literalNode);
            }
        }

        return this.visitChildren(ctx);



    }

    public Void visitBool_(JovaParser.Bool_Context ctx) {

        ExpressionNode literalNode = new ExpressionNode();
        literalNode.dataType = "bool";
        literalNode.expressionType = "literal";
        literalNode.class_scope = getParents(ctx).get(1);
        literalNode.method_scope = getParents(ctx).getFirst();
        literalNode.charNum = ctx.start.getCharPositionInLine();
        literalNode.numChildren = 0;
        literalNode.lineNum = ctx.start.getLine();
        literalNode.symbol = ctx.getText();
        literalNode.childrenExpressions =
                new ArrayList<ExpressionNode>(Collections.nCopies(literalNode.numChildren,(ExpressionNode) null));


        if(ctx.parent != null && ctx.parent.parent != null && ctx.parent.parent instanceof JovaParser.If_stmtContext){
            literalNode.isIfStatement = true;
        }

        if(ctx.parent != null && ctx.parent.parent != null && ctx.parent.parent instanceof JovaParser.Return_stmtContext){
            literalNode.isReturnStatement = true;
        }

        if(expressionRoots.isEmpty()){
            expressionRoots.add(literalNode);
        }
        else {
            if(!expressionRoots.getLast().Insert(literalNode)) {
                expressionRoots.add(literalNode);
            }
        }


        return this.visitChildren(ctx);

    }

    public Void visitNix_(JovaParser.Nix_Context ctx) {

        ExpressionNode literalNode = new ExpressionNode();
        literalNode.dataType = "nix";
        literalNode.expressionType = "literal";
        literalNode.class_scope = getParents(ctx).get(1);
        literalNode.method_scope = getParents(ctx).getFirst();
        literalNode.charNum = ctx.start.getCharPositionInLine();
        literalNode.numChildren = 0;
        literalNode.lineNum = ctx.start.getLine();
        literalNode.symbol = ctx.getText();
        literalNode.childrenExpressions =
                new ArrayList<ExpressionNode>(Collections.nCopies(literalNode.numChildren,(ExpressionNode) null));

        if(ctx.parent != null && ctx.parent.parent != null && ctx.parent.parent instanceof JovaParser.If_stmtContext){
            literalNode.isIfStatement = true;
        }

        if(ctx.parent != null && ctx.parent.parent != null && ctx.parent.parent instanceof JovaParser.Return_stmtContext){
            literalNode.isReturnStatement = true;
        }

        if(expressionRoots.isEmpty()){
            expressionRoots.add(literalNode);
        }
        else {
            if(!expressionRoots.getLast().Insert(literalNode)) {
                expressionRoots.add(literalNode);
            }
        }


        return this.visitChildren(ctx);

    }

    public Void visitString_(JovaParser.String_Context ctx) {

        ExpressionNode literalNode = new ExpressionNode();
        literalNode.dataType = "string";
        literalNode.expressionType = "literal";
        literalNode.class_scope = getParents(ctx).get(1);
        literalNode.method_scope = getParents(ctx).getFirst();
        literalNode.charNum = ctx.start.getCharPositionInLine();
        literalNode.numChildren = 0;
        literalNode.lineNum = ctx.start.getLine();
        literalNode.symbol = ctx.getText();
        literalNode.childrenExpressions =
                new ArrayList<ExpressionNode>(Collections.nCopies(literalNode.numChildren,(ExpressionNode) null));


        if(ctx.parent != null && ctx.parent.parent != null && ctx.parent.parent instanceof JovaParser.If_stmtContext){
            literalNode.isIfStatement = true;
        }

        if(ctx.parent != null && ctx.parent.parent != null && ctx.parent.parent instanceof JovaParser.Return_stmtContext){
            literalNode.isReturnStatement = true;
        }

        if(expressionRoots.isEmpty()){
            expressionRoots.add(literalNode);
        }
        else {
            if(!expressionRoots.getLast().Insert(literalNode)) {
                expressionRoots.add(literalNode);
            }
        }


        return this.visitChildren(ctx);

    }

    public Void visitThis_(JovaParser.This_Context ctx) {

        ExpressionNode literalNode = new ExpressionNode();
        literalNode.dataType = "this";
        literalNode.expressionType = "literal";
        literalNode.class_scope = getParents(ctx).get(1);
        literalNode.method_scope = getParents(ctx).getFirst();
        literalNode.charNum = ctx.start.getCharPositionInLine();
        literalNode.numChildren = 0;
        literalNode.lineNum = ctx.start.getLine();
        literalNode.symbol = ctx.getText();
        literalNode.childrenExpressions =
                new ArrayList<ExpressionNode>(Collections.nCopies(literalNode.numChildren,(ExpressionNode) null));


        if(ctx.parent != null && ctx.parent.parent != null && ctx.parent.parent instanceof JovaParser.If_stmtContext){
            literalNode.isIfStatement = true;
        }

        if(ctx.parent != null && ctx.parent.parent != null && ctx.parent.parent instanceof JovaParser.Return_stmtContext){
            literalNode.isReturnStatement = true;
        }

        if(expressionRoots.isEmpty()){
            expressionRoots.add(literalNode);
        }
        else {
            if(!expressionRoots.getLast().Insert(literalNode)) {
                expressionRoots.add(literalNode);
            }
        }


        return this.visitChildren(ctx);

    }

    public Void visitId_exp_(JovaParser.Id_exp_Context ctx) {

        ExpressionNode literalNode = new ExpressionNode();
        literalNode.expressionType = "id_expr";
        literalNode.class_scope = getParents(ctx).get(1);
        literalNode.method_scope = getParents(ctx).getFirst();
        literalNode.charNum = ctx.start.getCharPositionInLine();

        if(ctx.getChild(0).getChildCount() == 4){
            literalNode.numChildren = 1;
        }
        else{
            literalNode.numChildren = 0;
        }

        literalNode.lineNum = ctx.start.getLine();

        if(ctx.parent != null && ctx.parent instanceof JovaParser.If_stmtContext){
            literalNode.isIfStatement = true;
        }

        if(ctx.parent != null && ctx.parent instanceof JovaParser.Return_stmtContext){
            literalNode.isReturnStatement = true;
        }


        if(ctx.getChild(0).getChildCount() > 1) {

            if (ctx.getChild(0).getChild(1).getText().equals("(")) {
                literalNode.isMethod = true;
            } else {
                literalNode.isMethod = false;
            }
        }

        literalNode.symbol = ctx.getText().split("\\(")[0];;
        literalNode.childrenExpressions =
                new ArrayList<ExpressionNode>(Collections.nCopies(literalNode.numChildren,(ExpressionNode) null));


        if(expressionRoots.isEmpty()){
            expressionRoots.add(literalNode);
        }
        else {
            if(!expressionRoots.getLast().Insert(literalNode)) {
                expressionRoots.add(literalNode);
            }
        }


        return this.visitChildren(ctx);
    }

    public Void visitNew_(JovaParser.New_Context ctx) {

        ExpressionNode literalNode = new ExpressionNode();
        literalNode.dataType = ctx.getChild(1).getText();
        literalNode.expressionType = "new";
        literalNode.class_scope = getParents(ctx).get(1);
        literalNode.method_scope = getParents(ctx).getFirst();
        literalNode.charNum = ctx.start.getCharPositionInLine();
        literalNode.numChildren = 0;
        literalNode.lineNum = ctx.start.getLine();
        literalNode.symbol = ctx.getChild(1).getText();
        literalNode.childrenExpressions =
                new ArrayList<ExpressionNode>(Collections.nCopies(literalNode.numChildren,(ExpressionNode) null));

        if(ctx.parent != null && ctx.parent instanceof JovaParser.If_stmtContext){
            literalNode.isIfStatement = true;
        }

        if(ctx.parent != null && ctx.parent instanceof JovaParser.Return_stmtContext){
            literalNode.isReturnStatement = true;
        }

        if(expressionRoots.isEmpty()){
            expressionRoots.add(literalNode);
        }
        else {
            if(!expressionRoots.getLast().Insert(literalNode)) {
                expressionRoots.add(literalNode);
            }
        }


        return this.visitChildren(ctx);

    }

    public Void visitBrackets_(JovaParser.Brackets_Context ctx) {

        ExpressionNode literalNode = new ExpressionNode();
        literalNode.expressionType = "bracket";
        literalNode.class_scope = getParents(ctx).get(1);
        literalNode.method_scope = getParents(ctx).getFirst();
        literalNode.charNum = ctx.start.getCharPositionInLine();
        literalNode.numChildren = 1;
        literalNode.lineNum = ctx.start.getLine();
        literalNode.childrenExpressions =
                new ArrayList<ExpressionNode>(Collections.nCopies(literalNode.numChildren, (ExpressionNode) null));


        if(ctx.parent != null && ctx.parent instanceof JovaParser.If_stmtContext){
            literalNode.isIfStatement = true;
        }

        if(ctx.parent != null && ctx.parent instanceof JovaParser.Return_stmtContext){
            literalNode.isReturnStatement = true;
        }

        if(expressionRoots.isEmpty()){
            expressionRoots.add(literalNode);
        }
        else {
            if(!expressionRoots.getLast().Insert(literalNode)) {
                expressionRoots.add(literalNode);
            }
        }


        return this.visitChildren(ctx);
    }

    public Void visitPrefix_(JovaParser.Prefix_Context ctx) {

        ExpressionNode literalNode = new ExpressionNode();
        literalNode.expressionType = "prefix";
        literalNode.class_scope = getParents(ctx).get(1);
        literalNode.method_scope = getParents(ctx).getFirst();
        literalNode.charNum = ctx.start.getCharPositionInLine();
        literalNode.numChildren = 1;
        literalNode.lineNum = ctx.start.getLine();
        literalNode.symbol = ctx.getChild(0).getText();
        literalNode.childrenExpressions =
                new ArrayList<ExpressionNode>(Collections.nCopies(literalNode.numChildren, (ExpressionNode) null));


        if(ctx.parent != null && ctx.parent instanceof JovaParser.If_stmtContext){
            literalNode.isIfStatement = true;
        }

        if(ctx.parent != null && ctx.parent instanceof JovaParser.Return_stmtContext){
            literalNode.isReturnStatement = true;
        }

        if(expressionRoots.isEmpty()){
            expressionRoots.add(literalNode);
        }
        else {
            if(!expressionRoots.getLast().Insert(literalNode)) {
                expressionRoots.add(literalNode);
            }
        }


        return this.visitChildren(ctx);
    }

    public Void visitRelop_(JovaParser.Relop_Context ctx) {

        ExpressionNode literalNode = new ExpressionNode();
        literalNode.expressionType = "relop";
        literalNode.class_scope = getParents(ctx).get(1);
        literalNode.method_scope = getParents(ctx).getFirst();
        literalNode.charNum = ctx.start.getCharPositionInLine();
        literalNode.numChildren = 2;
        literalNode.lineNum = ctx.start.getLine();
        literalNode.symbol = ctx.getChild(1).getText();
        literalNode.childrenExpressions =
                new ArrayList<ExpressionNode>(Collections.nCopies(literalNode.numChildren, (ExpressionNode) null));


        if(ctx.parent != null && ctx.parent instanceof JovaParser.If_stmtContext){
            literalNode.isIfStatement = true;
        }

        if(ctx.parent != null && ctx.parent instanceof JovaParser.Return_stmtContext){
            literalNode.isReturnStatement = true;
        }

        if(expressionRoots.isEmpty()){
            expressionRoots.add(literalNode);
        }
        else {
            if(!expressionRoots.getLast().Insert(literalNode)) {
                expressionRoots.add(literalNode);
            }
        }


        return this.visitChildren(ctx);
    }

    public Void visitMulop_(JovaParser.Mulop_Context ctx) {

        ExpressionNode literalNode = new ExpressionNode();
        literalNode.expressionType = "mulop";
        literalNode.class_scope = getParents(ctx).get(1);
        literalNode.method_scope = getParents(ctx).getFirst();
        literalNode.charNum = ctx.start.getCharPositionInLine();
        literalNode.numChildren = 2;
        literalNode.lineNum = ctx.start.getLine();
        literalNode.symbol = ctx.getChild(1).getText();
        literalNode.childrenExpressions =
                new ArrayList<ExpressionNode>(Collections.nCopies(literalNode.numChildren, (ExpressionNode) null));


        if(ctx.parent != null && ctx.parent instanceof JovaParser.If_stmtContext){
            literalNode.isIfStatement = true;
        }

        if(ctx.parent != null && ctx.parent instanceof JovaParser.Return_stmtContext){
            literalNode.isReturnStatement = true;
        }

        if(expressionRoots.isEmpty()){
            expressionRoots.add(literalNode);
        }
        else {
            if(!expressionRoots.getLast().Insert(literalNode)) {
                expressionRoots.add(literalNode);
            }
        }


        return this.visitChildren(ctx);
    }

    public Void visitAddop_(JovaParser.Addop_Context ctx) {

        ExpressionNode literalNode = new ExpressionNode();
        literalNode.expressionType = "addop";
        literalNode.class_scope = getParents(ctx).get(1);
        literalNode.method_scope = getParents(ctx).getFirst();
        literalNode.charNum = ctx.start.getCharPositionInLine();
        literalNode.numChildren = 2;
        literalNode.lineNum = ctx.start.getLine();
        literalNode.symbol = ctx.getChild(1).getText();
        literalNode.childrenExpressions =
                new ArrayList<ExpressionNode>(Collections.nCopies(literalNode.numChildren, (ExpressionNode) null));


        if(ctx.parent != null && ctx.parent instanceof JovaParser.If_stmtContext){
            literalNode.isIfStatement = true;
        }

        if(ctx.parent != null && ctx.parent instanceof JovaParser.Return_stmtContext){
            literalNode.isReturnStatement = true;
        }

        if(expressionRoots.isEmpty()){
            expressionRoots.add(literalNode);
        }
        else {
            if(!expressionRoots.getLast().Insert(literalNode)) {
                expressionRoots.add(literalNode);
            }
        }


        return this.visitChildren(ctx);
    }

    public Void visitAnd_(JovaParser.And_Context ctx) {

        ExpressionNode literalNode = new ExpressionNode();
        literalNode.expressionType = "and";
        literalNode.class_scope = getParents(ctx).get(1);
        literalNode.method_scope = getParents(ctx).getFirst();
        literalNode.charNum = ctx.start.getCharPositionInLine();
        literalNode.numChildren = 2;
        literalNode.lineNum = ctx.start.getLine();
        literalNode.symbol = ctx.getChild(1).getText();
        literalNode.childrenExpressions =
                new ArrayList<ExpressionNode>(Collections.nCopies(literalNode.numChildren, (ExpressionNode) null));


        if(ctx.parent != null && ctx.parent instanceof JovaParser.If_stmtContext){
            literalNode.isIfStatement = true;
        }

        if(ctx.parent != null && ctx.parent instanceof JovaParser.Return_stmtContext){
            literalNode.isReturnStatement = true;
        }

        if(expressionRoots.isEmpty()){
            expressionRoots.add(literalNode);
        }
        else {
            if(!expressionRoots.getLast().Insert(literalNode)) {
                expressionRoots.add(literalNode);
            }
        }


        return this.visitChildren(ctx);
    }

    public Void visitOr_(JovaParser.Or_Context ctx) {

        ExpressionNode literalNode = new ExpressionNode();
        literalNode.expressionType = "or";
        literalNode.class_scope = getParents(ctx).get(1);
        literalNode.method_scope = getParents(ctx).getFirst();
        literalNode.charNum = ctx.start.getCharPositionInLine();
        literalNode.numChildren = 2;
        literalNode.lineNum = ctx.start.getLine();
        literalNode.symbol = ctx.getChild(1).getText();
        literalNode.childrenExpressions =
                new ArrayList<ExpressionNode>(Collections.nCopies(literalNode.numChildren, (ExpressionNode) null));


        if(ctx.parent != null && ctx.parent instanceof JovaParser.If_stmtContext){
            literalNode.isIfStatement = true;
        }

        if(ctx.parent != null && ctx.parent instanceof JovaParser.Return_stmtContext){
            literalNode.isReturnStatement = true;
        }

        if(expressionRoots.isEmpty()){
            expressionRoots.add(literalNode);
        }
        else {
            if(!expressionRoots.getLast().Insert(literalNode)) {
                expressionRoots.add(literalNode);
            }
        }


        return this.visitChildren(ctx);
    }

    public Void visitAssign_(JovaParser.Assign_Context ctx) {

        ExpressionNode literalNode = new ExpressionNode();
        literalNode.expressionType = "assign";
        literalNode.class_scope = getParents(ctx).get(1);
        literalNode.method_scope = getParents(ctx).getFirst();
        literalNode.charNum = ctx.start.getCharPositionInLine();
        literalNode.numChildren = 2;
        literalNode.lineNum = ctx.start.getLine();
        literalNode.symbol = ctx.getChild(1).getText();
        literalNode.childrenExpressions =
                new ArrayList<ExpressionNode>(Collections.nCopies(literalNode.numChildren, (ExpressionNode) null));


        if(ctx.parent != null && ctx.parent instanceof JovaParser.If_stmtContext){
            literalNode.isIfStatement = true;
        }

        if(ctx.parent != null && ctx.parent instanceof JovaParser.Return_stmtContext){
            literalNode.isReturnStatement = true;
        }

        if(expressionRoots.isEmpty()){
            expressionRoots.add(literalNode);
        }
        else {
            if(!expressionRoots.getLast().Insert(literalNode)) {
                expressionRoots.add(literalNode);
            }
        }

        return this.visitChildren(ctx);
    }

    public Void visitDot_(JovaParser.Dot_Context ctx) {

        ExpressionNode literalNode = new ExpressionNode();
        literalNode.expressionType = "dot";
        literalNode.class_scope = getParents(ctx).get(1);
        literalNode.method_scope = getParents(ctx).getFirst();
        literalNode.charNum = ctx.start.getCharPositionInLine();
        literalNode.numChildren = 2;
        literalNode.lineNum = ctx.start.getLine();
        literalNode.childrenExpressions =
                new ArrayList<ExpressionNode>(Collections.nCopies(literalNode.numChildren, (ExpressionNode) null));


        if(ctx.parent instanceof JovaParser.If_stmtContext){
            literalNode.isIfStatement = true;
        }

        if(ctx.parent instanceof JovaParser.Return_stmtContext){
            literalNode.isReturnStatement = true;
        }

        if(expressionRoots.isEmpty()){
            expressionRoots.add(literalNode);
        }
        else {
            if(!expressionRoots.getLast().Insert(literalNode)) {
                expressionRoots.add(literalNode);
            }
        }


        return this.visitChildren(ctx);
    }
}