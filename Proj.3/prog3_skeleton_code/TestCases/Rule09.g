//Function application must match the parameter types, adn evaluates to expression of the return type.

//PASS
@Override
public Type visitFunExp(FunExp node) {

    // Lookup function
    if (!currentscope.hasFun(node.name)) {
        throw new TypeCheckException("Undefined function: " + node.name);
    }

    FunSymbol fun = currentscope.getFun(node.name);

    LIST paramTypes = fun.params;
    ArrayList<Type> expected = (paramTypes != null && paramTypes.list != null)
        ? paramTypes.list
        : new ArrayList<>();

    // Get argument types
    ArrayList<Type> actual = new ArrayList<>();
    if (node.args != null && node.args.list != null) {
        for (Exp e : node.args.list) {
            actual.add(visit(e));
        }
    }

    // Check argument count
    if (expected.size() != actual.size()) {
        throw new TypeCheckException(
            "Function '" + node.name + "' expected " + expected.size() +
            " args but got " + actual.size()
        );
    }

    // Check each parameter
    for (int i = 0; i < expected.size(); i++) {
        if (!expected.get(i).canAccept(actual.get(i))) {
            throw new TypeCheckException(
                "Function '" + node.name + "' argument " + (i + 1) +
                " expected " + expected.get(i) +
                " but got " + actual.get(i)
            );
        }
    }

    return fun.returnType;
}
