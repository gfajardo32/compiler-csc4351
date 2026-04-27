
package CodeGen;

import java.util.HashMap;
import java.util.Stack;
import Typecheck.Pass;

public class RenamingPass implements Pass.Visitor<Void> {

    private Stack<HashMap<String, String>> scopes = new Stack<>();
    private int counter = 0;

    public RenamingPass() {
        beginScope();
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
        return base + "_" + (counter++);
    }

    // 🔥 VARIABLE DECLARATION
    @Override
    public Void visit(VarDecl d) {
        String unique = makeUnique(d.name);

        put(d.name, unique);
        d.uniqueName = unique;

        if (d.init != null)
            d.init.accept(this);

        return null;
    }

    // 🔥 VARIABLE USAGE
    @Override
    public Void visit(VarExp e) {
        String unique = lookup(e.name);

        if (unique == null)
            throw new RuntimeException("Undefined variable: " + e.name);

        e.uniqueName = unique;
        return null;
    }

    // 🔥 BLOCK
    @Override
    public Void visit(Block b) {
        beginScope();

        for (Stmt s : b.statements)
            s.accept(this);

        endScope();
        return null;
    }

    // 🔥 FUNCTION
    @Override
    public Void visit(Function f) {
        beginScope();

        for (Param p : f.params) {
            String unique = makeUnique(p.name);
            put(p.name, unique);
            p.uniqueName = unique;
        }

        f.body.accept(this);

        endScope();
        return null;
    }

    // 🔥 ASSIGN
    @Override
    public Void visit(Assign a) {
        a.target.accept(this);
        a.value.accept(this);
        return null;
    }

    // 🔥 BINARY OP (NOT "Op")
    @Override
    public Void visit(BinOp b) {
        b.left.accept(this);
        b.right.accept(this);
        return null;
    }

    // 🔥 FUNCTION CALL (NOT "Call")
    @Override
    public Void visit(FunExp f) {
        for (Expr arg : f.args)
            arg.accept(this);
        return null;
    }
}
