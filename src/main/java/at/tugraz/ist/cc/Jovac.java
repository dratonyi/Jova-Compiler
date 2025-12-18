package at.tugraz.ist.cc;

import at.tugraz.ist.cc.error.LexerErrorListener;
import at.tugraz.ist.cc.error.ParserErrorListener;
import at.tugraz.ist.cc.error.lexandparse.LexicalError;
import at.tugraz.ist.cc.error.lexandparse.SyntaxError;
import at.tugraz.ist.cc.error.semantic.SemanticError;
import at.tugraz.ist.cc.error.warning.JovaWarning;
import at.tugraz.ist.cc.io.*;
import at.tugraz.ist.cc.io.SemanticAnalysisVisitor;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * DO NOT CHANGE THE NAME OF THIS CLASS OR MOVE IT TO ANOTHER PACKAGE! You can
 * add new fields or methods though.
 * This class will be instantiated to automatically test your submissions.
 *
 * <p>TODO: Start implementing Task 1-3 here...</p>
 */
public class Jovac {
    /**
    * You can use these members to collect the respective compilation errors.
    */
    private final List<LexicalError> lexical_errors = new LinkedList<>();
    private final List<SyntaxError> syntax_errors = new LinkedList<>();
    private final List<SemanticError> semantic_errors = new LinkedList<>();;
    private final List<JovaWarning> warnings = new LinkedList<>();;

    private ProgramScope programScopeTable = new ProgramScope();
    private ParseTree parseTree;
    public List<ExpressionNode> expressionRoots = new ArrayList<ExpressionNode>();

    public String sourceName = null;

    public int currStackSize = 0;

