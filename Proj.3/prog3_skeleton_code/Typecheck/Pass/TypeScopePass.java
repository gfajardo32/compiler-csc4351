package Typecheck.Pass;
import Typecheck.Types.*;
import Typecheck.SymbolTable.*;
import java.util.ArrayList;

/**
 * Registers user defined types (structs, unions, typedefs) into
 * the symbol table before type checking begins. This allows users to extend the
 * built-in types (int, string, void) with their own custom types, and allows
 * types to be used before they are defined in the file - unlike C.
 *
 * structs - LIST type
 * unions - OR type
 * typedefs - alias for existing type
 */
public class TypeScopePass extends ScopePass<Void> {

   public TypeScopePass(Scope s) {
      super(s);
   }
// Hint: Structs define a new type from their member types.
// 1. Visit the body so member types are fully resolved.
// 2. Collect each member's typeAnnotation.
// 3. Build a LIST type from them.
// 4. Register the struct name in the current scope.
   @Override
	public Void visitStructDecl(Absyn.StructDecl node) {
      super.visitStructDecl(node);

      ArrayList<Type> memberTypes = new ArrayList<>();
      
      for (Absyn.Decl member : node.body.list) {
         if (member instanceof Absyn.StructMember) {
            Absyn.StructMember structMember = (Absyn.StructMember) member;
            Type annotationType = structMember.type.typeAnnotation;
            if (annotationType == null) {
               throw new Typecheck.TypeCheckException(
                  "Struct member '" + structMember.name + "' in struct '" + node.name + 
                  "' has unresolved type annotation"
               );
            }
            memberTypes.add(annotationType);
         }
      }

      LIST listType = new LIST(memberTypes);

      currentscope.addType(node.name, new TypeSymbol(node.name, listType));

      return null;
   }

// Hint: Unions define a type that can be any of their member types.
// 1. Visit the body so member types are resolved.
// 2. Collect each member's typeAnnotation.
// 3. Build an OR type from them.
// 4. Register the union name in the current scope.
   @Override
	public Void visitUnionDecl(Absyn.UnionDecl node) {
      super.visitUnionDecl(node);

      ArrayList<Type> memberTypes = new ArrayList<>();

      for (Absyn.Decl member : node.body.list) {
         if (member instanceof Absyn.Parameter) {
            memberTypes.add(((Absyn.Parameter) member).type.typeAnnotation);
         }
      }

      OR orType = new OR(memberTypes);

      currentscope.addType(node.name, new TypeSymbol(node.name, orType));

      return null;
   }

// Hint: Typedef introduces a new name for an existing type.
// Visit the type first, then register the alias in the current scope.
   @Override
	public Void visitTypedef(Absyn.Typedef node) {
      super.visitTypedef(node);

      currentscope.addType(node.name, new TypeSymbol(node.name, node.type.typeAnnotation));

      return null;
	}

// Hint: Replace ALIAS types with their real definition.
// Remember that Types can be nested (IE ARRAY(ARRAY(ARRAY(...))) )
// Traverse the whole type to search for Aliases. Once an alias is found,
// look up the type of the alias in the symbol table.
    // This is a function I found helpful to implement. If you have a solution
    // in mind that does not include a helper function, then feel free to ignore
   private void resolveAlias(Type type) {
      if (type instanceof ARRAY) {
        ARRAY arr = (ARRAY) type;
        if (arr.type instanceof ALIAS) {
            TypeSymbol sym = currentscope.getType(((ALIAS) arr.type).name);
            arr.type = sym.type;
        } else {
            resolveAlias(arr.type);
        }
      } else if (type instanceof LIST) {
         LIST list = (LIST) type;
         for (int i = 0; i < list.typelist.size(); i++) {
            Type member = list.typelist.get(i);
            if (member instanceof ALIAS) {
               TypeSymbol sym = currentscope.getType(((ALIAS) member).name);
               list.typelist.set(i, sym.type);
            } else {
               resolveAlias(member);
            }
         }
      } else if (type instanceof OR) {
         OR or = (OR) type;
         for (int i = 0; i < or.options.size(); i++) {
            Type member = or.options.get(i);
            if (member instanceof ALIAS) {
               TypeSymbol sym = currentscope.getType(((ALIAS) member).name);
               or.options.set(i, sym.type);
            } else {
               resolveAlias(member);
            }
         }
      }
   }

// Hint: Visit the brackets and resolve the alias to a type (if the typeAnnotation contains ALIAS)
   @Override
   public Void visitType(Absyn.Type node) {
      super.visitType(node);

      if (node.typeAnnotation instanceof ALIAS) {
         ALIAS alias = (ALIAS) node.typeAnnotation;
         TypeSymbol sym = currentscope.getType(alias.name);
         node.typeAnnotation = sym.type;
      } else {
         resolveAlias(node.typeAnnotation);
      }

      return null;
   }

}
