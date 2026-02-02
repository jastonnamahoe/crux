package crux.ast.types;

/**
 * The field args is a TypeList with a type for each param. The type ret is the type of the function
 * return. The function return could be int, bool, or void. This class should implement the call
 * method.
 */
public final class FuncType extends Type implements java.io.Serializable {
  static final long serialVersionUID = 12022L;

  private TypeList args;
  private Type ret;

  public FuncType(TypeList args, Type returnType) {
    this.args = args;
    this.ret = returnType;
  }

  public Type getRet() {
    return ret;
  }

  public TypeList getArgs() {
    return args;
  }

  @Override
  public boolean equivalent(Type that) {
    throw new UnsupportedOperationException("Unimplemented");
  }

  @Override
  public String toString() {
    return "func(" + args + "):" + ret;
  }

  @Override
  public Type call(Type actualArgs) {
    if (!(actualArgs instanceof TypeList)) {
      return super.call(actualArgs);
    }
    TypeList callArgs = (TypeList) actualArgs;
    var expectedIt = args.iterator();
    var actualIt = callArgs.iterator();

    for (; expectedIt.hasNext() && actualIt.hasNext();) {
      Type expected = expectedIt.next();
      Type actual = actualIt.next();
      if (!expected.equivalent(actual)) {
        return new ErrorType("type mismatch for function argument: expected " + expected + ", got " + actual);
      }
    }
    if (expectedIt.hasNext() || actualIt.hasNext()) {
      return new ErrorType("argument count mismatch for function call");
    }
    return ret;
  }

  @Override
  public Type assign(Type that) {
    return new ErrorType("cannot assign to " + this);
  }
}
