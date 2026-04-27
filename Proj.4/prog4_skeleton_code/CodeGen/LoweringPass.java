package CodeGen;

import Absyn.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Deque;
import java.util.ArrayDeque;

// LoweringPass - Person 3
public class LoweringPass {

    private Program program;
    private Function currentFunction;

    // renamedVars: Person 1
    private Map<String, String> renamedVars;

    // breakStack: current loop's end label for BreakStmt
    private Deque<String> breakStack = new ArrayDeque<>();

    public LoweringPass(Program program, Map<String, String> renamedVars) {
        this.program = program;
        this.renamedVars = renamedVars;
    }

    public void setCurrentFunction(Function f) {
        this.currentFunction = f;
    }

    // lowerExpr: Person 2
    private IRExpr lowerExpr(Exp e) {
    if (e instanceof DecLit) {
        return new Literal(((DecLit) e).value, Type.INT);
    }

    if (e instanceof StrLit) {
        return new Literal(((StrLit) e).value, Type.STRING);
    }

    if (e instanceof ID) {
        String uniqueName = getUniqueName(((ID) e).value);
        // In GOTO IR, everything is treated as an int or pointer (int*)
        return new Var(uniqueName, Type.INT);
    }

    if (e instanceof Absyn.BinOp) {
        Absyn.BinOp opNode = (Absyn.BinOp) e;
        return new BinOp(opNode.oper, lowerExpr(opNode.left), lowerExpr(opNode.right), Type.INT);
    }

    if (e instanceof UnaryExp) {
        UnaryExp unNode = (UnaryExp) e;
        return new UnaryOp(unNode.op, lowerExpr(unNode.right), Type.INT);
    }

    if (e instanceof ArrayExp) {
        return lowerArrayLoad((ArrayExp) e);
    }

    if (e instanceof FunExp) {
        FunExp call = (FunExp) e;
        String funcName = getFunctionName(call.name);
        
        // Handle Builtins (Person 4 logic integration)
        if (funcName.equals("printf")) {
            String format = ((StrLit) call.params.list.get(0)).value;
            List<IRExpr> args = new ArrayList<>();
            for (int i = 1; i < call.params.list.size(); i++) {
                args.add(lowerExpr(call.params.list.get(i)));
            }
            emit(new Printf(format, args));
            return new Literal(0, Type.INT);
        }
        
        // Person 4: Input builtin
        if (funcName.equals("input")) {
            String name = ((ID) call.params.list.get(0)).value;
            Var target = new Var(getUniqueName(name), Type.INT);
            emit(new Input(target));
            return new Literal(0, Type.INT);
        }

        // Standard Function Call (Parameters are globals, so no args needed in IR)
        return new Call(funcName, Type.INT);
    }

        return new Literal(0, Type.INT);
    }

    // getUniqueName: renamedVars, originalName
    private String getUniqueName(String originalName) {
        return renamedVars.getOrDefault(originalName, originalName);
    }

    // getFunctionName: Exp name
    private String getFunctionName(Exp name) {
        if (name instanceof ID) {
            return ((ID) name).value;
        }
        if (name instanceof StrLit) {
            return ((StrLit) name).value;
        }
        throw new IllegalArgumentException("Unsupported function name expression: " + name.getClass().getSimpleName());
    }

    // emit: currentFunction.instr, instr
    private void emit(GOTO instr) {
        currentFunction.instr.add(instr);
    }

    // getSizeVar: uniqueName + "_size"
    private Var getSizeVar(String uniqueName) {
        return new Var(uniqueName + "_size", Type.INT);
    }

    // lowerStmt: ExprStmt, ReturnStmt, CompStmt, IfStmt, WhileStmt, BreakStmt
    public void lowerStmt(Stmt s) {
        if (s instanceof ExprStmt) {
            lowerExprStmt((ExprStmt) s);
        } else if (s instanceof Absyn.ReturnStmt) {
            lowerReturn((Absyn.ReturnStmt) s);
        } else if (s instanceof CompStmt) {
            lowerCompStmt((CompStmt) s);
        } else if (s instanceof Absyn.IfStmt) {
            lowerIf((Absyn.IfStmt) s);
        } else if (s instanceof WhileStmt) {
            lowerWhile((WhileStmt) s);
        } else if (s instanceof BreakStmt) {
            lowerBreak();
        }
    }

    // lowerCompStmt: s.stmt_list
    private void lowerCompStmt(CompStmt s) {
        if (s.stmt_list != null) {
            for (Stmt stmt : s.stmt_list.stmts) {
                lowerStmt(stmt);
            }
        }
    }

    // lowerExprStmt: s.expression, AssignExp
    private void lowerExprStmt(ExprStmt s) {
        if (s.expression instanceof AssignExp) {
            lowerAssign((AssignExp) s.expression);
        }
    }

    // lowerAssign: e.left, e.right, ID, ArrayExp
    private void lowerAssign(AssignExp e) {
        IRExpr value = lowerExpr(e.right);

        if (e.left instanceof ID) {
            ID id = (ID) e.left;
            String uniqueName = getUniqueName(id.value);
            Var target = new Var(uniqueName, Type.INT);
            emit(new Assign(target, value));

        } else if (e.left instanceof ArrayExp) {
            lowerArrayStore((ArrayExp) e.left, value);
        }
    }

