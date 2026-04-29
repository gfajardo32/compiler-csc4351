package CodeGen;

import Absyn.VarDecl;
import Absyn.ID;
import Absyn.CompStmt;
import Absyn.FunDecl;
import Absyn.Parameter;
import Absyn.AssignExp;
import Absyn.FunExp;
import Absyn.Decl;
import Absyn.Stmt;
import Absyn.Exp;
import java.util.HashMap;
import java.util.Stack;
import Typecheck.Pass.Pass;

public class RenamingPass extends Pass<Void> {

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

    // visitVarDecl: d.name, d.uniqueName, d.init
    @Override
    public Void visitVarDecl(VarDecl d) {
        String unique = makeUnique(d.name);
        put(d.name, unique);
        d.uniqueName = unique;

        if (d.init != null)
            d.init.accept(this);

        return null;
    }

    // visitID: e.value, e.uniqueName
    @Override
    public Void visitID(ID e) {
        String unique = lookup(e.value);

        if (unique != null)
            e.uniqueName = unique;

        return null;
    }

    // visitCompStmt: b.decl_list, b.stmt_list
    @Override
    public Void visitCompStmt(CompStmt b) {
        beginScope();

        if (b.decl_list != null)
            for (Decl d : b.decl_list.list)
                d.accept(this);

        if (b.stmt_list != null)
            for (Stmt s : b.stmt_list.list)
                s.accept(this);

        endScope();
        return null;
    }

    // visitFunDecl: f.params, f.body
    @Override
    public Void visitFunDecl(FunDecl f) {
        beginScope();

        for (Decl d : f.params.list) {
            if (d instanceof Parameter) {
                Parameter p = (Parameter) d;
                String unique = makeUnique(p.name);
                put(p.name, unique);
                p.uniqueName = unique;
            }
        }

        f.body.accept(this);

        endScope();
        return null;
    }

    // visitAssignExp: a.left, a.right
    @Override
    public Void visitAssignExp(AssignExp a) {
        a.left.accept(this);
        a.right.accept(this);
        return null;
    }

    // visitBinOp: b.left, b.right
    @Override
    public Void visitBinOp(Absyn.BinOp b) {
        b.left.accept(this);
        b.right.accept(this);
        return null;
    }

    // visitFunExp: f.params.list
    @Override
    public Void visitFunExp(FunExp f) {
        for (Exp arg : f.params.list)
            arg.accept(this);
        return null;
    }
}
