//Function application must match the parameter types, adn evaluates to expression of the return type.

//PASS
@Override
public Type visitFunExp(FunExp node) {

    // 1. Check function exists
    if (!currentscope.hasFun(node.name)) {
        throw new TypeCheckException("Undefined function: " + node.name);
    }

    // 2. Get function symbol
    FunSymbol fun = currentscope.getFun(node.name);

    // 3. Get expected parameter types
    ArrayList<Type> expected = new ArrayList<>();
    if (fun.params != null && fun.params.list != null) {
        expected = fun.params.list;
    }

    // 4. Evaluate actual argument types
    ArrayList<Type> actual = new ArrayList<>();
    if (node.args != null && node.args.list != null) {
        for (Exp e : node.args.list) {
            actual.add(visit(e));
        }
    }

    // 5. Check argument count
    if (expected.size() != actual.size()) {
        throw new TypeCheckException(
            "Function '" + node.name + "' expected " + expected.size() +
            " arguments but got " + actual.size()
        );
    }

    // 6. Check each argument type
    for (int i = 0; i < expected.size(); i++) {
        Type expectedType = expected.get(i);
        Type actualType = actual.get(i);

        if (!expectedType.canAccept(actualType)) {
            throw new TypeCheckException(
                "Function '" + node.name + "' argument " + (i + 1) +
                " expected type " + expectedType +
                " but got " + actualType
            );
        }
    }

    // 7. Return function return type
    return fun.returnType;
}
