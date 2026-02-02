package crux.ast.types;

/**
 * Void is void
 */
public final class VoidType extends Type implements java.io.Serializable {
  static final long serialVersionUID = 12022L;

  @Override
  public boolean equivalent(Type that) {
    return that instanceof VoidType;
  }

  @Override
  public String toString() {
    return "void";
  }

  @Override
  public Type assign(Type that) {
    return new ErrorType("cannot assign to " + this);
  }
}
