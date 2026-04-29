package CodeGen;

import Absyn.*;
import Parse.ASTBuilder;
import Parse.antlr_build.Parse.*;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.*;

import java.util.ArrayList;
import java.util.Collections;

public class Main {

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("Usage: java CodeGen.Main <file.g>");
            System.exit(1);
        }

        // 1. Parse .g file into AST
        CharStream input = CharStreams.fromFileName(args[0]);
        gLexer lexer = new gLexer(input);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        gParser parser = new gParser(tokens);
        ParseTree tree = parser.program();
        ASTBuilder astBuilder = new ASTBuilder();
        Absyn asttree = (Absyn) astBuilder.visit(tree);

        // 2. Rename variables so names are globally unique
        RenamingPass renamer = new RenamingPass();
        asttree.accept(renamer);

        // 3. Lower AST into GOTO IR
        Program program = new Program();
        LoweringPass lowerer = new LoweringPass(program, Collections.emptyMap());

        // Collect global VarDecls that need initialization
        ArrayList<VarDecl> pendingGlobalInits = new ArrayList<>();

        DeclList root = (DeclList) asttree;
        for (Decl d : root.list) {
            if (d instanceof FunDecl) {
                FunDecl f = (FunDecl) d;
                Function func = new Function(f.name, f.type.name);
                program.funcs.add(func);
                lowerer.setCurrentFunction(func);
                // Emit global inits at the start of main (not any earlier function)
                if (f.name.equals("main")) {
                    for (VarDecl vd : pendingGlobalInits) {
                        if (vd.type.brackets != null && !vd.type.brackets.list.isEmpty()) {
                            lowerer.lowerArrayAlloc(vd);
                        } else {
                            lowerer.lowerGlobalVarInit(vd);
                        }
                    }
                    pendingGlobalInits.clear();
                }
                lowerer.lowerFunDecl(f);

            } else if (d instanceof VarDecl) {
                VarDecl vd = (VarDecl) d;
                String uname = vd.uniqueName != null ? vd.uniqueName : vd.name;
                if (vd.type.brackets != null && !vd.type.brackets.list.isEmpty()) {
                    pendingGlobalInits.add(vd);
                } else {
                    Type irType = (vd.type.name != null && vd.type.name.equals("string"))
                                  ? Type.STRING : Type.INT;
                    program.globals.add(new Var(uname, irType));
                    pendingGlobalInits.add(vd);
                }
            }
        }

        // 4. Emit C code
        Emitter.ProgramEmitter emitter = new Emitter.ProgramEmitter(program.globals, program.funcs);
        System.out.println(emitter.emitProgram());
    }
}
