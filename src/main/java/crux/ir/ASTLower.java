package crux.ir;

import crux.ast.SymbolTable.Symbol;
import crux.ast.*;
import crux.ast.traversal.NodeVisitor;
import crux.ast.types.*;
import crux.ir.insts.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class InstPair {
  Instruction start;
  Instruction end;
  Value value;
  public InstPair(Instruction start, Instruction end, Value value) {
    this.start = start;
    this.end = end;
    this.value = value;
  }
}


/**
 * Convert AST to IR and build the CFG
 */
public final class ASTLower implements NodeVisitor<InstPair> {
  private Program mCurrentProgram = null;
  private Function mCurrentFunction = null;

  private Map<Symbol, LocalVar> mCurrentLocalVarMap = null;

  /**
   * A constructor to initialize member variables
   */
  public ASTLower() {}

  public Program lower(DeclarationList ast) {
    visit(ast);
    return mCurrentProgram;
  }

  @Override
  public InstPair visit(DeclarationList declList) {
    mCurrentProgram = new Program();
    for (Node child : declList.getChildren()) {
      child.accept(this);
    }
    return null;
  }

  /**
   * This visitor should create a Function instance for the functionDefinition node, add parameters
   * to the localVarMap, add the function to the program, and init the function start Instruction.
   */
  @Override
  public InstPair visit(FunctionDefinition funcDef) {
    mCurrentLocalVarMap = new HashMap<>();
    String name = funcDef.getSymbol().getName();
    FuncType type = (FuncType) funcDef.getSymbol().getType();
    mCurrentFunction = new Function(name, type);
    mCurrentProgram.addFunction(mCurrentFunction);
    List<LocalVar> args = new ArrayList<>();
    for (Symbol param : funcDef.getParameters()) {
      LocalVar var = mCurrentFunction.getTempVar(param.getType());
      mCurrentLocalVarMap.put(param, var);
      args.add(var);
    }
    mCurrentFunction.setArguments(args);
    NopInst start = new NopInst();
    mCurrentFunction.setStart(start);
    InstPair body = funcDef.getStatements().accept(this);
    if (body != null) {
      start.setNext(0, body.start);
    }
    return null;
  }

  @Override
  public InstPair visit(StatementList statementList) {
    InstPair first = null;
    InstPair last = null;
    for (Node stmt : statementList.getChildren()) {
      InstPair curr = stmt.accept(this);
      if (curr == null) continue;
      if (first == null) {
        first = curr;
      }
      if (last != null && last.end != null) {
        last.end.setNext(0, curr.start);
      }
      last = curr;
    }
    if (first == null) return null;
    return new InstPair(first.start, last.end, null);
  }

  /**
   * Declarations, could be either local or Global
   */
  @Override
  public InstPair visit(VariableDeclaration varDecl) {
    Symbol sym = varDecl.getSymbol();
    if (mCurrentFunction != null) {
      LocalVar var = mCurrentFunction.getTempVar(sym.getType());
      mCurrentLocalVarMap.put(sym, var);
    } else {
      GlobalDecl gd = new GlobalDecl(sym, IntegerConstant.get(mCurrentProgram, 1L));
      mCurrentProgram.addGlobalVar(gd);
    }
    return null;
  }

  /**
   * Create a declaration for array and connected it to the CFG
   */
  @Override
  public InstPair visit(ArrayDeclaration arrayDecl) {
    Symbol sym = arrayDecl.getSymbol();
    if (mCurrentFunction != null) {
      LocalVar var = mCurrentFunction.getTempVar(sym.getType());
      mCurrentLocalVarMap.put(sym, var);
    } else {
      Type type = sym.getType();
      long size = 1L;
      if (type instanceof ArrayType) {
        size = ((ArrayType) type).getExtent();
      }
      IntegerConstant numElements = IntegerConstant.get(mCurrentProgram, size);
      GlobalDecl gd = new GlobalDecl(sym, numElements);
      mCurrentProgram.addGlobalVar(gd);
    }
    return null;
  }

