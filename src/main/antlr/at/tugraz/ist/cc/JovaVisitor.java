// Generated from C:/Coding/Compilers/group-8/src/main/antlr/at/tugraz/ist/cc/Jova.g4 by ANTLR 4.13.2
import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link JovaParser}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface JovaVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link JovaParser#program}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProgram(JovaParser.ProgramContext ctx);
	/**
	 * Visit a parse tree produced by {@link JovaParser#class_decl}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClass_decl(JovaParser.Class_declContext ctx);
	/**
	 * Visit a parse tree produced by {@link JovaParser#class_body}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClass_body(JovaParser.Class_bodyContext ctx);
	/**
	 * Visit a parse tree produced by {@link JovaParser#method}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMethod(JovaParser.MethodContext ctx);
	/**
	 * Visit a parse tree produced by {@link JovaParser#type}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitType(JovaParser.TypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link JovaParser#param_list}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParam_list(JovaParser.Param_listContext ctx);
	/**
	 * Visit a parse tree produced by {@link JovaParser#block}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBlock(JovaParser.BlockContext ctx);
	/**
	 * Visit a parse tree produced by {@link JovaParser#decl}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDecl(JovaParser.DeclContext ctx);
	/**
	 * Visit a parse tree produced by {@link JovaParser#if_stmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIf_stmt(JovaParser.If_stmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link JovaParser#while_stmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitWhile_stmt(JovaParser.While_stmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link JovaParser#return_stmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitReturn_stmt(JovaParser.Return_stmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link JovaParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExpr(JovaParser.ExprContext ctx);
	/**
	 * Visit a parse tree produced by {@link JovaParser#id_expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitId_expr(JovaParser.Id_exprContext ctx);
	/**
	 * Visit a parse tree produced by {@link JovaParser#literal}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLiteral(JovaParser.LiteralContext ctx);
}