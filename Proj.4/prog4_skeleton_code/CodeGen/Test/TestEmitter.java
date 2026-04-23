package CodeGen.Test;

import java.util.ArrayList;
import java.util.Arrays;

import CodeGen.Emitter;
import CodeGen.Function;
import CodeGen.Input;
import CodeGen.Program;
import CodeGen.Type;
import CodeGen.Var;
import CodeGen.WriteToFile;
import CodeGen.Emitter.ProgramEmitter;

public class TestEmitter {
    public static void main(String[] args) {
        //create a new program top-level object
        Program program = new Program();

        //manually create a variable and add it to list of globals 
        Var myIntVar = new Var("_x1", Type.INT);
        program.globals.add(myIntVar);

        //create main c function
        Function mainFunc = new Function("main", "int");
        
        //add input instruciton
        mainFunc.instr.add(new Input(myIntVar));
        
        //add write to file instruction
        mainFunc.instr.add(new WriteToFile("test.txt", "Hello World", "w"));

        //add main functions to the program
        program.funcs.add(mainFunc);

        //init emitter and give it globals and functions
        Emitter.ProgramEmitter emitter = new Emitter.ProgramEmitter(program.globals, program.funcs);
        
        //start all the visitors
        String cCode = emitter.emitProgram(); 

        System.out.println(cCode);
    }
}