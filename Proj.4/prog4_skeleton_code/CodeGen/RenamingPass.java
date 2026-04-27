
package CodeGen;

import java.util.HashMap;
import java.util.Stack;

import Typecheck.Pass;

public class RenamingPass implements Pass.Visitor<Void> {

    // 🔥 Scope stack (like Project 3)
    private Stack<HashMap<String, String>> scopes = new Stack<>();

    private int uniqueCounter = 0;

    public RenamingPass() {
        beginScope(); // global scope
    }

    private void beginScope() {
        scopes.push(new HashMap<>());
    }

    private void endScope() {
        scopes.pop();
    }

    private void put(String name, String unique) {
        scopes.peek().put(name, unique);
    }

    private String lookup(String name) {
        for (int i = scopes.size() - 1; i >= 0; i--) {
            if (scopes.get(i).containsKey(name)) {
                return scopes.get(i).get(name);
            }
        }
        return null;
    }

    private String makeUnique(String base) {
        return base + "_" + (uniqueCounter++);
    }

    // =============================
    // 🔥 VARIABLE DECLARATION
    // =============================
    @Override
    public Void visitVarDecl(VarDecl node) {
        String unique = makeUnique(node.name);

        put(node.name, unique);

        // attach renamed variable to AST
        node.uniqueName = unique;

        if (node.init != null) {
            node.init.accept(this);
        }

        return null;
    }

    // =============================
    // 🔥 VARIABLE USAGE
    // =============================
    @Override
    public Void visitVarExpr(VarExpr node) {
        String unique = lookup(node.name);

        if (unique == null) {
            throw new RuntimeException("Undefined variable: " + node.name);
        }

        node.uniqueName = unique;
        return null;
    }

    // =============================
    // 🔥 BLOCK (SCOPE)
    // =============================
    @Override
    public Void visitBlock(Block node) {
        beginScope();

        for (Stmt stmt : node.statements) {
            stmt.accept(this);
        }

        endScope();
        return null;
    }

    // =============================
    // 🔥 FUNCTION (VERY IMPORTANT)
    // =============================
    @Override
    public Void visitFunction(Function node) {
        beginScope();

        // parameters
        for (Param p : node.params) {
            String unique = makeUnique(p.name);
            put(p.name, unique);
            p.uniqueName = unique;
        }

        node.body.accept(this);

        endScope();
        return null;
    }

    // =============================
    // 🔥 DEFAULT FALLBACKS
    // =============================
    @Override
    public Void visitAssign(Assign node) {
        node.target.accept(this);
        node.value.accept(this);
        return null;
    }

    @Override
    public Void visitOp(Op node) {
        node.left.accept(this);
        node.right.accept(this);
        return null;
    }

    @Override
    public Void visitCall(Call node) {
        for (Expr arg : node.args) {
            arg.accept(this);
        }
        return null;
    }
}
