// Typecheck/Types/FUN.java
package Typecheck.Types;
import java.util.ArrayList;

public class FUN extends Type {
    public ArrayList<Type> paramTypes;
    public Type returnType;

    public FUN(ArrayList<Type> paramTypes, Type returnType) {
        this.paramTypes = paramTypes;
        this.returnType = returnType;
    }

    @Override
    public boolean canAccept(Type other) {
        if (!(other instanceof FUN)) return false;
        FUN o = (FUN) other;
        if (paramTypes.size() != o.paramTypes.size()) return false;
        for (int i = 0; i < paramTypes.size(); i++) {
            if (!paramTypes.get(i).canAccept(o.paramTypes.get(i))) return false;
        }
        return returnType.canAccept(o.returnType);
    }

    @Override
    public String toString() {
        return "FUN(" + paramTypes + " -> " + returnType + ")";
    }
}