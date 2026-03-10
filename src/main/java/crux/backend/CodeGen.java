package crux.backend;

import crux.ast.SymbolTable.Symbol;
import crux.ast.types.BoolType;
import crux.ast.types.IntType;
import crux.ast.types.Type;
import crux.ir.*;
import crux.ir.insts.*;
import crux.printing.IRValueFormatter;
import org.antlr.v4.runtime.CodePointBuffer;

import java.util.*;

/**
 * Convert the CFG into Assembly Instructions
 */
public final class CodeGen extends InstVisitor {
  private final IRValueFormatter irFormat = new IRValueFormatter();
  private final Program p;
  private final CodePrinter out;
  private HashMap<Value, Integer> stackSlots;
  private int nextSlot;
  private Set<String> globalSymbols;
  private int tmpCounter = 0;

  public CodeGen(Program p) {
    this.p = p;
    out = new CodePrinter("a.s");
  }

  /**
   * It should allocate space for globals call genCode for each Function
   */
  public void genCode() {
    globalSymbols = new HashSet<>();
    Iterator<GlobalDecl> globals = p.getGlobals();
    while (globals.hasNext()) {
      GlobalDecl g = globals.next();
      Symbol sym = g.getSymbol();
      globalSymbols.add(sym.getName());
      long numElements = ((IntegerConstant)g.getNumElement()).getValue();
      long size = numElements * 8;
      out.printCode(".comm " + sym.getName() + ", " + size + ", 8");
    }
    int[] labelCounter = new int[]{0};
    Iterator<Function> func = p.getFunctions();
    while (func.hasNext()) {
      genCode(func.next(), labelCounter);
    }
    out.close();
  }

  private void allocateSlots(Function f) {
    HashSet<Instruction> visited = new HashSet<>();
    Stack<Instruction> work = new Stack<>();
    work.push(f.getStart());
    while (!work.isEmpty()) {
      Instruction inst = work.pop();
      if (visited.contains(inst)) continue;
      visited.add(inst);
      if (inst instanceof AddressAt) allocate(((AddressAt) inst).getDst());
      else if (inst instanceof BinaryOperator) allocate(((BinaryOperator) inst).getDst());
      else if (inst instanceof CompareInst) allocate(((CompareInst) inst).getDst());
      else if (inst instanceof CopyInst) allocate(((CopyInst) inst).getDstVar());
      else if (inst instanceof LoadInst) allocate(((LoadInst) inst).getDst());
      else if (inst instanceof CallInst) {
        CallInst c = (CallInst) inst;
        if (c.getDst() == null) {
          tmpCounter += 2;
          LocalVar dummyDst = new LocalVar(new IntType(), "t" + tmpCounter);
          allocate(dummyDst);
        }
        if (c.getDst() != null) {
          allocate(c.getDst());
        }
      }
      else if (inst instanceof UnaryNotInst) allocate(((UnaryNotInst) inst).getDst());

      for (int i = 0; i < inst.numNext(); i++) {
        work.push(inst.getNext(i));
      }
    }
  }

  private void allocate(Value v) {
    if (v == null) return;
    if (v instanceof IntegerConstant || v instanceof BooleanConstant) return;
    if (v instanceof LocalVar && globalSymbols.contains(((LocalVar)v).getName())) {
      //System.out.println("Global value: " + v + ", skipping stack slot");
      return;
    }
    //System.out.println("Allocating slot " + (nextSlot + 1) + " for Value: " + v);
    getSlot(v);
  }

  /**
   * Generate code for a function
   * count is an array of size 1 that holds the current label count (closest thing to pass by reference in Java)
   * See Function.assignLabels for more details
   */
  private void genCode(Function f, int[] count) {
    currLabelMap = f.assignLabels(count);
    stackSlots = new HashMap<>();
    nextSlot = 0;
    out.printCode(".globl " + f.getName());
    out.printLabel(f.getName() + ":");
    for (LocalVar param : f.getArguments()) {
      getSlot(param);
    }
    allocateSlots(f);
    int slots = nextSlot;
    //System.out.println("Slots # 1: " + slots);
    if (slots % 2 != 0) slots++;
    //System.out.println("Slots # 2: " + slots);
    out.printCode("enter $" + (slots * 8) + ", $0");
    String[] argRegs = {"%rdi", "%rsi", "%rdx", "%rcx", "%r8", "%r9"};
    List<LocalVar> args = f.getArguments();
    for (int i = 0; i < Math.min(args.size(), 6); i++) {
      String addr = stackAddr(args.get(i));
      out.printCode("movq " + argRegs[i] + ", " + addr);
    }
    Instruction start = f.getStart();
    Stack<Instruction> stack = new Stack<>();
    HashSet<Instruction> visited = new HashSet<>();
    stack.push(start);
    while (!stack.isEmpty()) {
      Instruction inst = stack.pop();
      if (visited.contains(inst)) {
        out.printCode("jmp " + currLabelMap.get(inst));
        continue;
      }
      visited.add(inst);
      if (currLabelMap.containsKey(inst)) {
        out.printLabel(currLabelMap.get(inst) + ":");
      }
      inst.accept(this);
      int numNext = inst.numNext();
      if (numNext == 2) {
        stack.push(inst.getNext(1));
        stack.push(inst.getNext(0));
      } else if (numNext == 1) {
        stack.push(inst.getNext(0));
      }
    }
    out.printCode("leave");
    out.printCode("ret");
  }

