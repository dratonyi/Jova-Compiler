package at.tugraz.ist.cc.error;

import at.tugraz.ist.cc.error.lexandparse.LexicalError;
import at.tugraz.ist.cc.error.lexandparse.SyntaxError;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import java.util.List;

public class ParserErrorListener extends BaseErrorListener {
    private final List<SyntaxError> syntax_errors;

    public ParserErrorListener(List<SyntaxError> syntax_errors) {
        this.syntax_errors = syntax_errors;
    }

    @Override
    public void syntaxError(
            Recognizer<?, ?> recognizer,
            Object offendingSymbol,
            int line,
            int charPositionInLine,
            String msg,
            RecognitionException e
    ) {
        syntax_errors.add(new SyntaxError(msg, line, charPositionInLine));
    }
}
