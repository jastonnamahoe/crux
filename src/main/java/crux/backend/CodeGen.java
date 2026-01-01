package crux.backend;

import crux.ast.SymbolTable.Symbol;
import crux.ir.*;
import crux.ir.insts.*;
import crux.printing.IRValueFormatter;

import java.util.*;

/**
 * Convert the CFG into Assembly Instructions
 */
public final class CodeGen extends InstVisitor {
  private final IRValueFormatter irFormat = new IRValueFormatter();
  private final Program p;
  private final CodePrinter out;

  public CodeGen(Program p) {
    this.p = p;
    out = new CodePrinter("a.s");
  }

  /**
   * It should allocate space for globals call genCode for each Function
   */
  public void genCode() {
    // Code here
    out.close();
  }

  /**
   * Generate code for a function
   * count is an array of size 1 that holds the current label count (closest thing to pass by reference in Java)
   * See Function.assignLabels for more details
   */
  private void genCode(Function f, int[] count) {
    currLabelMap = f.assignLabels(count);
    // Code here
  }

  private void printInstructionInfo(Instruction i) {
    var info = String.format("/* %s */", i.format(irFormat));
    out.printCode(info);
  }

  private HashMap<Instruction, String> currLabelMap;

  public void visit(AddressAt i) {}

  public void visit(BinaryOperator i) {}

  public void visit(CompareInst i) {}

  public void visit(CopyInst i) {}

  public void visit(JumpInst i) {}

  public void visit(LoadInst i) {}

  public void visit(NopInst i) {}

  public void visit(StoreInst i) {}

  public void visit(ReturnInst i) {}

  public void visit(CallInst i) {}

  public void visit(UnaryNotInst i) {}
}
