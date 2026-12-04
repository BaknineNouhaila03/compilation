package parser

import java.io.InputStream
import ast.Exp

object AbstractParser:
  def analyze(verbose: Boolean, in: InputStream): Exp =
    val concreteTree = ConcreteParser.analyze(in)
    val visitor = new ASTVisitor
    val term = visitor.visit(concreteTree).asInstanceOf[Exp]
    if verbose then println(s"AST: $term")
    term

