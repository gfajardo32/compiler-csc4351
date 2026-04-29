//MAKES THE C CODE

//Takes GOTO instructions (produced by "ir.java") and produces valid C code.
//We must implement the builtins.

package CodeGen;
import java.util.ArrayList;
import java.util.List;

public class Emitter {

    public static class ProgramEmitter {

        private ArrayList<Var> globals;
        private ArrayList<Function> funcs;

        public ProgramEmitter(ArrayList<Var> globals, ArrayList<Function> funcs) {
            this.globals = globals;
            this.funcs = funcs;
        }

        private InstructionEmitter instrEmitter = new InstructionEmitter();

        public String emitProgram() {
            StringBuilder sb = new StringBuilder();

            sb.append("#include <stdlib.h>\n");
            sb.append("#include <stdio.h>\n");
            sb.append("#include <string.h>\n");

            // 1. Emit global variable declarations
            for (Var v : globals) {
                if (v.type == Type.STRING) {
                    sb.append("char* ").append(v.name).append(" = NULL;\n");
                } else {
                    sb.append(v.type.toString()).append(" ").append(v.name).append(";\n");
                }
            }
            sb.append("\n");

            // 2. Emit forward declarations so functions can call each other
            for (Function f : funcs) {
                sb.append(f.returntype + " ").append(f.name).append("();\n");
            }
            sb.append("\n");

            // 3. Emit functions
            for (Function f : funcs) {
                sb.append(f.returntype + " ").append(f.name).append("() {\n");
                for (GOTO instr : f.instr) {
                    sb.append(instr.accept(instrEmitter)).append("\n");
                }
                sb.append("}\n\n");
            }
            return sb.toString();
        }
    }

    public static class InstructionEmitter implements Visitor<String> {

        @Override
        public String visitGOTO(GOTO instr) {
            throw new RuntimeException("Something bad happened\nEmail: blara4@lsu.edu");
        }

        // Person 2: Variable & Literal Emitters
        @Override
        public String visitVar(Var instr) {
            return instr.name;
        }

        @Override
        public String visitLiteral(Literal instr) {
            switch (instr.type) {
                case INT -> { return instr.value.toString(); }
                case STRING -> {
                    String s = instr.value.toString()
                        .replace("\n", "\\n")
                        .replace("\t", "\\t")
                        .replace("\"", "\\\"");
                    return "\"" + s + "\"";
                }
                default -> throw new RuntimeException("Unsupported literal type: " + instr.type);
            }
        }  

        // Person 2: Expressions (BinOp, UnaryOp, Call, ArrayLoad)
        @Override
        public String visitBinOp(BinOp instr) {
            // Generates C math/logic: (left op right)
            return String.format("(%s %s %s)",
                                 visit(instr.left),
                                 instr.op,
                                 visit(instr.right)
                                 );
        }

        @Override
        public String visitUnaryOp(UnaryOp instr) {
            // Generates C unary logic: (op(expr))
            return String.format("(%s(%s))",
                                 instr.op,
                                 visit(instr.expr));
        }

        @Override
        public String visitCall(Call instr) {
            // Calls a function. Arguments are not needed because Person 2/3 
            // lowered them into global assignments earlier in the IR.
            String ret = instr.func + "();";
            return ret;
        }

        @Override
        public String visitArrayLoad(ArrayLoad instr) {
            // Generates C array indexing: arr[idx]
            // Note: The original skeleton used pointer arithmetic *(arr+idx), 
            // but standard array notation is safer for C generation.
            return String.format("%s[%s]",
                                 visit(instr.array),
                                 visit(instr.index));
        }
    
        @Override
        public String visitAssign(Assign instr) {
                    return String.format("%s = %s;",
                                         visit(instr.target),
                                         visit(instr.value)
                                         );
        }

        @Override
        public String visitArrayStore(ArrayStore instr) {
            String ret = "";
            String idx = visit(instr.index);
            String val = visit(instr.value);
            ret += visit(instr.array) + "[" + idx + "] = " + val + ";";
            return ret;
        }

        @Override
        public String visitArrayAlloc(ArrayAlloc instr) {
            String arrayName = visit(instr.array);
            String size = visit(instr.size);
            // sizeof(int) — element size, not pointer size
            return String.format("%s = realloc(%s, sizeof(int) * %s);\n",
                                 arrayName,
                                 arrayName,
                                 size);
        }

        @Override
        public String visitIfStmt(IfStmt instr) {
            return String.format("if (%s) goto %s;\ngoto %s;",
                                 visit(instr.cond),
                                 instr.trueLabel,
                                 instr.falseLabel);
        }

        @Override
        public String visitGotoJmp(GotoJmp instr) {
            return String.format("goto %s;",
                                 instr.label);
        }

        @Override
        public String visitLabel(Label instr) {
            return String.format("%s:",
                                 instr.name);
        }

        @Override
        public String visitReturnStmt(ReturnStmt instr) {
            return String.format("return %s;",
                                 visit(instr.value));
        }

        public String visitPrintf(Printf instr) {
            StringBuilder sb = new StringBuilder();
            String format = instr.format.replace("\n", "\\n").replace("\t", "\\t").replace("\"", "\\\"");
            sb.append("printf(\"").append(format).append("\"");
            for (IRExpr arg : instr.args) {
                sb.append(", ").append(visit(arg));
            }
            sb.append(");");
            return sb.toString();
        }

        public String visitWriteToFile(WriteToFile instr) {
            return String.format(
                "{ FILE* fptr = fopen(%s, \"%s\"); if (fptr == NULL) { printf(\"The file is not opened.\\n\"); } else { fputs(%s, fptr); fclose(fptr); } }",
                visit(instr.filename), instr.mode, visit(instr.data));
        }

        public String visitReadFromFile(ReadFromFile instr) {
            // Use a static buffer so the pointer remains valid after the function returns
            return String.format(
                "{ static char _rbuf[256]; FILE* fptr = fopen(%s, \"r\"); if (fptr == NULL) { printf(\"The file is not opened.\\n\"); } else { fgets(_rbuf, 256, fptr); fclose(fptr); } %s = _rbuf; }",
                visit(instr.filename), visit(instr.target));
        }

        public String visitCallStmt(CallStmt instr) {
            return instr.func + "();";
        }

        public String visitInput(Input instr) {
            boolean isInt = instr.target.type.toString().equals("int");

            String format = isInt ? "%d" : "%s";
            String target = visit(instr.target);

            String argument = isInt ? "&" + target : target;

            String cCode = String.format("""
                scanf("%s", %s);
                """, format, argument);

            return cCode;
        }
    }
}