  private int getSlot(Value v) {
    if (!stackSlots.containsKey(v)) {
      stackSlots.put(v, ++nextSlot);
    }
    return stackSlots.get(v);
  }

  private String stackAddr(Value v) {
    if (v instanceof IntegerConstant) {
      IntegerConstant ic = (IntegerConstant)v;
      return "$" + ic.getValue();
    } else if (v instanceof BooleanConstant){
      BooleanConstant bc = (BooleanConstant)v;
      return bc.getValue() ? "$1" : "$0";
    } else if (v instanceof LocalVar) {
      String name = ((LocalVar)v).getName();
      //System.out.println("stackAddr called for " + v + ", isGlobal=" + globalSymbols.contains(name));
      if (globalSymbols.contains(name)) {
        return name + "@GOTPCREL(%rip)";
      } else {
        int slot = getSlot(v);
        return (-8 * slot) + "(%rbp)";
      }
    } else {
      int slot = getSlot(v);
      return (-8 * slot) + "(%rbp)";
    }
  }

  private void printInstructionInfo(Instruction i) {
    var info = String.format("/* %s */", i.format(irFormat));
    out.printCode(info);
  }

  private HashMap<Instruction, String> currLabelMap;

  private Value symToValue(Symbol sym) {
    for (Value v : stackSlots.keySet()) {
      if (v instanceof LocalVar && ((LocalVar) v).getName().equals(sym.getName())) {
        return v;
      }
    }
    return null;
  }

  public void visit(AddressAt i) {
    //printInstructionInfo(i);
    String dest = stackAddr(i.getDst());
    String baseName = i.getBase().getName();
    if (globalSymbols.contains(baseName)) {
      out.printCode("movq " + baseName + "@GOTPCREL(%rip), %r11");
    } else {
      Value localVal = symToValue(i.getBase());
      int slot = getSlot(localVal);
      out.printCode("leaq " + (-8 * slot) + "(%rbp), %r11");
    }
    if (i.getOffset() != null) {
      String offset = stackAddr(i.getOffset());
      out.printCode("movq " + offset + ", %r10");
      out.printCode("imulq $8, %r10");
      out.printCode("addq %r10, %r11");
    }
    out.printCode("movq %r11, " + dest);
  }

  public void visit(BinaryOperator i) {
    //printInstructionInfo(i);
    String left = stackAddr(i.getLeftOperand());
    String right = stackAddr(i.getRightOperand());
    String dest = stackAddr(i.getDst());
    switch (i.getOperator()) {
      case Add:
        out.printCode("movq " + left + ", %r10");
        out.printCode("addq " + right + ", %r10");
        out.printCode("movq %r10, " + dest);
        break;
      case Sub:
        out.printCode("movq " + left + ", %r10");
        out.printCode("subq " + right + ", %r10");
        out.printCode("movq %r10, " + dest);
        break;
      case Mul:
        out.printCode("movq " + left + ", %r10");
        out.printCode("imulq " + right + ", %r10");
        out.printCode("movq %r10, " + dest);
        break;
      case Div:
        out.printCode("movq " + left + ", %rax");
        out.printCode("cqto");
        out.printCode("idivq " + right);
        out.printCode("movq %rax, " + dest);
        break;
      default: throw new UnsupportedOperationException("Unknown operator: " + i.getOperator());
    }
  }

