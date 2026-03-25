package Typecheck.Pass;
import Absyn.*;
import Typecheck.SymbolTable.*;

public class ScopePass<T> extends Pass<T> {

   protected Scope currentscope;
	protected T defaultReturn = null;

    // Hint: Save scope → switch to node.scope → visit children → restore scope.

   public ScopePass(Scope s) {
      this.currentscope = s;
   }

   /*
   Each of these operate the same way. Here is the general way they work:
   1. Save the current scope we are in. We need to remember this so we can come back to it later.
   2. Switch into the new scope. 'CreateScopePass.java' already attached an empty scope object to this node. 
   	  We're telling it to do everything in the new, child, scope.
   3. We visit all the child of the current node. Since 'currentscope' is now pointing at the function's scope,
      any lookups or registrations happen in this scope, not parent's.
   4. After we finish, go back the the previous scope.
    */

   @Override
   public T visitFunDecl(FunDecl node) {
	Scope saved = currentscope;
	currentscope = node.scope;
	super.visitFunDecl(node);
	currentscope = saved;
	return defaultReturn;
   }

   @Override
	public T visitStructDecl(StructDecl node) {
		Scope saved = currentscope;
		currentscope = node.scope;
		super.visitStructDecl(node);
		currentscope = saved;
		return defaultReturn;
	}

	@Override
	public T visitUnionDecl(UnionDecl node) {
		Scope saved = currentscope;
		currentscope = node.scope;
		super.visitUnionDecl(node);
		currentscope = saved;
		return defaultReturn;
	}

	@Override
	public T visitIfStmt(IfStmt node) {
		Scope saved = currentscope;
		currentscope = node.scope;
		super.visitIfStmt(node);
		currentscope = saved;
		return defaultReturn;
	}

   @Override
	public T visitWhileStmt(WhileStmt node) {
		Scope saved = currentscope;
		currentscope = node.scope;
		super.visitWhileStmt(node);
		currentscope = saved;
		return defaultReturn;
	}

}
