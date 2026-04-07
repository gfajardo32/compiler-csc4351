package Typecheck.Pass;

import Typecheck.Types.*;
import Typecheck.SymbolTable.*;
import Typecheck.TypeCheckException;
import java.util.ArrayList;

public class FunAndVarScopePass extends ScopePass<Void> {

    public FunAndVarScopePass(Scope s) {
        super(s);
    }

// Hint: Parameters behave like variables inside the function scope.
// 1. Ensure no function with this name already exists in the current scope.
// 2. Add the parameter as a variable symbol.
// 3. Use the parameter's typeAnnotation as its type.
    @Override
    public Void visitParameter(Absyn.Parameter node) {

        // Here is some code I used. You might find it useful:
        if (this.currentscope.hasLocalFun(node.name)) {
            throw new TypeCheckException("Tried to define var (" + node.name + ") but fun with same name already exists");
        }

        // Prevent duplicate parameters
        if (this.currentscope.hasLocalVar(node.name)) {
            throw new TypeCheckException("Tried to define var (" + node.name + ") but var with same name already exists");
        }

        // Add parameter to scope
        currentscope.addVar(node.name, new VarSymbol(node.name, node.type.typeAnnotation));

        return null;
    }

// Hint: Functions must be registered in the current scope before visiting their body.
// 1. Ensure no variable with the same name exists in the current scope.
// 2. Collect the types of all parameters.
// 3. Construct the function type (parameter types → return type).
// 4. Add the function symbol to the current scope.
// 5. Enter the function’s scope and visit its contents.
    @Override
    public Void visitFunDecl(Absyn.FunDecl node) {
        // Rule 11: Check conflict with variable in ANY accessible scope
        if (currentscope.hasVar(node.name)) {
            throw new TypeCheckException("Function conflicts with variable: " + node.name);
        }
        
        // Check for duplicate function in current scope only
        if (currentscope.hasLocalFun(node.name)) {
            throw new TypeCheckException("Function " + node.name + " defined twice in the same scope");
        }

        // 2. Collect parameter types into a LIST object
        ArrayList<Type> types = new ArrayList<>();
        //* for (Absyn.Parameter param : node.params.list) {
        //      // Ensure TypeAnnotationPass ran first so these aren't null!
        //      types.add(param.type.typeAnnotation);
        for (Absyn.Decl d : node.params.list) {
            // Manually cast the generic declaration to a Parameter
            Absyn.Parameter param = (Absyn.Parameter) d;
            types.add(param.type.typeAnnotation);
        }
        LIST paramTypes = new LIST(types);

        // 3. Register function using the 3-argument constructor
        // FunSymbol(String name, LIST params, Type returnType)
        currentscope.addFun(node.name, new FunSymbol(
            node.name,
            paramTypes,
            node.type.typeAnnotation
        ));

        // 4. Enter function scope
        Scope saved = currentscope;
        currentscope = node.scope;

        // 5. Visit children to populate the internal scope
        node.type.accept(this);
        // * for (Absyn.Parameter param : node.params.list) {
        //      param.accept(this);
        //  }
        for (Absyn.Decl d : node.params.list) {
            Absyn.Parameter param = (Absyn.Parameter) d;
            param.accept(this);
        }

        node.body.accept(this);

        // 6. Restore scope
        currentscope = saved;

        return null;
    }

// Hint: Struct members are variables within the struct's scope.
// 1. Ensure no function with this name exists in the current scope.
// 2. Add the member as a variable symbol using its annotated type.
    @Override
    public Void visitStructMember(Absyn.StructMember node) {
        if (currentscope.hasLocalFun(node.name)) {
            throw new TypeCheckException("Struct member conflicts with function: " + node.name);
        }

        if (currentscope.hasLocalVar(node.name)) {
            throw new TypeCheckException("Duplicate struct member: " + node.name);
        }

        currentscope.addVar(node.name, new VarSymbol(node.name, node.type.typeAnnotation));

        return null;
    }

// Hint: Union members behave like variables within the union scope.
// 1. Ensure no function with this name exists in the current scope.
// 2. Add the member as a variable symbol using its annotated type.

// Note: This is only true for now. Union's will get special treatement
// later, but for now we treat them as the same as structs. 
    @Override
    public Void visitUnionMember(Absyn.UnionMember node) {
        if (currentscope.hasLocalFun(node.name)) {
            throw new TypeCheckException("Union member conflicts with function: " + node.name);
        }

        if (currentscope.hasLocalVar(node.name)) {
            throw new TypeCheckException("Duplicate union member: " + node.name);
        }

        currentscope.addVar(node.name, new VarSymbol(node.name, node.type.typeAnnotation));

        return null;
    }

// Hint: Variable declarations introduce a new variable in the current scope.
// 1. Ensure no function with this name exists in the current scope.
// 2. Add the variable symbol using its annotated type.
    @Override
    public Void visitVarDecl(Absyn.VarDecl node) {
        // Rule 11: Check conflict with function in ANY accessible scope
        if (currentscope.hasFun(node.name)) {
            throw new TypeCheckException("Variable conflicts with function: " + node.name);
        }

        // Check for duplicate variable in current scope only
        if (currentscope.hasLocalVar(node.name)) {
            throw new TypeCheckException("Duplicate variable declaration: " + node.name);
        }

        currentscope.addVar(node.name, new VarSymbol(node.name, node.type.typeAnnotation));

        return null;
    }
}