  /**
   * LookUp the name in the map(s). For globals, we should do a load to get the value to load into a
   * LocalVar.
   */
  @Override
  public InstPair visit(VariableAccess name) {
    Symbol sym = name.getSymbol();
    if (mCurrentLocalVarMap.containsKey(sym)) {
      LocalVar var = mCurrentLocalVarMap.get(sym);
      NopInst nop = new NopInst();
      return new InstPair(nop, nop, var);
    }
    AddressVar addr = mCurrentFunction.getTempAddressVar(sym.getType());
    AddressAt addressAt = new AddressAt(addr, sym, null);
    LocalVar temp = mCurrentFunction.getTempVar(sym.getType());
    LoadInst load = new LoadInst(temp, addr);
    addressAt.setNext(0, load);
    return new InstPair(addressAt, load, temp);
  }

  /**
   * If the location is a VariableAccess to a LocalVar, copy the value to it. If the location is a
   * VariableAccess to a global, store the value. If the location is ArrayAccess, store the value.
   */
  @Override
  public InstPair visit(Assignment assignment) {
    InstPair rhs = assignment.getValue().accept(this);
    Value rhsVal = rhs.value;
    Expression location = assignment.getLocation();
    if (location instanceof VariableAccess) {
      Symbol sym = ((VariableAccess) location).getSymbol();
      if (mCurrentLocalVarMap.containsKey(sym)) {
        LocalVar localVar = mCurrentLocalVarMap.get(sym);
        CopyInst copy = new CopyInst(localVar, rhsVal);
        rhs.end.setNext(0, copy);
        return new InstPair(rhs.start, copy, null);
      } else {
        AddressVar addr = mCurrentFunction.getTempAddressVar(sym.getType());
        AddressAt addressAt = new AddressAt(addr, sym, null);
        StoreInst store = new StoreInst((LocalVar) rhsVal, addr);
        rhs.end.setNext(0, addressAt);
        addressAt.setNext(0, store);
        return new InstPair(rhs.start, store, null);
      }
    } else if (location instanceof ArrayAccess) {
      ArrayAccess arrayAccess = (ArrayAccess) location;
      Symbol sym = arrayAccess.getBase();
      InstPair indexPair = arrayAccess.getIndex().accept(this);
      AddressVar addr = mCurrentFunction.getTempAddressVar(sym.getType());
      AddressAt addressAt = new AddressAt(addr, sym, (LocalVar) indexPair.value);
      StoreInst store = new StoreInst((LocalVar) rhsVal, addr);
      rhs.end.setNext(0, indexPair.start);
      indexPair.end.setNext(0, addressAt);
      addressAt.setNext(0, store);
      return new InstPair(rhs.start, store, null);
    }
    throw new RuntimeException("Unknown assignment location type");
  }

  /**
   * Lower a Call.
   */
  @Override
  public InstPair visit(FuncCall funcCall) {
    List<LocalVar> args = new ArrayList<>();
    InstPair first = null;
    InstPair last = null;
    for (Expression arg : funcCall.getArguments()) {
      InstPair argPair = arg.accept(this);
      if (first == null) first = argPair;
      if (last != null) last.end.setNext(0, argPair.start);
      last = argPair;
      args.add((LocalVar) argPair.value);
    }
    LocalVar ret = null;
    if (!(funcCall.getCallee().getType() instanceof VoidType)) {
      ret = mCurrentFunction.getTempVar(funcCall.getType());
    }
    CallInst call = new CallInst(ret, funcCall.getCallee(), args);
    if (last != null) {
      last.end.setNext(0, call);
    } else {
      first = new InstPair(call, call, ret);
    }
    return new InstPair(first.start, call, ret);
  }

