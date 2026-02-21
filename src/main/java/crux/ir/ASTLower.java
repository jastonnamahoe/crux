package crux.ir;

import crux.ast.SymbolTable.Symbol;
import crux.ast.*;
import crux.ast.traversal.NodeVisitor;
import crux.ast.types.*;
import crux.ir.insts.*;

import java.util.*;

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

  private Instruction mBreakTarget = null;
  private Instruction mContinueTarget = null;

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
      if (last != null && last.end != null && !(last.end instanceof ReturnInst)) {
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
      GlobalDecl gd = new GlobalDecl(sym, IntegerConstant.get(mCurrentProgram, 0L));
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
        ArrayType arr = (ArrayType) type;
        long extent = arr.getExtent();
        long elemSize = 1L;
        size = extent * elemSize;
        IntegerConstant numElements = IntegerConstant.get(mCurrentProgram, size);
        GlobalDecl gd = new GlobalDecl(sym, numElements);
        mCurrentProgram.addGlobalVar(gd);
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
      NopInst nop = new NopInst();
      return new InstPair(nop, nop, mCurrentLocalVarMap.get(sym));
    }
    AddressVar addr = mCurrentFunction.getTempAddressVar(sym.getType());
    AddressAt addressAt = new AddressAt(addr, sym);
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
    Expression location = assignment.getLocation();
    if (location instanceof VariableAccess) {
      InstPair rhs = assignment.getValue().accept(this);
      Value rhsVal = rhs.value;
      if (!(rhsVal instanceof LocalVar)) {
        LocalVar temp = mCurrentFunction.getTempVar(rhsVal.getType());
        CopyInst copy = new CopyInst(temp, rhsVal);
        rhs.end.setNext(0, copy);
        rhs.end = copy;
        rhsVal = temp;
      }
      Symbol sym = ((VariableAccess) location).getSymbol();
      if (mCurrentLocalVarMap.containsKey(sym)) {
        LocalVar localVar = mCurrentLocalVarMap.get(sym);
        CopyInst copy = new CopyInst(localVar, rhsVal);
        rhs.end.setNext(0, copy);
        return new InstPair(rhs.start, copy, null);
      }

      AddressVar addr = mCurrentFunction.getTempAddressVar(sym.getType());
      AddressAt addressAt = new AddressAt(addr, sym);
      StoreInst store = new StoreInst((LocalVar) rhsVal, addr);
      rhs.end.setNext(0, addressAt);
      addressAt.setNext(0, store);
      return new InstPair(rhs.start, store, null);
    } else if (location instanceof ArrayAccess) {
      ArrayAccess arrayAccess = (ArrayAccess) location;
      InstPair indexPair = arrayAccess.getIndex().accept(this);
      InstPair rhs = assignment.getValue().accept(this);
      Value rhsVal = rhs.value;
      if (!(rhsVal instanceof LocalVar)) {
        LocalVar temp = mCurrentFunction.getTempVar(rhsVal.getType());
        CopyInst copy = new CopyInst(temp, rhsVal);
        rhs.end.setNext(0, copy);
        rhs.end = copy;
        rhsVal = temp;
      }
      Symbol sym = arrayAccess.getBase();
      AddressVar addr = mCurrentFunction.getTempAddressVar(sym.getType());
      AddressAt addressAt = new AddressAt(addr, sym, (LocalVar) indexPair.value);
      indexPair.end.setNext(0, rhs.start);
      rhs.end.setNext(0, addressAt);
      StoreInst store = new StoreInst((LocalVar) rhsVal, addr);
      addressAt.setNext(0, store);
      return new InstPair(indexPair.start, store,null);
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
      if (argPair == null) continue;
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
      return new InstPair(first.start, call, ret);
    } else {
      return new InstPair(call, call, ret);
    }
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
    if (operation.getOp() == OperationExpression.Operation.LOGIC_OR) {
      LocalVar result = mCurrentFunction.getTempVar(operation.getType());
      JumpInst jump = new JumpInst((LocalVar) lhs.value);
      lhs.end.setNext(0, jump);
      CopyInst setTrue = new CopyInst(result, BooleanConstant.get(mCurrentProgram, true));
      CopyInst setRhs = new CopyInst(result, (LocalVar) rhs.value);
      NopInst join = new NopInst();
      jump.setNext(1, setTrue);
      jump.setNext(0, rhs.start);
      setTrue.setNext(0, join);
      rhs.end.setNext(0, setRhs);
      setRhs.setNext(0, join);
      return new InstPair(lhs.start, join, result);
    }
    if (operation.getOp() == OperationExpression.Operation.LOGIC_AND) {
      LocalVar result = mCurrentFunction.getTempVar(operation.getType());
      JumpInst jump = new JumpInst((LocalVar) lhs.value);
      lhs.end.setNext(0, jump);
      CopyInst setFalse = new CopyInst(result, BooleanConstant.get(mCurrentProgram, false));
      CopyInst setRhs = new CopyInst(result, (LocalVar) rhs.value);
      NopInst join = new NopInst();
      jump.setNext(1, rhs.start);
      jump.setNext(0, setFalse);
      setFalse.setNext(0, join);
      rhs.end.setNext(0, setRhs);
      setRhs.setNext(0, join);
      return new InstPair(lhs.start, join, result);
    }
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
    AddressVar addr = mCurrentFunction.getTempAddressVar(access.getType());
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
    LocalVar cond = mCurrentFunction.getTempVar(new BoolType());
    BooleanConstant tConst = BooleanConstant.get(mCurrentProgram, true);
    CopyInst copy = new CopyInst(cond, tConst);
    JumpInst jump = new JumpInst(cond);
    copy.setNext(0, jump);
    jump.setNext(1, mBreakTarget);
    return new InstPair(copy, jump, null);
  }

  /**
   * Continue Node
   */
  @Override
  public InstPair visit(Continue cnt) {
    LocalVar cond = mCurrentFunction.getTempVar(new BoolType());
    BooleanConstant tConst = BooleanConstant.get(mCurrentProgram, true);
    CopyInst copy = new CopyInst(cond, tConst);
    JumpInst jump = new JumpInst(cond);
    copy.setNext(0, jump);
    jump.setNext(1, mContinueTarget);
    return new InstPair(copy, jump, null);
  }

  /**
   * Control Structures Make sure to correctly connect the branches and the join block
   */
  @Override
  public InstPair visit(IfElseBranch ifElseBranch) {
    InstPair cond = ifElseBranch.getCondition().accept(this);
    LocalVar condVal = (LocalVar) cond.value;
    JumpInst jump = new JumpInst(condVal);
    cond.end.setNext(0, jump);
    InstPair thenPair = ifElseBranch.getThenBlock().accept(this);
    if (thenPair == null) {
      NopInst nop = new NopInst();
      thenPair = new InstPair(nop, nop, null);
    }
    InstPair elsePair = null;
    if (ifElseBranch.getElseBlock() != null) {
      elsePair = ifElseBranch.getElseBlock().accept(this);
      if (elsePair == null) {
        NopInst nop = new NopInst();
        elsePair = new InstPair(nop, nop, null);
      }
    } else {
      NopInst elseNop = new NopInst();
      elsePair = new InstPair(elseNop, elseNop, null);
    }
    NopInst join = new NopInst();
    jump.setNext(1, thenPair.start);
    jump.setNext(0, elsePair.start);
    if (thenPair.end != null && !(thenPair.end instanceof ReturnInst)) {
      thenPair.end.setNext(0, join);
    }
    if (elsePair.end != null && !(elsePair.end instanceof ReturnInst)) {
      elsePair.end.setNext(0, join);
    }
    //return new InstPair(cond.start, join, null);
    Instruction endInstr = join;
    boolean thenFallsThrough = thenPair.end != null && !(thenPair.end instanceof ReturnInst);
    boolean elseFallsThrough = elsePair.end != null && !(elsePair.end instanceof ReturnInst);
    if (!thenFallsThrough && !elseFallsThrough) {
      endInstr = null;
    }
    return new InstPair(cond.start, endInstr, null);
  }

  /**
   * ForLoop Structures Make sure to correctly connect the loop condition to the body
   */
  @Override
  public InstPair visit(ForLoop forLoop) {
    Instruction oldBreak = mBreakTarget;
    Instruction oldContinue = mContinueTarget;
    InstPair initPair = null;
    if (forLoop.getInitialization() != null) {
      initPair = forLoop.getInitialization().accept(this);
    }
    if (initPair == null) {
      NopInst nop = new NopInst();
      initPair = new InstPair(nop, nop, null);
    }
    InstPair condPair = null;
    if (forLoop.getCondition() != null) {
      condPair = forLoop.getCondition().accept(this);
    }
    if (condPair == null) {
      NopInst nop = new NopInst();
      condPair = new InstPair(nop, nop, null);
    }
    LocalVar condVal;
    if (condPair.value == null) {
      condVal = mCurrentFunction.getTempVar(new BoolType());
      CopyInst cTrue = new CopyInst(condVal, BooleanConstant.get(mCurrentProgram, true));
      if (condPair.end != null) {
        condPair.end.setNext(0, cTrue);
      } else {
        condPair.start.setNext(0, cTrue);
      }
      condPair.end = cTrue;
    } else {
      condVal = (LocalVar) condPair.value;
    }
    JumpInst jump = new JumpInst(condVal);
    if (condPair.end != null) {
      condPair.end.setNext(0, jump);
    } else {
      condPair.start.setNext(0, jump);
    }
    NopInst exit = new NopInst();
    mBreakTarget = exit;
    mContinueTarget = condPair.start;
    InstPair bodyPair = null;
    if (forLoop.getBody() != null) {
      bodyPair = forLoop.getBody().accept(this);
    }
    if (bodyPair == null) {
      NopInst nop = new NopInst();
      bodyPair = new InstPair(nop, nop, null);
    }
    InstPair incPair = null;
    if (forLoop.getIncrement() != null) {
      incPair = forLoop.getIncrement().accept(this);
    }
    if (incPair ==  null) {
      NopInst nop = new NopInst();
      incPair = new InstPair(nop, nop, null);
    }
    if (initPair.end != null) initPair.end.setNext(0, condPair.start);
    jump.setNext(1, bodyPair.start);
    jump.setNext(0, exit);
    if (bodyPair.end != null) bodyPair.end.setNext(0, incPair.start);
    if (incPair.end != null) incPair.end.setNext(0, condPair.start);
    mBreakTarget = oldBreak;
    mContinueTarget = oldContinue;
    Instruction start = (initPair != null) ? initPair.start : condPair.start;
    Instruction endInstr = exit;
    if (bodyPair.end instanceof ReturnInst && forLoop.getCondition() == null) {
      endInstr = null;
    }
    return new InstPair(start, endInstr, null);
  }
}

