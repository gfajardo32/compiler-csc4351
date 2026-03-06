
package Parse;

import java.util.ArrayList;
import Absyn.*;
import java.util.Optional;
import Parse.antlr_build.Parse.*;

import org.antlr.v4.runtime.ParserRuleContext;


/*
 * Hello, I assume that you have read the material in gParser.g4
 *
 * This file is your "Visitor". 
 *
 * Your job is to write visit functions for each parse rule in the gParser.g4 
 * file. Each visit function needs to return the corresponding Absyn node.
 *
 * The driver file you have been provided will print whatever is returned from
 * this visitor. If you successfully return the Absyn nodes, you will see them 
 * print in the terminal.
 *
 * If you get stuck of lost: Each context object can be found
 * in gParser.java. Just search "Context".
 *
 * 
*/

public class ASTBuilder extends gParserBaseVisitor<Absyn> {

   //visitProgram
   @Override
   public Absyn visitProgram(gParser.ProgramContext ctx) {
      DeclList decls = new DeclList(0);
      for (gParser.DeclarationContext dctx : ctx.declaration()) {
        decls.list.add((Decl)visit(dctx));
      }
      return decls;
   }

   //visitVarDecl
   @Override
   public Absyn visitVarDecl(gParser.VarDeclContext ctx) {
      int pos = ctx.VAR().getSymbol().getLine();
      String name = ctx.ID().getText();
      Type type = (Type) visit(ctx.type());
      Exp init = (ctx.initialization() != null) ? (Exp) visit(ctx.initialization()) : null;
      return new VarDecl(pos, type, name, init);
   }

   //visitFunDecl
      @Override
   public Absyn visitFunDecl(gParser.FunDeclContext ctx) {
      int pos = ctx.FUN().getSymbol().getLine();
      String name = ctx.ID().getText();
      Type returnType = (Type) visit(ctx.type());
      
      DeclList params = (ctx.parameters() != null) ? (DeclList) visit(ctx.parameters()) : new DeclList(pos);
      
      Stmt body = (Stmt) visit(ctx.statement());

      return new FunDecl(pos, returnType, name, params, body);
   }

   //visitCompStmt
   @Override
   public Absyn visitCompStmt(gParser.CompStmtContext ctx) {
      int pos = ctx.LCURLY().getSymbol().getLine();

      DeclList decls = new DeclList(pos);
      for (gParser.DeclarationContext dctx : ctx.declaration()) {
         Absyn res = visit(dctx);
         if (res != null) decls.list.add((Decl) res);
      }

      StmtList stmts = new StmtList(pos); 
      for (gParser.StatementContext sctx : ctx.statement()) {
         Absyn res = visit(sctx);
         if (res != null) {
            stmts.list.add((Stmt) res);
         }
      }
      return new CompStmt(pos, decls, stmts);
   }

   //visitIfStmt
   @Override
   public Absyn visitIfStmt(gParser.IfStmtContext ctx) {
      int pos = ctx.IF().getSymbol().getLine();
      Exp condition = (Exp) visit(ctx.expr());
      Stmt if_statement = (Stmt) visit(ctx.statement());
      Stmt else_statement = new EmptyStmt(pos);
      return new IfStmt(pos, condition, if_statement, else_statement);
   }

   //visitWhileStmt  Guido 
   @Override
   public Absyn visitWhileStmt(gParser.WhileStmtContext ctx) {
      int pos = ctx.getStart().getLine();
      Exp expression = (Exp) visit(ctx.expr());
       Stmt statement = (Stmt) visit(ctx.statement());
      return new WhileStmt(pos, expression, statement);
   }

   //visitExprStmt   Guido
   @Override
   public Absyn visitExprStmt(gParser.ExprStmtContext ctx) {
      int pos = ctx.getStart().getLine();
      Exp expression = (Exp) visit(ctx.expr());
      return new ExprStmt(pos, expression);
   }

   //visitReturnStmt Guido
   @Override
   public Absyn visitReturnStmt(gParser.ReturnStmtContext ctx) {
      int pos = ctx.getStart().getLine();
      Exp expression = (Exp) visit(ctx.initializer());
      return new ReturnStmt(pos, expression);
   }

   //visitBreakStmt
   @Override
   public Absyn visitBreakStmt(gParser.BreakStmtContext ctx) {
      System.out.println("Visiting Break Statement");
      int pos = ctx.BREAK().getSymbol().getLine();
      return new BreakStmt(pos);
   }

   //visitBinOp
   @Override
   public Absyn visitBinOp(gParser.BinOpContext ctx) {
      int pos = ctx.op.getLine();
      Exp left = (Exp) visit(ctx.expr(0));
      Exp right = (Exp) visit(ctx.expr(1));
      String operator = ctx.op.getText();
      return new BinOp(pos, left, operator, right);
   }

   //visitDecLit
   @Override
   public Absyn visitDecLit(gParser.DecLitContext ctx) {
      int pos = ctx.getStart().getLine();
      int value = Integer.parseInt(ctx.DECIMAL_LITERAL().getText());
      return new DecLit(pos, value);
   }

   //visitType
      @Override
      public Absyn visitType(gParser.TypeContext ctx) {
      int pos = ctx.getStart().getLine();
      boolean isConst = (ctx.CONST() != null);
      String name = ctx.type_name().getText();
      int pointerCount = ctx.STAR().size();
      DeclList brackets = new DeclList(0);
      return new Type(pos, isConst, name, pointerCount, brackets);
   }

   //visitTypeDefDecl   MV
   @Override
   public Absyn visitTypeDefDecl(gParser.TypeDefDeclContext ctx) {
      int pos = ctx.TYPEDEF().getSymbol().getLine();
      Type type = (Type) visit(ctx.type());
      String name = ctx.ID().getText();
      return new TypeDefDecl(pos, type, name);
   }
   //visitEmptyArrayBrackets  MV
   @Override
   public Absyn visitEmptyArrayBrackets(gParser.EmptyArrayBracketsContext ctx) {
      int pos = ctx.getStart().getLine();
      return new EmptyArrayBrackets(pos);
   }
   //visitExprArrayBrackets  MV
   @Override
   public Absyn visitExprArrayBrackets(gParser.ExprArrayBracketsContext ctx) {
      int pos = ctx.getStart().getLine();
      Exp size = (Exp) visit(ctx.expr());
      return new ExprArrayBrackets(pos, size);
   }

   //visitIfElseStmt Guido
   @Override
   public Absyn visitIfElseStmt(gParser.IfElseStmtContext ctx) {
      int pos = ctx.getStart().getLine();
      Exp condition = (Exp) visit(ctx.expr());
      Stmt thenStmt = (Stmt) visit(ctx.statement(0));
      Stmt elseStmt = (Stmt) visit(ctx.statement(1));
      return new IfStmt(pos, condition, thenStmt, elseStmt);
   }
   //visitStructorUnionDecl  MV
   @Override
   public Absyn visitStructorUnionDecl(gParser.StructorUnionDeclContext ctx) {
      int pos = ctx.getStart().getLine();
      String name = ctx.ID().getText();
      DeclList fields = new DeclList(pos);
      for (gParser.DeclarationContext dctx : ctx.declaration()) {
         Absyn res = visit(dctx);
         if (res != null) fields.list.add((Decl) res);
      }
      return new StructorUnionDecl(pos, name, fields);
   }
   //visitInitialization
   //visitInitalizer
   //visitParenExp
   //visitUnaryExp
   //visitArrayExp
   //visitFunExp
   //visitAssignExp
   //visitID
   //visitStrLit


}