  /**
   * to Handle Operations like Arithmetics and Comparisons Also to handle logical operations (and,
   * or, not)
   */
  @Override
  public InstPair visit(OperationExpression operation) {
    InstPair lhs = operation.getLeft().accept(this);
    if (operation.getOp() == OperationExpression.Operation.LOGIC_NOT) {
      LocalVar dest = mCurrentFunction.getTempVar(operation.getType());
      UnaryNotInst inst = new UnaryNotInst(dest, (LocalVar) lhs.value);
      lhs.end.setNext(0, inst);
      return new InstPair(lhs.start, inst, dest);
    }
    InstPair rhs = operation.getRight().accept(this);
    lhs.end.setNext(0, rhs.start);
    LocalVar dest = mCurrentFunction.getTempVar(operation.getType());
    Instruction inst;
    switch (operation.getOp()) {
      case ADD: inst = new BinaryOperator(BinaryOperator.Op.Add, dest, (LocalVar) lhs.value, (LocalVar) rhs.value); break;
      case SUB: inst = new BinaryOperator(BinaryOperator.Op.Sub, dest, (LocalVar) lhs.value, (LocalVar) rhs.value); break;
      case MULT: inst = new BinaryOperator(BinaryOperator.Op.Mul, dest, (LocalVar) lhs.value, (LocalVar) rhs.value); break;
      case DIV: inst = new BinaryOperator(BinaryOperator.Op.Div, dest, (LocalVar) lhs.value, (LocalVar) rhs.value); break;
      case GE: inst = new CompareInst(dest, CompareInst.Predicate.GE, (LocalVar) lhs.value, (LocalVar) rhs.value); break;
      case GT: inst = new CompareInst(dest, CompareInst.Predicate.GT, (LocalVar) lhs.value, (LocalVar) rhs.value); break;
      case LE: inst = new CompareInst(dest, CompareInst.Predicate.LE, (LocalVar) lhs.value, (LocalVar) rhs.value); break;
      case LT: inst = new CompareInst(dest, CompareInst.Predicate.LT, (LocalVar) lhs.value, (LocalVar) rhs.value); break;
      case EQ: inst = new CompareInst(dest, CompareInst.Predicate.EQ, (LocalVar) lhs.value, (LocalVar) rhs.value); break;
      case NE: inst = new CompareInst(dest, CompareInst.Predicate.NE, (LocalVar) lhs.value, (LocalVar) rhs.value); break;
      default:
        throw new RuntimeException("Unsupported operand: " + operation.getOp());
    }
    rhs.end.setNext(0, inst);
    return new InstPair(lhs.start, inst, dest);
  }

  /**
   * It should compute the address into the array, do the load, and return the value in a LocalVar.
   */
  @Override
  public InstPair visit(ArrayAccess access) {
    InstPair indexPair = access.getIndex().accept(this);
    Symbol sym = access.getBase();
    AddressVar addr = mCurrentFunction.getTempAddressVar(sym.getType());
    AddressAt addressAt = new AddressAt(addr, sym, (LocalVar) indexPair.value);
    LocalVar temp = mCurrentFunction.getTempVar(access.getType());
    LoadInst load = new LoadInst(temp, addr);
    indexPair.end.setNext(0, addressAt);
    addressAt.setNext(0, load);
    return new InstPair(indexPair.start, load, temp);
  }

  /**
   * Copy the literal into a tempVar
   */
  @Override
  public InstPair visit(LiteralBoolean literalBool) {
    LocalVar temp = mCurrentFunction.getTempVar(literalBool.getType());
    BooleanConstant constant = BooleanConstant.get(mCurrentProgram, literalBool.getValue());
    CopyInst copy = new CopyInst(temp, constant);
    return new InstPair(copy, copy, temp);
  }

  /**
   * Copy the literal into a tempVar
   */
  @Override
  public InstPair visit(LiteralInteger literalInt) {
    LocalVar temp = mCurrentFunction.getTempVar(literalInt.getType());
    IntegerConstant constant = IntegerConstant.get(mCurrentProgram, literalInt.getValue());
    CopyInst copy = new CopyInst(temp, constant);
    return new InstPair(copy, copy, temp);
  }

  /**
   * Lower a Return.
   */
  @Override
  public InstPair visit(Return ret) {
    InstPair val = ret.getValue().accept(this);
    ReturnInst returnInst = new ReturnInst((LocalVar) val.value);
    val.end.setNext(0, returnInst);
    return new InstPair(val.start, returnInst, null);
  }

  /**
   * Break Node
   */
  @Override
  public InstPair visit(Break brk) {
    return null;
  }

  /**
   * Continue Node
   */
  @Override
  public InstPair visit(Continue cnt) {
    return null;
  }

  /**
   * Control Structures Make sure to correctly connect the branches and the join block
   */
  @Override
  public InstPair visit(IfElseBranch ifElseBranch) {
    return null;
  }

  /**
   * ForLoop Structures Make sure to correctly connect the loop condition to the body
   */
  @Override
  public InstPair visit(ForLoop forLoop) {
    return null;
  }
}
