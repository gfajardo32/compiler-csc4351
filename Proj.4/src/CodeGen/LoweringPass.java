package CodeGen;

import Absyn.DecLit;
import Absyn.StrLit;
import Absyn.ID;
import Absyn.UnaryExp;
import Absyn.ArrayExp;
import Absyn.FunExp;
import Absyn.AssignExp;
import Absyn.CompStmt;
import Absyn.ExprStmt;
import Absyn.WhileStmt;
import Absyn.BreakStmt;
import Absyn.VarDecl;
import Absyn.ArrayType;
import Absyn.FunDecl;
import Absyn.Parameter;
import Absyn.Decl;
import Absyn.Exp;
import Absyn.Stmt;
import Absyn.EmptyStmt;
import Absyn.EmptyExp;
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
            ID id = (ID) e;
            String uniqueName = id.uniqueName != null ? id.uniqueName : id.value;
            return new Var(uniqueName, Type.INT);
        }

        if (e instanceof Absyn.BinOp) {
            Absyn.BinOp opNode = (Absyn.BinOp) e;
            return new BinOp(opNode.oper, lowerExpr(opNode.left), lowerExpr(opNode.right), Type.INT);
        }

        if (e instanceof UnaryExp) {
            UnaryExp unNode = (UnaryExp) e;
            return new UnaryOp(unNode.prefix, lowerExpr(unNode.exp), Type.INT);
        }

        if (e instanceof ArrayExp) {
            return lowerArrayLoad((ArrayExp) e);
        }

        if (e instanceof FunExp) {
            FunExp call = (FunExp) e;
            String funcName = getFunctionName(call.name);

            // Handle Builtins
            if (funcName.equals("printf")) {
                String format = ((StrLit) call.params.list.get(0)).value;
                List<IRExpr> args = new ArrayList<>();
                for (int i = 1; i < call.params.list.size(); i++) {
                    args.add(lowerExpr(call.params.list.get(i)));
                }
                emit(new Printf(format, args));
                return new Literal(0, Type.INT);
            }

            // Input builtin
            if (funcName.equals("input")) {
                ID inputId = (ID) call.params.list.get(0);
                String name = inputId.uniqueName != null ? inputId.uniqueName : inputId.value;
                Var target = new Var(name, Type.INT);
                emit(new Input(target));
                return new Literal(0, Type.INT);
            }

            // writeToFile builtin
            if (funcName.equals("writefile")) {
                IRExpr filename = lowerExpr(call.params.list.get(0));
                IRExpr content  = lowerExpr(call.params.list.get(1));
                emit(new WriteToFile(filename, content, "w"));
                return new Literal(0, Type.INT);
            }

            // readFromFile builtin
            if (funcName.equals("readfile")) {
            IRExpr filename = lowerExpr(call.params.list.get(0));
            ID targetId = (ID) call.params.list.get(1);
            String name = targetId.uniqueName != null ? targetId.uniqueName : targetId.value;
            Var target = new Var(name, Type.STRING);
            emit(new ReadFromFile(filename, target));
            return new Literal(0, Type.INT);
             }

            // Standard Function Call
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

    // lowerCompStmt: s.decl_list, s.stmt_list
    private void lowerCompStmt(CompStmt s) {
        if (s.decl_list != null) {
            for (Decl d : s.decl_list.list) {
                if (d instanceof VarDecl) {
                    VarDecl vd = (VarDecl) d;
                    String uname = vd.uniqueName != null ? vd.uniqueName : vd.name;
                    if (vd.type.brackets != null && !vd.type.brackets.list.isEmpty()) {
                        lowerArrayAlloc(vd);
                    } else {
                        Type irType = (vd.type.name != null && vd.type.name.equals("string"))
                                      ? Type.STRING : Type.INT;
                        Var v = new Var(uname, irType);
                        program.globals.add(v);
                        if (vd.init != null && !(vd.init instanceof EmptyExp)) {
                            emit(new Assign(v, lowerExpr(vd.init)));
                        }
                    }
                } else if (d instanceof FunDecl) {
                    // Nested function — lift to top level
                    FunDecl f = (FunDecl) d;
                    Function func = new Function(f.name, f.type.name);
                    program.funcs.add(func);
                    Function saved = currentFunction;
                    currentFunction = func;
                    lowerFunDecl(f);
                    currentFunction = saved;
                }
            }
        }
        if (s.stmt_list != null) {
            for (Stmt stmt : s.stmt_list.list) {
                lowerStmt(stmt);
            }
        }
    }

    // lowerExprStmt: s.expression, AssignExp, FunExp
    private void lowerExprStmt(ExprStmt s) {
        if (s.expression instanceof AssignExp) {
            lowerAssign((AssignExp) s.expression);
        } else {
            IRExpr result = lowerExpr(s.expression);
            if (result instanceof Call) {
                // Emit as a standalone call — avoids void-return assignment issue
                emit(new CallStmt(((Call) result).func));
            }
        }
    }

    // lowerAssign: e.left, e.right, ID, ArrayExp
    private void lowerAssign(AssignExp e) {
        IRExpr value = lowerExpr(e.right);

        if (e.left instanceof ID) {
            ID id = (ID) e.left;
            String uniqueName = id.uniqueName != null ? id.uniqueName : id.value;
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
        ID arrId = (ID) arrayExp.name;
        String uniqueName = arrId.uniqueName != null ? arrId.uniqueName : arrId.value;
        Var arrayVar = new Var(uniqueName, Type.INTARRAY);
        Var sizeVar  = getSizeVar(uniqueName);
        IRExpr index = lowerExpr(arrayExp.index_list.list.get(0));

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
    public IRExpr lowerArrayLoad(ArrayExp arrayExp) {
        ID arrId = (ID) arrayExp.name;
        String uniqueName = arrId.uniqueName != null ? arrId.uniqueName : arrId.value;
        Var arrayVar = new Var(uniqueName, Type.INTARRAY);
        Var sizeVar  = getSizeVar(uniqueName);
        IRExpr index = lowerExpr(arrayExp.index_list.list.get(0));

        String safeLabel  = program.getUniqueLabelName();
        String errorLabel = program.getUniqueLabelName();

        // if (index < arr_size) goto SAFE; goto ERROR;
        emit(new IfStmt(new BinOp("<", index, sizeVar, Type.INT), safeLabel, errorLabel));

        // ERROR:
        emit(new Label(errorLabel));
        emit(new Printf("Array index out of bounds\\n", new ArrayList<>()));
        emit(new GotoJmp(safeLabel));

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
        emit(new GotoJmp(loopStart));

        // LOOP_END:
        emit(new Label(loopEnd));

        breakStack.pop();
    }

    // lowerBreak: breakStack
    private void lowerBreak() {
        emit(new GotoJmp(breakStack.peek()));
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
            emit(new GotoJmp(endLabel));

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
        String uniqueName = d.uniqueName != null ? d.uniqueName : d.name;
        Var arrayVar = new Var(uniqueName, Type.INTARRAY);
        Var sizeVar  = getSizeVar(uniqueName);

        program.globals.add(arrayVar);
        program.globals.add(sizeVar);

        IRExpr size;
        if (d.type.brackets != null && !d.type.brackets.list.isEmpty()) {
            ArrayType at = (ArrayType) d.type.brackets.list.get(0);
            size = lowerExpr(at.size);
        } else {
            size = new Literal(0, Type.INT);
        }

        emit(new Assign(sizeVar, size));
        emit(new ArrayAlloc(arrayVar, size));
    }

    // lowerFunDecl: f.params, f.body
    public void lowerFunDecl(FunDecl f) {
        for (Decl d : f.params.list) {
            Parameter p = (Parameter) d;
            String uname = p.uniqueName != null ? p.uniqueName : p.name;
            program.globals.add(new Var(uname, Type.INT));
        }
        lowerStmt(f.body);
    }

    // lowerGlobalVarInit: d.uniqueName, d.init
    public void lowerGlobalVarInit(VarDecl d) {
        if (d.init == null || d.init instanceof EmptyExp) return;
        String uname = d.uniqueName != null ? d.uniqueName : d.name;
        Var v = new Var(uname, Type.INT);
        emit(new Assign(v, lowerExpr(d.init)));
    }
}
