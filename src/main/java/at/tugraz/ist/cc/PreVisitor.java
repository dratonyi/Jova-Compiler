package at.tugraz.ist.cc;
import java.util.*;

import at.tugraz.ist.cc.error.lexandparse.SyntaxError;
import at.tugraz.ist.cc.error.semantic.*;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.TerminalNode;

public class PreVisitor extends JovaBaseVisitor<Void>{

    public List<String> class_names ;

    public PreVisitor(List<String> class_names) {
        this.class_names = class_names;
    }

    @Override
    public Void visitProgram(JovaParser.ProgramContext ctx) {
        return visitChildren(ctx);
    }

    public Void visitClass_decl(JovaParser.Class_declContext ctx) {
        String className = ctx.CLASS_ID(0).getText();
        class_names.add(className);
        return null;
    }
}