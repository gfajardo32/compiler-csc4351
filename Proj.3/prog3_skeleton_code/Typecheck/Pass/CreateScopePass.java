package Typecheck.Pass;
import Typecheck.SymbolTable.*;
import Typecheck.TypeCheckException;
import Absyn.*;

// Creates empty 'Scope' object and attaches them to AST nodes that introduce a new scope.
public class CreateScopePass extends Pass<Void> {

   /* CORE PATTERN
         1. save current scope
         2. create new child scope
         3. set current scope = new scope
         4. visit children
         5. attach scope to node
         6. restore saved scope
    */

   protected Scope currentscope;
   public Scope globalscope;

   public CreateScopePass() {
      this.globalscope = new Scope();
      this.currentscope = globalscope;
   }

// Hint: Functions introduce a new nested scope.
// 1. Create a new Scope whose parent is the current scope.
// 2. Temporarily switch currentscope to this new scope.
// 3. Visit the function type, parameters, and body.
// 4. Store the resulting scope in node.scope.
// 5. Restore the previous scope.
   @Override
   public Void visitFunDecl(FunDecl node) {
      // 1. Create a new Scope whose parent is the current scope.
      Scope savedScope = this.currentscope;

      // 2. Temporarily switch currentscope to this new scope.
      this.currentscope = new Scope(savedScope);
      
      // 3. Visit the function type, parameters, and body.
      node.type.accept(this);
      for (Decl param : node.params.list) {
         param.accept(this);
      }
      node.body.accept(this);

      // 4. Store the resulting scope in node.scope.
      node.scope = this.currentscope;

      // 5. Restore the previous scope.
      this.currentscope = savedScope;
      
      return null;
   }
   
// Hint: Struct bodies are evaluated inside their own scope.
// 1. Create a new Scope whose parent is the current scope.
// 2. Switch currentscope to this new scope.
// 3. Visit the struct body.
// 4. Store this scope in node.scope.
// 5. Restore the previous scope.
   @Override
	public Void visitStructDecl(StructDecl node) {
      // 1. Create a new Scope whose parent is the current scope.
      Scope savedScope = this.currentscope;

      // 2. Switch currentscope to this new scope.
      this.currentscope = new Scope(savedScope);

      // 3. Visit the struct body.
      node.body.accept(this);

      // 4. Store this scope in node.scope.
      node.scope = this.currentscope;

      // 5. Restore the previous scope.
      this.currentscope = savedScope;

      return null;
	}

// Hint: Union bodies behave like structs for scoping.
// 1. Create a new Scope whose parent is the current scope.
// 2. Switch currentscope to the new scope.
// 3. Visit the union body.
// 4. Store this scope in node.scope.
// 5. Restore the previous scope.
	@Override
	public Void visitUnionDecl(UnionDecl node) {
      // 1. Create a new Scope whose parent is the current scope.
      Scope savedScope = this.currentscope;

      // 2. Switch currentscope to the new scope.
      this.currentscope = new Scope(savedScope);

      // 3. Visit the union body.
      node.body.accept(this);

      // 4. Store this scope in node.scope.
      node.scope = this.currentscope;

      // 5. Restore the previous scope.
      this.currentscope = savedScope;

      return null;
   }

// Hint: If statements execute inside a fresh scope.
// 1. Create a new Scope whose parent is the current scope.
// 2. Switch currentscope to this new scope.
// 3. Visit the condition and both branches.
// 4. Save this scope in node.scope.
// 5. Restore the previous scope.
	@Override
	public Void visitIfStmt(IfStmt node) {
      // 1. Create a new Scope whose parent is the current scope.
      Scope savedScope = this.currentscope;

      // 2. Switch currentscope to this new scope.
      this.currentscope = new Scope(savedScope);

      // 3. Visit the condition and both branches.
      node.expression.accept(this);
      node.if_statement.accept(this);
      if (node.else_statement != null) {
         node.else_statement.accept(this);
      }

      // 4. Save this scope in node.scope.
      node.scope = this.currentscope;

      // 5. Restore the previous scope.
      this.currentscope = savedScope;

      return null;
	}

// Hint: Loops also introduce a nested scope.
// 1. Create a new Scope whose parent is the current scope.
// 2. Switch currentscope to the new scope.
// 3. Visit the condition and loop body.
// 4. Store the scope in node.scope.
// 5. Restore the previous scope.
   @Override
	public Void visitWhileStmt(WhileStmt node) {
      // 1. Create a new Scope whose parent is the current scope.
      Scope savedScope = this.currentscope;

      // 2. Switch currentscope to this new scope.
      this.currentscope = new Scope(savedScope);

      // 3. Visit the condition and loop body.
      node.expression.accept(this);
      node.statement.accept(this);

      // 4. Save this scope in node.scope.
      node.scope = this.currentscope;

      // 5. Restore the previous scope.
      this.currentscope = savedScope;

      return null;
	}

}