    // lowerArrayStore: arrayExp.name, arrayExp.index_list, value, sizeVar
    // if index >= arr_size: resize then store
    // if index <  arr_size: store directly
    private void lowerArrayStore(ArrayExp arrayExp, IRExpr value) {
        String uniqueName = getUniqueName(arrayExp.name.value);
        Var arrayVar = new Var(uniqueName, Type.INTARRAY);
        Var sizeVar  = getSizeVar(uniqueName);
        IRExpr index = lowerExpr(arrayExp.index_list.get(0));

        String doStore = program.getUniqueLabelName();
        String resize  = program.getUniqueLabelName();

        // if (index < arr_size) goto DO_STORE; goto RESIZE;
        emit(new IfStmt(new BinOp("<", index, sizeVar, Type.INT), doStore, resize));

        // RESIZE:
        emit(new Label(resize));
        IRExpr newSize = new BinOp("+", index, new Literal(1, Type.INT), Type.INT);
        emit(new Assign(sizeVar, newSize));
        emit(new ArrayAlloc(arrayVar, newSize));

        // DO_STORE:
        emit(new Label(doStore));
        emit(new ArrayStore(arrayVar, index, value));
    }

    // lowerArrayLoad: arrayExp.name, arrayExp.index_list, sizeVar
    // if index >= arr_size: print error
    // if index <  arr_size: load safely
    // public so Person 2 can call it from lowerExpr
    public IRExpr lowerArrayLoad(ArrayExp arrayExp) {
        String uniqueName = getUniqueName(arrayExp.name.value);
        Var arrayVar = new Var(uniqueName, Type.INTARRAY);
        Var sizeVar  = getSizeVar(uniqueName);
        IRExpr index = lowerExpr(arrayExp.index_list.get(0));

        String safeLabel  = program.getUniqueLabelName();
        String errorLabel = program.getUniqueLabelName();

        // if (index < arr_size) goto SAFE; goto ERROR;
        emit(new IfStmt(new BinOp("<", index, sizeVar, Type.INT), safeLabel, errorLabel));

        // ERROR:
        emit(new Label(errorLabel));
        emit(new Printf("Array index out of bounds\\n", new ArrayList<>()));
        emit(new Goto(safeLabel));

        // SAFE:
        emit(new Label(safeLabel));

        return new ArrayLoad(arrayVar, index, Type.INT);
    }

    // lowerWhile: s.expression, s.statement
    private void lowerWhile(WhileStmt s) {
        String loopStart = program.getUniqueLabelName();
        String bodyLabel = program.getUniqueLabelName();
        String loopEnd   = program.getUniqueLabelName();

        breakStack.push(loopEnd);

        IRExpr cond = lowerExpr(s.expression);

        // LOOP_START:
        emit(new Label(loopStart));

        // if (cond) goto BODY; goto LOOP_END;
        emit(new IfStmt(cond, bodyLabel, loopEnd));

        // BODY:
        emit(new Label(bodyLabel));
        lowerStmt(s.statement);
        emit(new Goto(loopStart));

        // LOOP_END:
        emit(new Label(loopEnd));

        breakStack.pop();
    }

    // lowerBreak: breakStack
    private void lowerBreak() {
        emit(new Goto(breakStack.peek()));
    }

    // lowerIf: s.expression, s.if_statement, s.else_statement
    private void lowerIf(Absyn.IfStmt s) {
        String trueLabel  = program.getUniqueLabelName();
        String falseLabel = program.getUniqueLabelName();
        String endLabel   = program.getUniqueLabelName();

        IRExpr cond = lowerExpr(s.expression);

        boolean hasElse = !(s.else_statement instanceof EmptyStmt)
                          && s.else_statement != null;

        if (hasElse) {
            // if (cond) goto TRUE; goto FALSE;
            emit(new IfStmt(cond, trueLabel, falseLabel));

            // TRUE:
            emit(new Label(trueLabel));
            lowerStmt(s.if_statement);
            emit(new Goto(endLabel));

            // FALSE:
            emit(new Label(falseLabel));
            lowerStmt(s.else_statement);

            // END:
            emit(new Label(endLabel));

        } else {
            // if (cond) goto TRUE; goto END;
            emit(new IfStmt(cond, trueLabel, endLabel));

            // TRUE:
            emit(new Label(trueLabel));
            lowerStmt(s.if_statement);

            // END:
            emit(new Label(endLabel));
        }
    }

    // lowerReturn: s.expression
    private void lowerReturn(Absyn.ReturnStmt s) {
        IRExpr value = lowerExpr(s.expression);
        emit(new ReturnStmt(value));
    }

    // lowerArrayAlloc: d.name, d.type, ArrayType.size, sizeVar
    public void lowerArrayAlloc(VarDecl d) {
        String uniqueName = getUniqueName(d.name);
        Var arrayVar = new Var(uniqueName, Type.INTARRAY);
        Var sizeVar  = getSizeVar(uniqueName);

        program.globals.add(arrayVar);
        program.globals.add(sizeVar);

        IRExpr size;
        if (d.type instanceof ArrayType && ((ArrayType) d.type).size != null) {
            size = lowerExpr(((ArrayType) d.type).size);
        } else {
            size = new Literal(0, Type.INT);
        }

        emit(new Assign(sizeVar, size));
        emit(new ArrayAlloc(arrayVar, size));
    }

}
