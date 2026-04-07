package Typecheck.Pass;
import Typecheck.Types.*;
import Typecheck.Types.Type;
import Typecheck.SymbolTable.*;
import Typecheck.SymbolTable.Scope;
import Typecheck.TypeCheckException;
import Absyn.*;

import java.util.ArrayList;
 
// This pass implements the type rules.
// Some of the logic has been implemented for you in the Types.
// Check out the "canAccept" functions.
public class JudgementsPass extends ScopePass<Type> {
   private Type currentReturnType; // Track return type for the current function
   
   public JudgementsPass(Typecheck.SymbolTable.Scope s) {
      super(s);
      this.currentReturnType = null;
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
 
   // Helper: Validate that a nested array initializer has consistent dimensions
   // For example, {{1,2},{1,2}} is valid for int[][], but {{1,2,3},{1,2}} is not
   private void validateArrayDimensions(Type declaredType, Exp initExpr, String varName) {
      if (!(declaredType instanceof ARRAY)) {
         return; // Not an array, no validation needed
      }
      
      ARRAY arrayType = (ARRAY) declaredType;
      
      // If the initializer is an ExpList, validate it
      if (initExpr instanceof ExpList) {
         ExpList list = (ExpList) initExpr;
         
         // If the element type is also an ARRAY, we need to check dimension consistency
         if (arrayType.type instanceof ARRAY) {
            // Check that all elements are ExpLists with the same length
            Integer expectedLength = null;
            
            for (int i = 0; i < list.list.size(); i++) {
               Exp element = list.list.get(i);
               
               if (!(element instanceof ExpList)) {
                  throw new TypeCheckException(
                     "Array element " + (i + 1) + " in declaration of '" + varName +
                     "' is not a list (expected nested array)"
                  );
               }
               
               ExpList nestedList = (ExpList) element;
               
               // Check length consistency
               if (expectedLength == null) {
                  expectedLength = nestedList.list.size();
               } else if (nestedList.list.size() != expectedLength) {
                  throw new TypeCheckException(
                     "Array initializer for '" + varName + "' cannot match array type " + 
                     declaredType + ": initializer cannot be instantiated with consistent dimensions " +
                     "(found sublists of length " + expectedLength + " and " + nestedList.list.size() + ")"
                  );
               }
               
               // Recursively validate nested dimensions
               validateArrayDimensions(arrayType.type, nestedList, varName);
            }
         }
      }
   }

   // Helper: Validate struct field initialization
   // When a struct is initialized with a list, each element must match the corresponding field type
   private void validateStructInit(Type declaredType, Exp initExpr, String varName) {
      if (!(declaredType instanceof LIST)) {
         return; // Not a struct type
      }
      
      LIST structType = (LIST) declaredType;
      
      if (!(initExpr instanceof ExpList)) {
         return; // Not initializing with a list, no validation needed
      }
      
      ExpList initList = (ExpList) initExpr;
      
      // Check field count matches
      if (initList.list.size() != structType.typelist.size()) {
         throw new TypeCheckException(
            "Struct initializer for '" + varName + "' has " + initList.list.size() +
            " elements but struct has " + structType.typelist.size() + " fields"
         );
      }
      
      // Check each field type matches
      for (int i = 0; i < initList.list.size(); i++) {
         Type elementType = visit(initList.list.get(i));
         Type expectedType = structType.typelist.get(i);
         
         if (elementType != null && !expectedType.canAccept(elementType)) {
            throw new TypeCheckException(
               "Struct field " + (i + 1) + " in '" + varName + "' " +
               "expected type " + expectedType + " but got " + elementType
            );
         }
      }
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
         
         // Rule 4: Validate struct field initialization
         validateStructInit(declaredType, node.init, node.name);
         
         // Rule 7: Validate array dimension consistency
         validateArrayDimensions(declaredType, node.init, node.name);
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
   
   // Rule 10: Function declarations and return statement type checking
   @Override
   public Type visitFunDecl(FunDecl node) {
      // Save the current return type (for nested functions)
      Type savedReturnType = currentReturnType;
      
      // Set the return type for this function
      currentReturnType = node.type.typeAnnotation;
      
      // Call parent to handle scope switching and visiting children
      super.visitFunDecl(node);
      
      // Restore the previous return type
      currentReturnType = savedReturnType;
      
      return null;
   }
   
   // Rule 10: Check return statements match function return type
   @Override
   public Type visitReturnStmt(ReturnStmt node) {
      // Void functions cannot have return statements
      if (currentReturnType instanceof VOID) {
         throw new TypeCheckException(
            "Function with void return type cannot have return statement"
         );
      }
      
      // Check return expression type matches function return type
      if (node.expression instanceof EmptyExp) {
         // Empty return (return with no value)
         if (!(currentReturnType instanceof VOID)) {
            throw new TypeCheckException(
               "Function must return a value of type " + currentReturnType
            );
         }
      } else {
         Type retType = visit(node.expression);
         if (retType != null && !currentReturnType.canAccept(retType)) {
            throw new TypeCheckException(
               "Return type mismatch: expected " + currentReturnType +
               " but got " + retType
            );
         }
      }
      
      return null;
   }
   // Rule 10

@Override
public Type visitFunExp(FunExp node) {
    // Extract function name from the name Exp (should be ID)
    String funName = null;
    if (node.name instanceof ID) {
        funName = ((ID) node.name).value;
    } else {
        throw new TypeCheckException("Invalid function name expression");
    }

    // Lookup function
    if (!currentscope.hasFun(funName)) {
        throw new TypeCheckException("Undefined function: " + funName);
    }

    FunSymbol fun = currentscope.getFun(funName);

    LIST paramTypes = fun.params;
    ArrayList<Type> expected = (paramTypes != null && paramTypes.typelist != null)
        ? paramTypes.typelist
        : new ArrayList<>();

    // Get argument types from params (not args)
    ArrayList<Type> actual = new ArrayList<>();
    if (node.params != null && node.params.list != null) {
        for (Exp e : node.params.list) {
            actual.add(visit(e));
        }
    }

    // Check argument count
    if (expected.size() != actual.size()) {
        throw new TypeCheckException(
            "Function '" + funName + "' expected " + expected.size() +
            " args but got " + actual.size()
        );
    }

    // Check each parameter
    for (int i = 0; i < expected.size(); i++) {
        if (!expected.get(i).canAccept(actual.get(i))) {
            throw new TypeCheckException(
                "Function '" + funName + "' argument " + (i + 1) +
                " expected " + expected.get(i) +
                " but got " + actual.get(i)
            );
        }
    }

    return fun.returnType;
}
   //   visitAssignExp  → (general assignment type check)

}

