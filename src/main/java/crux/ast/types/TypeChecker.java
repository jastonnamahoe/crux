package crux.ast.types;

import crux.ast.SymbolTable.Symbol;
import crux.ast.*;
import crux.ast.traversal.NullNodeVisitor;

import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * This class will associate types with the AST nodes from Stage 2
 */
public final class TypeChecker {
  private final ArrayList<String> errors = new ArrayList<>();
  private Type currFuncRetType = null;

  public ArrayList<String> getErrors() {
    return errors;
  }

  public void check(DeclarationList ast) {
    var inferenceVisitor = new TypeInferenceVisitor();
    inferenceVisitor.visit(ast);
  }

  /**
   * Helper function, should be used to add error into the errors array
   */
  private void addTypeError(Node n, String message) {
    errors.add(String.format("TypeError%s[%s]", n.getPosition(), message));
  }

  /**
   * Helper function, should be used to record Types if the Type is an ErrorType then it will call
   * addTypeError
   */
  private void setNodeType(Node n, Type ty) {
    ((BaseNode) n).setType(ty);
    if (ty.getClass() == ErrorType.class) {
      var error = (ErrorType) ty;
      addTypeError(n, error.getMessage());
    }
  }

  /**
   * Helper to retrieve Type from the map
   */
  public Type getType(Node n) {
    return ((BaseNode) n).getType();
  }


  /**
   * This calls will visit each AST node and try to resolve it's type with the help of the
   * symbolTable.
   */
  private final class TypeInferenceVisitor extends NullNodeVisitor<Void> {
    @Override
    public Void visit(VariableAccess vaccess) {
      setNodeType(vaccess, vaccess.getSymbol().getType());
      return null;
    }

    @Override
    public Void visit(ArrayDeclaration arrayDecl) {
      setNodeType(arrayDecl, arrayDecl.getSymbol().getType());
      return null;
    }

    @Override
    public Void visit(Assignment assignment) {
      assignment.getLocation().accept(this);
      assignment.getValue().accept(this);
      Type lhsType = getType(assignment.getLocation());
      Type rhsType = getType(assignment.getValue());
      Type result = lhsType.assign(rhsType);
      setNodeType(assignment, result);
      return null;
    }

    @Override
    public Void visit(Break brk) {
      setNodeType(brk, new VoidType());
      return null;
    }

    @Override
    public Void visit(FuncCall funcCall) {
      TypeList argTypes = new TypeList();
      for (Expression arg : funcCall.getArguments()) {
        arg.accept(this);
        argTypes.append(getType(arg));
      }
      Type calleeType = funcCall.getCallee().getType();
      if (calleeType instanceof FuncType) {
        FuncType funcType = (FuncType) calleeType;
        Type result = funcType.call(argTypes);
        setNodeType(funcCall, result);
      } else {
        setNodeType(funcCall, new ErrorType("Attempted to call a non-function type: " + calleeType));
      }
      return null;
    }

    @Override
    public Void visit(Continue cont) {
      setNodeType(cont, new VoidType());
      return null;
    }

    @Override
    public Void visit(DeclarationList declList) {
      for (Node decl : declList.getChildren()) {
        decl.accept(this);
      }
      setNodeType(declList, new VoidType());
      return null;
    }

    @Override
    public Void visit(FunctionDefinition funcDef) {
      Type previous = currFuncRetType;
      Type funcType = funcDef.getSymbol().getType();
      if (funcType instanceof FuncType) {
        currFuncRetType = ((FuncType) funcType).getRet();
      } else {
        currFuncRetType = new ErrorType("Function symbol does not have a FuncType");
      }
      funcDef.getStatements().accept(this);
      currFuncRetType = previous;
      return null;
    }

    @Override
    public Void visit(IfElseBranch ifElseBranch) {
      ifElseBranch.getCondition().accept(this);
      if (!(getType(ifElseBranch.getCondition()) instanceof BoolType)) {
        addTypeError(ifElseBranch, "if condition must be boolean");
      }
      visit(ifElseBranch.getThenBlock());
      visit(ifElseBranch.getElseBlock());
      return null;
    }

    @Override
    public Void visit(ArrayAccess access) {
      access.getIndex().accept(this);
      Type baseType = access.getBase().getType();
      Type indexType = getType(access.getIndex());
      Type resultType;
      if (!(baseType instanceof ArrayType)) {
        resultType = new ErrorType("cannot index non-array type " + baseType);
      } else if (!(indexType instanceof IntType)) {
        resultType = new ErrorType("array index must be int, got " + indexType);
      } else {
        resultType = ((ArrayType) baseType).getBase();
      }
      setNodeType(access, resultType);
      return null;
    }

    @Override
    public Void visit(LiteralBoolean literalBool) {
      setNodeType(literalBool, new BoolType());
      return null;
    }

    @Override
    public Void visit(LiteralInteger literalInt) {
      setNodeType(literalInt, new IntType());
      return null;
    }

    @Override
    public Void visit(ForLoop forLoop) {
      if (forLoop.getInitialization() != null) {
        forLoop.getInitialization().accept(this);
      }
      if (forLoop.getCondition() != null) {
        forLoop.getCondition().accept(this);
        if (!(getType(forLoop.getCondition()) instanceof BoolType)) {
          addTypeError(forLoop.getCondition(), "For loop condition must be boolean");
        }
      }
      if (forLoop.getIncrement() != null) {
        forLoop.getIncrement().accept(this);
      }
      forLoop.getBody().accept(this);
      return null;
    }

    @Override
    public Void visit(OperationExpression op) {
      if (op.getLeft() != null) {
        op.getLeft().accept(this);
      }
      if (op.getRight() != null) {
        op.getRight().accept(this);
      }
      Type leftType = getType(op.getLeft());
      Type rightType = getType(op.getRight());
      Type resultType;
      switch (op.getOp()) {
        case ADD: resultType = leftType.add(rightType); break;
        case SUB: resultType = leftType.sub(rightType); break;
        case MULT: resultType = leftType.mul(rightType); break;
        case DIV: resultType = leftType.div(rightType); break;
        case LOGIC_AND: resultType = leftType.and(rightType); break;
        case LOGIC_OR: resultType = leftType.or(rightType); break;
        case LOGIC_NOT: resultType = leftType.not(); break;
        case EQ:
          case NE:
          case GT:
          case LT:
          case GE:
          case LE:
              resultType = leftType.compare(rightType); break;
        default: resultType = new ErrorType("unknown operation " + op.getOp());
      }
      setNodeType(op, resultType);
      return null;
    }

    @Override
    public Void visit(Return ret) {
      if (ret.getValue() != null) {
        ret.getValue().accept(this);
        Type returnedType = getType(ret.getValue());
        if (!returnedType.equivalent(currFuncRetType)) {
          addTypeError(ret, "Return type mismatch: expected " + currFuncRetType);
        }
        setNodeType(ret, returnedType);
      } else {
        setNodeType(ret, new VoidType());
      }
      return null;
    }

    @Override
    public Void visit(StatementList statementList) {
      for (Node stmt : statementList.getChildren()) {
        stmt.accept(this);
      }
      return null;
    }

    @Override
    public Void visit(VariableDeclaration varDecl) {
      setNodeType(varDecl, varDecl.getSymbol().getType());
      return null;
    }
  }
}
