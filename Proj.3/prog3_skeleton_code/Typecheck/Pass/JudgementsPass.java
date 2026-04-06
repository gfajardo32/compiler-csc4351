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

   // Rule 8: Math operations only accept numbers
   @Override
   public Type visitBinOp(BinOp node) {
      Type leftType = node.left != null ? visit(node.left) : null;
      Type rightType = node.right != null ? visit(node.right) : null;
      
      if (leftType != null && !(leftType instanceof INT)) {
         throw new TypeCheckException(
            "Left operand of binary operation must be a number, got: " + leftType
         );
      }
      if (rightType != null && !(rightType instanceof INT)) {
         throw new TypeCheckException(
            "Right operand of binary operation must be a number, got: " + rightType
         );
      }
      
      return new INT();
   }
 
   // Rule 14: Unary operators (* dereference, & address-of)
   @Override
   public Type visitUnaryExp(UnaryExp node) {
      Type expType = node.exp != null ? visit(node.exp) : null;
      
      if ("*".equals(node.prefix)) {
         // Dereference: requires POINTER type, returns dereferenced type
         if (expType != null && !(expType instanceof POINTER)) {
            throw new TypeCheckException(
               "Cannot dereference non-pointer type: " + expType
            );
         }
         if (expType instanceof POINTER) {
            return ((POINTER) expType).type;
         }
         return null;
      } else if ("&".equals(node.prefix)) {
         // Address-of: returns POINTER to the expression type
         if (expType != null) {
            return new POINTER(expType);
         }
         return null;
      }
      
      return expType;
   }
 
   // Person 4 stubs — fill these in:
   //   visitFunExp     → Rule 9  (function call types match params)
   //   visitReturnStmt → Rule 10 (return type matches function)
   //   visitAssignExp  → (general assignment type check)

}

