package at.tugraz.ist.cc.io;

import at.tugraz.ist.cc.error.lexandparse.SyntaxError;
import at.tugraz.ist.cc.error.semantic.*;
import org.antlr.v4.codegen.model.decl.Decl;

import java.util.*;
import java.util.concurrent.locks.Condition;

public class ExpressionNode {
    public String expressionType;
    public String dataType = null;
    public List<ExpressionNode> childrenExpressions;
    public ExpressionNode parent;
    public String method_scope;
    public String class_scope;
    public String symbol = null;
    public int lineNum;
    public int charNum;
    public int numChildren;
    public boolean isMethod = false;
    public boolean isIfStatement = false;
    public boolean isReturnStatement = false;
    List<String> paramList;
    public String extendedMethodId;
    public boolean printed = false;
    public boolean printVisited = false;

    public void checkExpression(ProgramScope symbolTable, List<SyntaxError> syntax_errors, List<SemanticError> semantic_errors) {
        for (ExpressionNode child : childrenExpressions) {
            child.checkExpression(symbolTable, syntax_errors, semantic_errors);
        }

        switch (expressionType) {
            case "literal":
                if(parent != null && dataType.equals("int")) {
                    if(parent.expressionType.equals("prefix")) {
                        if(parent.symbol.equals("-")) {
                            if(Long.parseLong(symbol) > Long.parseLong("2147483648")) {
                                semantic_errors.add(new IntegerSizeError(lineNum));
                            }
                        }
                        else if(parent.symbol.equals("+")) {
                            if(Long.parseLong(symbol) > 2147483647) {
                                semantic_errors.add(new IntegerSizeError(lineNum));
                            }
                        }
                    }
                    else{
                        if(Long.parseLong(symbol) > 2147483647) {
                            semantic_errors.add(new IntegerSizeError(lineNum));
                        }
                    }
                }
                /*else if(parent != null && parent.expressionType.equals("prefix") && dataType.equals("int")) {
                    if(parent.symbol.equals("-")) {
                        if(parent.parent != null && parent.parent.expressionType.equals("assign")) {

                            if(Long.parseLong(symbol) > Long.parseLong("2147483648")) {
                                semantic_errors.add(new IntegerSizeError(lineNum));
                            }
                        }
                    }
                }*/
                break;
            case "prefix":
                if(symbol.equals("!")) {
                    if(childrenExpressions.getFirst().dataType.equals("boolean")) {
                        dataType = "boolean";
                    }
                    else {
                        dataType = "error";
                        semantic_errors.add(new OperatorTypeError(symbol, lineNum));
                        break;
                    }
                }
                else {
                    if(childrenExpressions.getFirst().dataType.equals("int")) {
                        dataType = "int";
                    }
                    else {
                        dataType = "error";
                        semantic_errors.add(new OperatorTypeError(symbol, lineNum));
                        break;
                    }
                }
                break;
            case "id_expr":
                //if(parent != null && !parent.expressionType.equals("dot")) {
                    if(isMethod) {
                        if(symbol.equals("print") || symbol.equals("readInt")) {
                            dataType = "int";
                            break;
                        }
                        else if(symbol.equals("readLine")) {
                            dataType = "string";
                            break;
                        }

                        StringBuilder extendedSymbol = new StringBuilder(symbol);
                        paramList = new ArrayList<>();

                        for (ExpressionNode child : childrenExpressions) {
                            extendedSymbol.append("+");
                            extendedSymbol.append(child.dataType);
                            paramList.add(child.dataType);
                        }

                        if(paramList.contains("error")) {
                            dataType = "error";
                            break;
                        }

                        extendedMethodId = extendedSymbol.toString();
                        MethodTableEntry id = symbolTable.findMethodTableEntry(extendedSymbol.toString(), class_scope);

                        if(id == null) {
                            if(parent == null) {
                                semantic_errors.add(new MethodUnknownError(symbol, paramList, lineNum));
                            }

                            if(parent != null && !parent.expressionType.equals("dot")) {
                                semantic_errors.add(new MethodUnknownError(symbol, paramList, lineNum));
                            }
                            dataType = "error";
                            break;
                        }

                        if(method_scope.equals("main")) {
                            semantic_errors.add(new MainError(lineNum));
                            dataType = "error";
                            break;
                        }
                        dataType = id.type;
                    }
                    else {
                        DeclTableEntry id = symbolTable.findDeclTableEntry(symbol, class_scope, method_scope);

                        if(id == null) {

                            if(parent == null) {
                                semantic_errors.add(new IDUnknownError(symbol, lineNum));
                            }

                            if(parent != null && !parent.expressionType.equals("dot")) {
                                semantic_errors.add(new IDUnknownError(symbol, lineNum));
                            }
                            dataType = "error";
                            break;
                        }

                        if(!(id.parentMethod != null && id.parentMethod.name.equals(method_scope))) {
                            if(method_scope.equals("main")) {
                                semantic_errors.add(new MainError(lineNum));
                                dataType = "error";
                                break;
                            }
                        }

                        /*if(method_scope.equals("main") && id.parentMethod == null) {
                            semantic_errors.add(new MainError(lineNum));
                            dataType = "error";
                            break;
                        }*/

                        dataType = id.type;
                    }
                //}
                break;
            case "bracket":
                dataType = childrenExpressions.getFirst().dataType;
                break;
            case "relop":
                if(childrenExpressions.get(0).dataType.equals("int") && childrenExpressions.get(1).dataType.equals("int")) {
                    dataType = "bool";
                }
                else /*if (childrenExpressions.get(0).dataType.equals("error") || childrenExpressions.get(1).dataType.equals("error"))*/ {
                    dataType = "error";
                    //invalid operand type for operator "symbol"
                    semantic_errors.add(new OperatorTypeError(symbol, lineNum));
                }

                break;
            case "addop":
            case "mulop":
                if(childrenExpressions.get(0).dataType.equals("int") && childrenExpressions.get(1).dataType.equals("int")) {
                    dataType = "int";
                }
                else/* if (childrenExpressions.get(0).dataType.equals("error") || childrenExpressions.get(1).dataType.equals("error"))*/ {
                    dataType = "error";
                    //invalid operand type for operator "symbol"
                    semantic_errors.add(new OperatorTypeError(symbol, lineNum));
                }
                break;
            case "not":
            case "and":
            case "or":


                if(childrenExpressions.get(0).dataType.equals("bool") && childrenExpressions.get(1).dataType.equals("bool")) {
                    dataType = "bool";
                }
                else /*(childrenExpressions.get(0).dataType.equals("error") || childrenExpressions.get(1).dataType.equals("error"))*/ {
                    dataType = "error";
                    break;
                }

                //invalid operand type for operator "symbol"
                semantic_errors.add(new OperatorTypeError(symbol, lineNum));
                break;

            case "dot":
                if(childrenExpressions.getFirst().expressionType.equals("id_expr")) {
                    if(!childrenExpressions.getFirst().dataType.equals("error")) {
                        ClassTableEntry entry = symbolTable.classes.get(childrenExpressions.getFirst().dataType);

                        if(childrenExpressions.getLast().isMethod && !childrenExpressions.getLast().paramList.contains("error")) {
                            if(entry == null) {
                                semantic_errors.add(new MemberFunctionUnknownError(childrenExpressions.getFirst().dataType, childrenExpressions.getLast().symbol, childrenExpressions.getLast().paramList, lineNum));
                                dataType = "error";
                                break;
                            }

                            MethodTableEntry method = symbolTable.findMethodTableEntry(childrenExpressions.getLast().extendedMethodId, entry.id);

                            if(method == null) {
                                semantic_errors.add(new MemberFunctionUnknownError(entry.id, childrenExpressions.getLast().symbol, childrenExpressions.getLast().paramList, lineNum));
                                dataType = "error";
                                break;
                            }
                            else {
                                dataType = method.type;
                            }
                        }
                        else if(!childrenExpressions.getLast().isMethod) {
                            if(entry == null) {
                                semantic_errors.add(new FieldUnknownError(childrenExpressions.getFirst().dataType, childrenExpressions.getLast().symbol, lineNum));
                                dataType = "error";
                                break;
                            }

                            DeclTableEntry decl = symbolTable.findDeclTableEntryInClass(childrenExpressions.getLast().symbol, entry.id);

                            if(decl == null) {
                                semantic_errors.add(new FieldUnknownError(entry.id, childrenExpressions.getLast().symbol, lineNum));
                                dataType = "error";
                                break;
                            }
                            else {
                                dataType = decl.type;
                            }
                        }

                    }
                }
                else if(childrenExpressions.getFirst().expressionType.equals("literal")) {
                    if(childrenExpressions.getFirst().dataType.equals("this")) {
                        if(childrenExpressions.getLast().isMethod && !childrenExpressions.getLast().paramList.contains("error")) {
                            MethodTableEntry method = symbolTable.findMethodTableEntry(childrenExpressions.getLast().extendedMethodId, class_scope);

                            if(method == null) {
                                semantic_errors.add(new MemberFunctionUnknownError(class_scope, childrenExpressions.getLast().symbol, childrenExpressions.getLast().paramList, lineNum));
                                dataType = "error";
                                break;
                            }
                            else {
                                if(method_scope.equals("main")) {
                                    semantic_errors.add(new MainError(lineNum));
                                    dataType = "error";
                                    break;
                                }
                                dataType = method.type;
                            }
                        }
                        else if(!childrenExpressions.getLast().isMethod) {
                            DeclTableEntry decl = symbolTable.findDeclTableEntryInClass(childrenExpressions.getLast().symbol, class_scope);

                            if(decl == null) {
                                semantic_errors.add(new FieldUnknownError(class_scope, childrenExpressions.getLast().symbol, lineNum));
                                dataType = "error";
                                break;
                            }
                            else {
                                if(method_scope.equals("main")) {
                                    semantic_errors.add(new MainError(lineNum));
                                    dataType = "error";
                                    break;
                                }
                                dataType = decl.type;
                            }
                        }
                    }
                    else {
                        if(childrenExpressions.getLast().isMethod) {
                            semantic_errors.add(new MemberFunctionUnknownError(childrenExpressions.getFirst().dataType, childrenExpressions.getLast().symbol, childrenExpressions.getLast().paramList, lineNum));
                            dataType = "error";
                            break;
                        }
                        else {
                            semantic_errors.add(new FieldUnknownError(childrenExpressions.getFirst().dataType, childrenExpressions.getLast().symbol, lineNum));
                            dataType = "error";
                            break;
                        }
                    }
                }
                break;
            case "assign":
                if(childrenExpressions.get(0).dataType.equals("error") || childrenExpressions.get(1).dataType.equals("error")) {
                    dataType = "error";
                    break;
                }

                if(AssignIsLeftSideValid(childrenExpressions.getFirst(), symbolTable)) {
                    dataType = "none";
                }
                else {
                    semantic_errors.add(new VariableExpectedError(lineNum));
                    dataType = "error";
                    break;
                }

                /*if(!childrenExpressions.getFirst().expressionType.equals("id_expr")) {
                    semantic_errors.add(new VariableExpectedError(lineNum));
                    dataType = "error";
                    break;
                }

                if(childrenExpressions.getFirst().isMethod) {
                    semantic_errors.add(new VariableExpectedError(lineNum));
                    dataType = "error";
                    break;
                }*/

                if(AssignSidesValid(childrenExpressions.getFirst(), childrenExpressions.getLast(),symbolTable)) {
                    dataType = "none";
                }
                else {
                    semantic_errors.add(new OperatorTypeError(symbol, lineNum));
                }
                break;
        }

        if(parent == null) {
            if(isIfStatement && !dataType.equals("boolean")) {
                if(!dataType.equals("error")) {
                    semantic_errors.add(new ConditionTypeError(lineNum));
                }
            }
            else if(isReturnStatement) {
                if(!dataType.equals("error")) {
                    for (Map.Entry<String, MethodTableEntry> entry : symbolTable.classes.get(class_scope).methods.entrySet()) {
                        if (entry.getValue().name.equals(method_scope) && !entry.getValue().type.equals(dataType)) {
                            semantic_errors.add(new ReturnTypeError(lineNum));
                        }
                    }
                }
            }
            else if(ArePrints(this)) {

            }
            else if(isDotMethod()) {

            }
            else if(!expressionType.equals("assign") && !expressionType.equals("id_expr")) {
                semantic_errors.add(new AssignmentExpectedError(lineNum));
            }
            else if (expressionType.equals("id_expr")) {
                if(!isMethod) {
                    semantic_errors.add(new AssignmentExpectedError(lineNum));
                }
            }
        }

        /*if(parent == null) {
            if(!expressionType.equals("assign")) {
               if(expressionType.equals("id_expr")) {
                   if(isMethod) {

                   }
               }
                semantic_errors.add(new AssignmentExpectedError(lineNum));
            }
        }*/


    }

