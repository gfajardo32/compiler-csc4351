package Typecheck.Pass;
import Typecheck.Types.*;
import Typecheck.Types.Type;
import Typecheck.SymbolTable.*;
import Typecheck.TypeCheckException;
import Absyn.*;
import java.util.ArrayList;
 
// This pass implements the type rules.
// Some of the logic has been implemented for you in the Types.
// Check out the "canAccept" functions.
public class JudgementsPass extends ScopePass<Type> {
   public JudgementsPass(Scope s) {
      super(s);
   }
 
   // Helpers: expression type inference
   // Person 4 please add BinOp, UnaryExp, FunExp, AssignExp here.
 
   // A number literal → INT
   @Override
   public Type visitDecLit(DecLit node) {
      return new INT();
   }
 
   // A string literal → STRING
   @Override
   public Type visitStrLit(StrLit node) {
      return new STRING();
   }
 
   // A variable reference → look up its declared type in scope
   @Override
   public Type visitID(ID node) {
      if (currentscope.hasVar(node.value)) {
         return currentscope.getVar(node.value).type;
      }
      // Could be a function name used as an expression (Person 4 territory),
      // so fall through gracefully rather than crashing here.
      return null;
   }
 
   // A list literal like {1, 2, 3} or {{1,2},{1,2}} → LIST of element types
   @Override
   public Type visitExpList(ExpList node) {
      ArrayList<Type> types = new ArrayList<>();
      for (Exp e : node.list) {
         types.add(visit(e));
      }
      return new LIST(types);
   }
 

   // Person 3: Rules 1-7 and 12 — Variable Declarations

   @Override
   public Type visitVarDecl(VarDecl node) {
 
      Type declaredType = node.type.typeAnnotation;
 
      // Rule 12
      if (declaredType instanceof ALIAS) {
         throw new TypeCheckException(
            "Undefined type '" + ((ALIAS) declaredType).name +
            "' used in declaration of '" + node.name + "'"
         );
      }
 
      // Rules 1-7
      if (!(node.init instanceof EmptyExp)) {
         Type initType = visit(node.init);
         if (initType != null && !declaredType.canAccept(initType)) {
            throw new TypeCheckException(
               "Type mismatch in declaration of '" + node.name +
               "': cannot assign " + initType + " to " + declaredType
            );
         }
      }
 
      return null;
   }
 
   // Rule 13 
 
   @Override
   public Type visitIfStmt(IfStmt node) {
      Scope saved = currentscope;
      currentscope = node.scope;
 
      // Rule 13: condition must be a number.
      Type condType = visit(node.expression);
      if (condType != null && !(condType instanceof INT)) {
         throw new TypeCheckException(
            "Condition of 'if' statement must be a number, got: " + condType
         );
      }
 
      visit(node.if_statement);
      if (node.else_statement != null) {
         visit(node.else_statement);
      }
 
      currentscope = saved;
      return null;
   }
 
   @Override
   public Type visitWhileStmt(WhileStmt node) {
      Scope saved = currentscope;
      currentscope = node.scope;
 
      // Rule 13: condition must be a number
      Type condType = visit(node.expression);
      if (condType != null && !(condType instanceof INT)) {
         throw new TypeCheckException(
            "Condition of 'while' statement must be a number, got: " + condType
         );
      }
 
      visit(node.statement);
 
      currentscope = saved;
      return null;
   }
 
   // Person 4 stubs — fill these in:
   //   visitBinOp      → Rule 8  (math ops require numbers)
   //   visitFunExp     → Rule 9  (function call types match params)
   //   visitReturnStmt → Rule 10 (return type matches function)
   //   visitUnaryExp   → Rule 14 (*, & special pointer handling)
   //   visitAssignExp  → (general assignment type check)

}

// Rule 10

@Override
public Type visitFunExp(FunExp node) {

    // Lookup function
    if (!currentscope.hasFun(node.name)) {
        throw new TypeCheckException("Undefined function: " + node.name);
    }

    FunSymbol fun = currentscope.getFun(node.name);

    LIST paramTypes = fun.params;
    ArrayList<Type> expected = (paramTypes != null && paramTypes.list != null)
        ? paramTypes.list
        : new ArrayList<>();

    // Get argument types
    ArrayList<Type> actual = new ArrayList<>();
    if (node.args != null && node.args.list != null) {
        for (Exp e : node.args.list) {
            actual.add(visit(e));
        }
    }

    // Check argument count
    if (expected.size() != actual.size()) {
        throw new TypeCheckException(
            "Function '" + node.name + "' expected " + expected.size() +
            " args but got " + actual.size()
        );
    }

    // Check each parameter
    for (int i = 0; i < expected.size(); i++) {
        if (!expected.get(i).canAccept(actual.get(i))) {
            throw new TypeCheckException(
                "Function '" + node.name + "' argument " + (i + 1) +
                " expected " + expected.get(i) +
                " but got " + actual.get(i)
            );
        }
    }

    return fun.returnType;
}