    /**
     * DO NOT CHANGE THE SIGNATURE, RETURN TYPE, OR ACCESS MODIFIER OF THIS
     * METHOD! This method is called by the test system to test your Task 1
     * submission.
     *
     * <p>TODO: Start implementing Task 1 here...</p>
     *
     * @param file_path
     *        A string representing the path to the input .jova file.
     */
    public void task1(String file_path) {
      // TODO: Implement Task 1.

        try {
            JovaLexer lexer = new JovaLexer(CharStreams.fromFileName(file_path));
            lexer.removeErrorListeners();
            lexer.addErrorListener(new LexerErrorListener(lexical_errors));

            JovaParser parser = new JovaParser(new CommonTokenStream(lexer));
            parser.removeErrorListeners();
            parser.addErrorListener(new ParserErrorListener(syntax_errors));

            parseTree = parser.program();

            JovaErrorPrinter.printLexerErrors(lexical_errors);
            JovaErrorPrinter.printSyntaxErrors(syntax_errors);

            if(!lexical_errors.isEmpty() || !syntax_errors.isEmpty()) {
                return;
            }

            //builds syntax tree and finds any double decl errors
            SemanticAnalysisVisitor semanticAnalysisVisitor = new SemanticAnalysisVisitor(programScopeTable, semantic_errors, warnings);
            semanticAnalysisVisitor.visit(parseTree);
            semanticAnalysisVisitor.findUnknownId();
            semanticAnalysisVisitor.findCyclicInheritance();
            semanticAnalysisVisitor.findOverrideWarnings();

            //JovaErrorPrinter.printSemanticErrors(semantic_errors);
            JovaErrorPrinter.printWarnings(warnings);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }


    /**
     * DO NOT CHANGE THE SIGNATURE, RETURN TYPE, OR ACCESS MODIFIER OF THIS
     * METHOD! This method is called by the test system to test your Task 2
     * submission.
     *
     * <p>TODO: Start implementing Task 2 here...</p>
     *
     * @param file_path
     *        A string representing the path to the input .jova file.
     */
    public void task2(String file_path) {
      // TODO: Implement Task 2.
        //task1(file_path);
        /*task1(file_path);
        if(!lexical_errors.isEmpty() || !syntax_errors.isEmpty() || !semantic_errors.isEmpty()) {
            return;
        }*/

        TypeCheckVisitor typeCheckVisitor = new TypeCheckVisitor(programScopeTable, semantic_errors, expressionRoots);
        typeCheckVisitor.visit(parseTree);
        for (int i = 0; i < typeCheckVisitor.expressionRoots.size(); i++) {
            typeCheckVisitor.expressionRoots.get(i).checkExpression(programScopeTable, syntax_errors, semantic_errors);
        }

        JovaErrorPrinter.printSemanticErrors(semantic_errors);
    }


    /**
     * DO NOT CHANGE THE SIGNATURE, RETURN TYPE, OR ACCESS MODIFIER OF THIS
     * METHOD! This method is called by the test system to test your Task 3
     * submission.
     *
     * <p>TODO: Start implementing Task 3 here...</p>
     *
     * @param file_path
     *        A string representing the path to the input .jova file.
     *
     * @param out_path
     *        A string representing the path to the output directory where the
     *        generated .j files should be placed.
     */
    public void task3(String file_path, String out_path) {
      // TODO: Implement Task 3.


        task1(file_path);
        if(!lexical_errors.isEmpty() || !syntax_errors.isEmpty() || !semantic_errors.isEmpty()) {
            JovaErrorPrinter.printSemanticErrors(semantic_errors);
            //JovaErrorPrinter.printWarnings(warnings);
            return;
        }

        //JovaErrorPrinter.printWarnings(warnings);
        //JovaErrorPrinter.printLexerErrors(lexical_errors);
        //JovaErrorPrinter.printSyntaxErrors(syntax_errors);

        task2(file_path);
        if(!lexical_errors.isEmpty() || !syntax_errors.isEmpty() || !semantic_errors.isEmpty()) {
            //JovaErrorPrinter.printSemanticErrors(semantic_errors);
            return;
        }

        String[] path = file_path.split("\\\\");
        sourceName = path[path.length - 1];

        //JovaErrorPrinter.printSemanticErrors(semantic_errors);

        createFiles(out_path);

        for(ClassTableEntry classEntry : programScopeTable.classes.values()) {
            writeFile(classEntry);
        }
        //TODO
    }

    private void createFiles(String out_path) {
        File outFile = new File(out_path);
        outFile.mkdirs();

        String class_path;

        for(ClassTableEntry classEntry : programScopeTable.classes.values()) {
            class_path = classEntry.id + ".j";

            classEntry.file = new File(out_path, class_path);

            try {
                classEntry.file.createNewFile();
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void writeFile(ClassTableEntry classEntry) {
        writeFileHeader(classEntry);
        writeClassVariables(classEntry);

        writeConstructor(classEntry);

        for(MethodTableEntry methodEntry : classEntry.methods.values()) {
            writeMethod(methodEntry);
        }
    }

    private void writeConstructor(ClassTableEntry classEntry) {
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(classEntry.file, true))) {
            writer.newLine();
            writer.write(".method public <init>()V");
            writer.newLine();
            writer.write("\taload_0");
            writer.newLine();

            if(classEntry.inheritsFrom == null) {
                writer.write("\tinvokespecial java/lang/Object/<init>()V");
            }
            else {
                writer.write("\tinvokespecial " + classEntry.inheritsFrom + "/<init>()V");
            }

            writer.newLine();
            writer.write("\treturn");
            writer.newLine();
            writer.write(".end method");
            writer.newLine();
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void writeClassVariables(ClassTableEntry classEntry) {
        for(DeclTableEntry field : classEntry.vars.values()) {
            try(BufferedWriter writer = new BufferedWriter(new FileWriter(classEntry.file, true))) {
                writer.newLine();
                writer.write(".field public " + field.id + " " + getJType(field.type));
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }

        try(BufferedWriter writer = new BufferedWriter(new FileWriter(classEntry.file, true))) {
            writer.newLine();
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void writeMethod(MethodTableEntry methodEntry) {
        writeMethodSignature(methodEntry);

        try(BufferedWriter writer = new BufferedWriter(new FileWriter(methodEntry.parent.file, true))) {
            writer.write("\t.limit stack 50");
            writer.newLine();
        }
        catch (IOException e) {
            e.printStackTrace();
        }

        writeLocalArrayDecl(methodEntry);

        for (ExpressionNode expression : expressionRoots) {
            if(expression.method_scope.equals(methodEntry.id)) {
                writeExpression(expression, methodEntry);
            }
        }

        try(BufferedWriter writer = new BufferedWriter(new FileWriter(methodEntry.parent.file, true))) {
            writer.write(".end method");
            writer.newLine();
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }


    private void writeExpression(ExpressionNode expression, MethodTableEntry method) {
        if(expression.isReturnStatement) {
            writeReturnStatement(expression, method);
            return;
        }
        else if(expression.isIfStatement) {
            writeIfStatement();
            return;
        }
        else if(expression.isMethod) {
            writeMethodExpression(method, expression);
            return;
        }
        else if(expression.expressionType.equals("assign")) {
            writeAssignment(expression, method);
        }
        else if(expression.expressionType.equals("addop")) {
            //this is for adding multiple print statements
            writePureExpression(method, expression, false, true);
        }
    }



    private void writePureExpression(MethodTableEntry method, ExpressionNode expression, boolean ignoreFunReturn, boolean ignoreOps) {
        if(!expression.expressionType.equals("dot")) {
            for (ExpressionNode child : expression.childrenExpressions) {
                writePureExpression(method, child, ignoreFunReturn, ignoreOps);
            }
        }

        switch(expression.expressionType) {
            case "id_expr":
                //call special method to handle the method or add variable to stack
                if (expression.isMethod) {
                    writeLocalMethodCall(expression, method, ignoreFunReturn);
                }
                else {
                    putVarOnStack(expression, method);
                }
                break;
            case "dot":
                if (expression.isMethod) {

                }
                else {
                    putGlobalVarOnStack(expression, method);
                }
                break;
            case "literal":
                putLiteralOnStack(expression, method);
                break;
            case "relop":
                writeRelop(method, expression);
                break;
            case "mulop":
            case "addop":
                if(ignoreOps) {
                    return;
                }
            case "and":
            case "or":
                writeStackOperation(expression, method);
                break;
            case "prefix":
                if(expression.symbol.equals("-")) {
                    writeNegativeSign(expression, method);
                }
                else if(expression.symbol.equals("!")) {
                    writeNotOperator(expression, method);
                }
                break;
            case "new":
                writeNew(expression, method);
                break;
        }
    }

    private void writeNew(ExpressionNode expression, MethodTableEntry methodEntry) {
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(methodEntry.parent.file, true))) {
            writer.write("\tnew " + expression.symbol);
            writer.newLine();
            writer.write("\tdup");
            writer.newLine();
            writer.write("\tinvokespecial "  + expression.symbol + "/<init>()V");
            writer.newLine();
        }
        catch (IOException e) {
            e.printStackTrace();
        }

        currStackSize++;
        methodEntry.updateMaxStackSize(currStackSize);
    }

    private void writeLocalMethodCall(ExpressionNode expression, MethodTableEntry methodEntry, boolean ignoreFunReturn) {
        if(expression.symbol.equals("print")) {
            try(BufferedWriter writer = new BufferedWriter(new FileWriter(methodEntry.parent.file, true))) {
                writer.write("\tgetstatic java/lang/System/out Ljava/io/PrintStream;");
                writer.newLine();
                writer.write("\tswap");
                writer.newLine();
                writer.write("\tinvokevirtual java/io/PrintStream/print(");

                switch(expression.childrenExpressions.getFirst().dataType) {
                    case "int":
                        writer.write("I)V");
                        break;
                    case "bool":
                        writer.write("Z)V");
                        break;
                    case "string":
                        writer.write("Ljava/lang/String;)V");
                        break;
                }
                writer.newLine();

                if(ignoreFunReturn) {
                    writer.write("\ticonst_0");
                    writer.newLine();
                    writer.write("\tpop");
                    writer.newLine();
                }
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void writeRelop(MethodTableEntry methodEntry, ExpressionNode expression) {
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(methodEntry.parent.file, true))) {
            switch(expression.symbol) {
                case "==":
                    writer.write("\tif_icmpeq LabelTrue");
                    break;
                case "!=":
                    writer.write("\tif_icmpne LabelTrue");
                    break;
                case ">":
                    writer.write("\tif_icmpgt LabelTrue");
                    break;
                case "<":
                    writer.write("\tif_icmplt LabelTrue");
                    break;
            }

            writer.newLine();
            writer.write("\ticonst_0");
            writer.newLine();
            writer.write("\tgoto LabelEnd");
            writer.newLine();
            writer.write("\tLabelTrue:");
            writer.newLine();
            writer.write("\ticonst_1");
            writer.newLine();
            writer.write("\tLabelEnd:");
            writer.newLine();
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void writeNotOperator(ExpressionNode expression, MethodTableEntry methodEntry) {
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(methodEntry.parent.file, true))) {
            writer.write("\tifeq LabelTrue");
            writer.newLine();
            writer.write("\ticonst_0");
            writer.newLine();
            writer.write("\tgoto LabelEnd");
            writer.newLine();
            writer.write("\tLabelTrue:");
            writer.newLine();
            writer.write("\ticonst_1");
            writer.newLine();
            writer.write("\tLabelEnd:");
            writer.newLine();
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void writeNegativeSign(ExpressionNode expression, MethodTableEntry methodEntry) {
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(methodEntry.parent.file, true))) {
            writer.write("\t" + "ineg");
            writer.newLine();
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void writeStackOperation(ExpressionNode expression, MethodTableEntry methodEntry) {
        String printText = null;

        switch(expression.expressionType) {
            case "mulop":
                if(expression.symbol.equals("*")) {
                    printText = "imul";
                }
                else if(expression.symbol.equals("/")) {
                    printText = "idiv";
                }
                else if(expression.symbol.equals("%")) {
                    printText = "irem";
                }
                break;
            case "addop":
                if(expression.symbol.equals("+")) {
                    printText = "iadd";
                }
                else if(expression.symbol.equals("-")) {
                    printText = "isub";
                }
                break;
            case "and":
                printText = "iand";
                break;
            case "or":
                printText = "ior";
                break;
        }

        try(BufferedWriter writer = new BufferedWriter(new FileWriter(methodEntry.parent.file, true))) {
            writer.write("\t" + printText);
            writer.newLine();
        }
        catch (IOException e) {
            e.printStackTrace();
        }

        currStackSize --;
    }

    private void putGlobalVarOnStack(ExpressionNode expression, MethodTableEntry methodEntry) {
        ExpressionNode classExpression = expression.childrenExpressions.getFirst();
        ExpressionNode fieldExpression = expression.childrenExpressions.getLast();

        ClassTableEntry classEntry = null;

        if(classExpression.symbol.equals("this")) {
            classEntry = methodEntry.parent;
        }
        else {
            classEntry = methodEntry.parent;
            classEntry = programScopeTable.classes.get(classEntry.vars.get(classExpression.symbol).type);
        }

        try(BufferedWriter writer = new BufferedWriter(new FileWriter(methodEntry.parent.file, true))) {
            if(classExpression.symbol.equals("this")) {
                writer.write("\taload_0");
                writer.newLine();
            }

            writer.write("\tgetfield " + classEntry.id + "/" + fieldExpression.symbol + " " + getJType(fieldExpression.dataType));
            writer.newLine();
        }
        catch (IOException e) {
            e.printStackTrace();
        }

        currStackSize++;
        methodEntry.updateMaxStackSize(currStackSize);
    }

    private void putLiteralOnStack(ExpressionNode literal, MethodTableEntry methodEntry) {
        String typeString = null;

        switch(literal.dataType) {
            case "int":
                typeString = "sipush " + literal.symbol;
                break;
            case "bool":

                if(literal.symbol.equals("true")) {
                    typeString = "iconst_1";
                }
                else {
                    typeString = "iconst_0";
                }
                break;
            case "string":
                typeString = "ldc " + literal.symbol;
                break;
        }

        currStackSize++;
        methodEntry.updateMaxStackSize(currStackSize);

        try(BufferedWriter writer = new BufferedWriter(new FileWriter(methodEntry.parent.file, true))) {
            writer.write("\t" + typeString);
            writer.newLine();
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void putVarOnStack(ExpressionNode var, MethodTableEntry methodEntry) {
        DeclTableEntry decl = programScopeTable.findDeclTableEntry(var.symbol, var.class_scope, var.method_scope);
        String printString = null;

        //should not happen at this point in the program
        if(decl == null) {
            return;
        }

        if(var.dataType.equals("int") || var.dataType.equals("bool")) {
            printString = "iload " + decl.localArrayIndex;
        }
        else {
            printString = "aload " + decl.localArrayIndex;
        }

        try(BufferedWriter writer = new BufferedWriter(new FileWriter(methodEntry.parent.file, true))) {
            writer.write("\t" + printString);
            writer.newLine();
        }
        catch (IOException e) {
            e.printStackTrace();
        }

        currStackSize++;
        methodEntry.updateMaxStackSize(currStackSize);
    }

    private void writeAssignment(ExpressionNode expression, MethodTableEntry methodEntry) {
        //call a method to evaluate and write the right hand side of the assignment

        //find which variable to assign
        ExpressionNode toAssign = expression.childrenExpressions.getFirst();

        if(toAssign.expressionType.equals("dot") && toAssign.childrenExpressions.getFirst().symbol.equals("this")) {
            try(BufferedWriter writer = new BufferedWriter(new FileWriter(methodEntry.parent.file, true))) {
                writer.write("\taload 0");
                writer.newLine();
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }

        //writes the code for the actual expression that is on the right hand side of the equal sign
        writePureExpression(methodEntry, expression.childrenExpressions.getLast(), false, false);

        String location = null;
        String storeString = getStoreType(toAssign.dataType);

        if(toAssign.expressionType.equals("id_expr")) {
            DeclTableEntry var = programScopeTable.findDeclTableEntry(toAssign.symbol, toAssign.class_scope, toAssign.method_scope);
            if(var != null) {
                location = Integer.toString(var.localArrayIndex);
            }
        }
        else if (toAssign.expressionType.equals("dot")) {
            storeString = "putfield";
            String classId;
            String varId;
            String type;

            ExpressionNode varClass = toAssign.childrenExpressions.getFirst();
            ExpressionNode varName = toAssign.childrenExpressions.getLast();

            if(varClass.symbol.equals("this")) {
                classId = methodEntry.parent.id;
            }
            else {
                classId = varClass.symbol;
            }

            varId = varName.symbol;

            type = getJType(toAssign.dataType);

            location = classId + "/" + varId + " " + type;
        }

        try(BufferedWriter writer = new BufferedWriter(new FileWriter(methodEntry.parent.file, true))) {
            writer.write("\t" + storeString + " " + location);
            writer.newLine();
            writer.newLine();
        }
        catch (IOException e) {
            e.printStackTrace();
        }

        currStackSize--;
    }

    private String getStoreType(String type) {
        return switch (type) {
            case "bool", "int" -> "istore";
            default -> "astore";
        };
    }

    private void writeReturnStatement(ExpressionNode expression, MethodTableEntry methodEntry) {

        if(!methodEntry.name.equals("main")) {
            writePureExpression(methodEntry, expression, false, false);
        }

        try(BufferedWriter writer = new BufferedWriter(new FileWriter(methodEntry.parent.file, true))) {
            if(methodEntry.name.equals("main")) {
                writer.write("\treturn");
            }
            else if(expression.dataType.equals("int") || expression.dataType.equals("bool")) {
                writer.write("\tireturn");
            }
            else {
                writer.write("\tareturn");
            }

            writer.newLine();
        }
        catch (IOException e) {
            e.printStackTrace();
        }

        currStackSize--;
    }

    private void writeIfStatement() {

    }

    private void writeMethodExpression(MethodTableEntry methodEntry, ExpressionNode expression) {
        //load parameters by calling the writePur
        writePureExpression(methodEntry, expression, true, false);
    }

    private void putParamsOnStack(MethodTableEntry methodEntry, ExpressionNode expression) {
        String loadType = null;
        String loadVal = null;

        for (ExpressionNode param : expression.childrenExpressions) {
            if(param.expressionType.equals("literal")) {
                if(param.dataType.equals("int") || param.dataType.equals("bool")) {
                    loadType = "sipush";
                    loadVal = param.symbol;
                }
                else {
                    loadType = "ldc";
                    loadVal = param.symbol;
                }
            }
            else if(param.expressionType.equals("id_expr")) {

            }

            try(BufferedWriter writer = new BufferedWriter(new FileWriter(methodEntry.parent.file, true))) {
                writer.write(loadType + " " + loadVal);
                writer.newLine();
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void writeLocalArrayDecl(MethodTableEntry methodEntry) {
        int localArraySize = 0;

        //if(!methodEntry.name.equals("main")) {
        localArraySize++;
        //}

        for (DeclTableEntry local : methodEntry.vars.values()) {
            local.localArrayIndex = localArraySize;
            localArraySize++;
        }

        try(BufferedWriter writer = new BufferedWriter(new FileWriter(methodEntry.parent.file, true))) {
            writer.write("\t.limit locals " + localArraySize);
            writer.newLine();
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void writeMethodSignature(MethodTableEntry methodEntry) {
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(methodEntry.parent.file, true))) {
            writer.newLine();

            if(!methodEntry.name.equals("main")) {
                writer.write(".method public " + methodEntry.name + "(");

                for(String parameter: methodEntry.parameters) {
                    writer.write(getJType(parameter));
                }

                writer.write(")" + getJType(methodEntry.type));
            }
            else {
                writer.write(".method public static main([Ljava/lang/String;)V");
            }

            writer.newLine();
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String getJType(String fieldType) {
        switch(fieldType) {
            case "int":
                return "I";
            case "bool":
                return "Z";
            case "string":
                return "Ljava/lang/String;";
            case "void":
                return "V";
            default:
                return "L" + fieldType + ";";
        }
    }


    private void writeFileHeader(ClassTableEntry classEntry) {
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(classEntry.file))) {
            writer.write(".source " + sourceName);
            writer.newLine();
            writer.write(".class public " + classEntry.id);
            writer.newLine();

            if(classEntry.inheritsFrom == null) {
                writer.write(".super java/lang/Object");
            }
            else {
                writer.write(".super java/lang/" + classEntry.inheritsFrom);
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }


    /**
     * DO NOT CHANGE THE SIGNATURE, RETURN TYPE, OR ACCESS MODIFIER OF THIS
     * METHOD! This method is called by the test system to test your Task 1
     * submission.
     *
     * <p>TODO: Implement for Task 1.1.</p>
     */
    public Collection<LexicalError> getLexicalErrors() {
        if(lexical_errors.isEmpty()) {
            return Collections.emptyList();
        }

        return new LinkedList<LexicalError>(lexical_errors);
    }


    /**
     * DO NOT CHANGE THE SIGNATURE, RETURN TYPE, OR ACCESS MODIFIER OF THIS
     * METHOD! This method is called by the test system to test your Task 1
     * submission.
     *
     * <p>TODO: Implement for Task 1.1.</p>
     */
    public Collection<SyntaxError> getSyntaxErrors() {
        if(syntax_errors.isEmpty()) {
            return Collections.emptyList();
        }

        return new LinkedList<SyntaxError>(syntax_errors);
    }


    /**
     * DO NOT CHANGE THE SIGNATURE, RETURN TYPE, OR ACCESS MODIFIER OF THIS
     * METHOD! This method is called by the test system to test your Task 2
     * and 3 submission.
     *
     * <p>TODO: Implement for Task 1.2.</p>
     */
    public Collection<SemanticError> getSemanticErrors() {
        if(semantic_errors.isEmpty()) {
            return Collections.emptyList();
        }

        return new LinkedList<SemanticError>(semantic_errors);
    }


    /**
     * DO NOT CHANGE THE SIGNATURE, RETURN TYPE, OR ACCESS MODIFIER OF THIS
     * METHOD! This method is called by the test system to test your Task 2
     * and 3 submission.
     *
     * <p>TODO: Implement for Task 1.2.</p>
     */
    public Collection<JovaWarning> getWarnings() {
        if(warnings.isEmpty()) {
            return Collections.emptyList();
        }

        return new LinkedList<JovaWarning>(warnings);
    }
}