  public void visit(CompareInst i) {
    //printInstructionInfo(i);
    String left = stackAddr(i.getLeftOperand());
    String right = stackAddr(i.getRightOperand());
    String dest = stackAddr(i.getDst());
    out.printCode("movq $0, %rax");
    out.printCode("movq $1, %r10");
    out.printCode("movq " + left + ", %r11");
    out.printCode("cmp " + right + ", %r11");
    switch (i.getPredicate()) {
      case GE: out.printCode("cmovge %r10, %rax"); break;
      case GT: out.printCode("cmovg %r10, %rax"); break;
      case LE: out.printCode("cmovle %r10, %rax"); break;
      case LT: out.printCode("cmovl %r10, %rax"); break;
      case EQ: out.printCode("cmove %r10, %rax"); break;
      case NE: out.printCode("cmovne %r10, %rax"); break;
    }
    out.printCode("movq %rax, " + dest);
  }

  public void visit(CopyInst i) {
    //printInstructionInfo(i);
    String src = stackAddr(i.getSrcValue());
    String dest = stackAddr(i.getDstVar());
    out.printCode("movq " + src + ", %r10");
    out.printCode("movq %r10, " + dest);
  }

  public void visit(JumpInst i) {
    //printInstructionInfo(i);
    Instruction target = i.getNext(0);
    String label = currLabelMap.get(target);
    if (i.getPredicate() != null) {
      String cond = stackAddr(i.getPredicate());
      out.printCode("movq " + cond + ", %r10");
      out.printCode("cmp $1, %r10");
      out.printCode("je " + label);
    } else {
      out.printCode("jmp " + label);
    }
    /*printInstructionInfo(i);
    if (i.getPredicate() != null) {
      String cond = stackAddr(i.getPredicate());
      Instruction trueTarget = i.getNext(0);
      Instruction falseTarget = i.getNext(1);
      String trueLabel = currLabelMap.get(trueTarget);
      String falseLabel = currLabelMap.get(falseTarget);
      out.printCode("movq " + cond + ", %r10");
      out.printCode("cmp $1, %r10");
      if (trueLabel != null) out.printCode("je " + trueLabel);
      if (falseLabel != null) out.printCode("jmp " + falseLabel);
    } else {
      Instruction target = i.getNext(0);
      String label = currLabelMap.get(target);
      if (label != null) out.printCode("jmp " + label);
    }*/
  }

  public void visit(LoadInst i) {
  //printInstructionInfo(i);
  String addr = stackAddr(i.getSrcAddress());
  String dest = stackAddr(i.getDst());
  if (globalSymbols.contains(addr)) {
    out.printCode("movq " + addr + ", %r10");
  } else {
    out.printCode("movq " + addr + ", %r10");
    out.printCode("movq 0(%r10), %r10");
  }
  out.printCode("movq %r10, " + dest);
  }

  public void visit(NopInst i) {
    out.printCode("nop");
  }

  public void visit(StoreInst i) {
    //printInstructionInfo(i);
    String src = stackAddr(i.getSrcValue());
    String dest = stackAddr(i.getDestAddress());
    if (globalSymbols.contains(dest)) {
      out.printCode("movq " + src + ", " + dest);
    } else {
      out.printCode("movq " + src + ", %r10");
      out.printCode("movq " + dest + ", %r11");
      out.printCode("movq %r10, 0(%r11)");
    }
  }

  public void visit(ReturnInst i) {
    //printInstructionInfo(i);
    if (i.getReturnValue() != null) {
      String ret = stackAddr(i.getReturnValue());
      out.printCode("movq " + ret + ", %rax");
    }
  }

  public void visit(CallInst i) {
    //printInstructionInfo(i);
    String[] argRegs = {"%rdi", "%rsi", "%rdx", "%rcx", "%r8", "%r9"};
    List<LocalVar> params = i.getParams();
    int n = params.size();
    for (int j = 0; j < Math.min(6, n); j++) {
      String arg = stackAddr(params.get(j));
      out.printCode("movq " + arg + ", " + argRegs[j]);
    }
    for (int j = n - 1; j >= 6; j--) {
      String arg = stackAddr(params.get(j));
      out.printCode("movq " + arg + ", %r10");
      out.printCode("pushq %r10");
    }
    out.printCode("call " + i.getCallee().getName());
    if (n > 6) {
      out.printCode("addq $" + (8 * (n - 6)) + ", %rsp");
    }
    if (i.getDst() != null) {
      String dest = stackAddr(i.getDst());
      out.printCode("movq %rax, " + dest);
    }
  }

  public void visit(UnaryNotInst i) {
    //printInstructionInfo(i);
    String src = stackAddr(i.getInner());
    String dest = stackAddr(i.getDst());
    out.printCode("movq " + src + ", %r10");
    out.printCode("cmp $0, %r10");
    out.printCode("sete %al");
    out.printCode("movzbq %al, %r10");
    out.printCode("movq %r10, " + dest);
  }
}
