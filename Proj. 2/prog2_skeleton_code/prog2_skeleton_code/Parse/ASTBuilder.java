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

   //visitProgram -Matthew
   @Override
   public Absyn visitProgram(gParser.ProgramContext ctx) {
      DeclList decls = new DeclList(0);
      for (gParser.DeclarationContext dctx : ctx.declaration()) {
        decls.list.add((Decl)visit(dctx));
      }
      return decls;
   }

   //visitCompStmt -Matthew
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
         if (res != null) stmts.list.add((Stmt) res);
      }
      return new CompStmt(pos, decls, stmts);
   }

   //visitIfStmt -Matthew
   @Override
   public Absyn visitIfStmt(gParser.IfStmtContext ctx) {
      int pos = ctx.IF().getSymbol().getLine();
      Exp condition = (Exp) visit(ctx.expr());
      Stmt if_statement = (Stmt) visit(ctx.statement());
      Stmt else_statement = new EmptyStmt(pos);
      return new IfStmt(pos, condition, if_statement, else_statement);
   }

  //visitIfElseStmt -Guido
   @Override
   public Absyn visitIfElseStmt(gParser.IfElseStmtContext ctx) {
      int pos = ctx.getStart().getLine();
      Exp condition = (Exp) visit(ctx.expr());
      Stmt thenStmt = (Stmt) visit(ctx.statement(0));
      Stmt elseStmt = (Stmt) visit(ctx.statement(1));
      return new IfStmt(pos, condition, thenStmt, elseStmt);
   }

   //visitWhileStmt -Guido
   @Override
   public Absyn visitWhileStmt(gParser.WhileStmtContext ctx) {
      int pos = ctx.getStart().getLine();
      Exp expression = (Exp) visit(ctx.expr());
      Stmt statement = (Stmt) visit(ctx.statement());
      return new WhileStmt(pos, expression, statement);
   }

   //visitExprStmt -Guido
   @Override
   public Absyn visitExprStmt(gParser.ExprStmtContext ctx) {
      int pos = ctx.getStart().getLine();
      Exp expression = (Exp) visit(ctx.expr());
      return new ExprStmt(pos, expression);
   }

   //visitReturnStmt -Guido
   @Override
   public Absyn visitReturnStmt(gParser.ReturnStmtContext ctx) {
      int pos = ctx.getStart().getLine();
      Exp expression = (Exp) visit(ctx.initializer());
      return new ReturnStmt(pos, expression);
   }

   //visitBreakStmt -Matthew
   @Override
   public Absyn visitBreakStmt(gParser.BreakStmtContext ctx) {
      int pos = ctx.BREAK().getSymbol().getLine();
      return new BreakStmt(pos);
   }

   //visitVarDecl -Matthew
   @Override
   public Absyn visitVarDecl(gParser.VarDeclContext ctx) {
      int pos = ctx.VAR().getSymbol().getLine();
      String name = ctx.ID().getText();
      Type type = (Type) visit(ctx.type());
      Absyn initResult = visit(ctx.initialization());
      Exp init = (initResult != null) ? (Exp) initResult : new ExpList(pos);
      return new VarDecl(pos, type, name, init);
   }  

   //visitFunDecl -Matthew
   @Override
   public Absyn visitFunDecl(gParser.FunDeclContext ctx) {
      int pos = ctx.FUN().getSymbol().getLine();
      String name = ctx.ID().getText();
      Type returnType = (Type) visit(ctx.type());
      DeclList params = (ctx.parameters() != null) ? (DeclList) visit(ctx.parameters()) : new DeclList(pos);
      Stmt body = (Stmt) visit(ctx.statement());
      return new FunDecl(pos, returnType, name, params, body);
   }

   //visitTypedefDecl -MV
   @Override
   public Absyn visitTypedefDecl(gParser.TypedefDeclContext ctx) {
      int pos = ctx.TYPEDEF().getSymbol().getLine();
      Type type = (Type) visit(ctx.type());
      String name = ctx.ID().getText();
      return new Typedef(pos, type, name);
   }

   //visitStructOrUnionDecl -MV
   @Override
   public Absyn visitStructOrUnionDecl(gParser.StructOrUnionDeclContext ctx) {
      int pos = ctx.getStart().getLine();
      String name = ctx.ID(0).getText();
      DeclList fields = new DeclList(pos);
      for (int i = 0; i < ctx.type().size(); i++) {
         Type fieldType = (Type) visit(ctx.type(i));
         String fieldName = ctx.ID(i + 1).getText();
         if (ctx.STRUCT() != null) {
               fields.list.add(new StructMember(pos, fieldType, fieldName));
         } else {
               fields.list.add(new UnionMember(pos, fieldType, fieldName));
         }
      }
      if (ctx.STRUCT() != null) {
         return new StructDecl(pos, name, fields);
      } else {
         return new UnionDecl(pos, name, fields);
      }
   }

   //visitType -MV
   @Override
   public Absyn visitType(gParser.TypeContext ctx) {
      int pos = ctx.getStart().getLine();
      boolean isConst = (ctx.CONST() != null);
      String name = ctx.type_name().getText();
      int pointerCount = ctx.STAR().size();
      DeclList brackets = new DeclList(0);
      if (ctx.brackets_list() != null) {
         brackets = (DeclList) visit(ctx.brackets_list());
      }
      return new Type(pos, isConst, name, pointerCount, brackets);
   }

   //visitEmptyArrayBrackets -MV
   @Override
   public Absyn visitEmptyArrayBrackets(gParser.EmptyArrayBracketsContext ctx) {
      int pos = ctx.getStart().getLine();
      DeclList brackets = new DeclList(pos);
      for (int i = 0; i < ctx.LSQUARE().size(); i++) {
         brackets.list.add(new ArrayType(pos, new EmptyExp(pos)));
      }
      return brackets;
   }

   //visitExprArrayBrackets -MV
   @Override
   public Absyn visitExprArrayBrackets(gParser.ExprArrayBracketsContext ctx) {
      int pos = ctx.getStart().getLine();
      DeclList brackets = new DeclList(pos);
      for (gParser.ExprContext ectx : ctx.expr()) {
         Exp size = (Exp) visit(ectx);
         brackets.list.add(new ArrayType(pos, size));
      }
      return brackets;
   }

   //visitInitialization -DS
   @Override
   public Absyn visitInitialization(gParser.InitializationContext ctx) {
      if (ctx.ASSIGN() == null) {
         return new ExpList(0);
      }
      int pos = ctx.getStart().getLine();
      return visit(ctx.initializer());
   }

   //visitParameters
   @Override
   public Absyn visitParameters(gParser.ParametersContext ctx) {
      int pos = ctx.getStart().getLine();
      DeclList params = new DeclList(pos);
      for (int i = 0; i < ctx.type().size(); i++) {
         Type paramType = (Type) visit(ctx.type(i));
         String paramName = ctx.ID(i).getText();
         params.list.add(new Parameter(pos, paramType, paramName));
      }
      return params;
   }

   //visitInitializer -DS
   @Override
   public Absyn visitInitializer(gParser.InitializerContext ctx) {
      int pos = ctx.getStart().getLine();
      if (ctx.expr() != null) {
         return visit(ctx.expr());
      }
      ExpList list = new ExpList(pos);
      for (gParser.InitializerContext init : ctx.initializer()) {
         list.list.add((Exp) visit(init));
      }
      return list;
   }

   //visitAssignExp -DS
   @Override
   public Absyn visitAssignExp(gParser.AssignExpContext ctx) {
      int pos = ctx.getStart().getLine();
      Exp left = (Exp) visit(ctx.expr());
      Exp right = (Exp) visit(ctx.initializer());
      return new AssignExp(pos, left, right);
   }

   //visitDecLit -Matthew
   @Override
   public Absyn visitDecLit(gParser.DecLitContext ctx) {
      int pos = ctx.getStart().getLine();
      String text = ctx.DECIMAL_LITERAL().getText();
      int value;
      if (text.startsWith("0x") || text.startsWith("0X")) {
         value = Integer.parseInt(text.substring(2), 16);
      } else if (text.startsWith("0") && text.length() > 1) {
         value = Integer.parseInt(text, 8);  // octal
      } else {
         value = Integer.parseInt(text);
      }
      return new DecLit(pos, value);
   }

   //visitParenExp -Matthew
   @Override
   public Absyn visitParenExp(gParser.ParenExpContext ctx) {
      int pos = ctx.getStart().getLine();
      return visit(ctx.expr());
   }

   //visitFunExp -Guido
   @Override
   public Absyn visitFunExp(gParser.FunExpContext ctx) {
      int pos = ctx.getStart().getLine();
      Exp name = (Exp) visit(ctx.expr(0));
      ExpList args = new ExpList(pos);
      for (int i = 1; i < ctx.expr().size(); i++) {
         args.list.add((Exp) visit(ctx.expr(i)));
      }
      return new FunExp(pos, name, args);
   }

   //visitUnaryExp
   @Override
   public Absyn visitUnaryExp(gParser.UnaryExpContext ctx) {
      int pos = ctx.getStart().getLine();
      String op = ctx.unary_operator().getText();
      Exp operand = (Exp) visit(ctx.expr());
      return new UnaryExp(pos, op, operand);
   }

   //visitID -Matthew
   @Override
   public Absyn visitID(gParser.IDContext ctx) {
      int pos = ctx.getStart().getLine();
      String name = ctx.ID().getText();
      return new ID(pos, name);
   }

   //visitBinOp -Matthew
   @Override
   public Absyn visitBinOp(gParser.BinOpContext ctx) {
      int pos = ctx.op.getLine();
      Exp left = (Exp) visit(ctx.expr(0));
      Exp right = (Exp) visit(ctx.expr(1));
      String operator = ctx.op.getText();
      return new BinOp(pos, left, operator, right);
   }

   //visitArrayExp -Matthew
   @Override
   public Absyn visitArrayExp(gParser.ArrayExpContext ctx) {
      int pos = ctx.getStart().getLine();
      Exp array = (Exp) visit(ctx.expr(0));
      ExpList args = new ExpList(pos);
      for (int i = 1; i < ctx.expr().size(); i++) {
         args.list.add((Exp) visit(ctx.expr(i)));
      }
      return new ArrayExp(pos, array, args);
   }

   //visitStrLit -Guido
   @Override
   public Absyn visitStrLit(gParser.StrLitContext ctx) {
      int pos = ctx.getStart().getLine();
      String value = ctx.STRING_LITERAL().getText();
      return new StrLit(pos, value);
   }

}