    public boolean isDotMethod() {
        return expressionType.equals("dot") && childrenExpressions.getLast().isMethod;
    }

    public boolean ArePrints(ExpressionNode root) {
        boolean val = true;

        for (int i = 0; i < root.childrenExpressions.size(); i++) {
            val &= ArePrints(root.childrenExpressions.get(i));
        }

        if(root.expressionType.equals("literal")) {
            return false;
        }
        else if(root.expressionType.equals("id_expr")) {
            if(!root.isMethod) {
                return false;
            }
            else {
                if(root.symbol.equals("print")) {
                    return true;
                }
            }
        }
        else{
            return val;
        }

        return false;
    }

    public boolean AssignIsLeftSideValid(ExpressionNode left, ProgramScope symbolTable) {
        if(left.expressionType.equals("id_expr") && !left.isMethod) {
            return true;
        }

        if(left.expressionType.equals("dot")) {
            if(!left.childrenExpressions.getLast().isMethod) {
                return true;
            }
        }

        return false;
    }

    public boolean AssignSidesValid(ExpressionNode left, ExpressionNode right, ProgramScope symbolTable) {
        if(left.dataType.equals(right.dataType)) {
            return true;
        }

        if(right.symbol.equals("nix")) {
            return true;
        }

        ClassTableEntry leftType = symbolTable.classes.get(left.dataType);
        ClassTableEntry rightType = symbolTable.classes.get(right.dataType);

        if(leftType == null || rightType == null) {
            return false;
        }

        while(rightType.inheritsFrom != null) {
            rightType = symbolTable.classes.get(rightType.inheritsFrom);

            if(leftType.id.equals(rightType.id)) {
                return true;
            }
        }

        return false;
    }

    /*inserts Expression Node into tree
    * Required: ExpressionNode.childrenExpressions MUST have its final size */
    public boolean Insert(ExpressionNode newExpression) {
        for (int i = 0; i < childrenExpressions.size(); i++) {
            if(childrenExpressions.get(i) == null) {
               newExpression.parent = this;
               childrenExpressions.set(i, newExpression);
               return true;
            }
            else if(childrenExpressions.get(i).Insert(newExpression)) {
                return true;
            }
        }

        return false;
    }
}

