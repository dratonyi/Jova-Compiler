package at.tugraz.ist.cc.error;

import at.tugraz.ist.cc.error.lexandparse.LexicalError;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import java.util.List;

public class LexerErrorListener extends BaseErrorListener {
    private final List<LexicalError> lexical_errors;

    public LexerErrorListener(List<LexicalError> lexical_errors) {
        this.lexical_errors = lexical_errors;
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
        lexical_errors.add(new LexicalError(msg, line, charPositionInLine));
    }
}
