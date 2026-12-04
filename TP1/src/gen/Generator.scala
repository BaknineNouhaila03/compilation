
package gen

import ast.Exp
import ast.Exp.*
import ast.Op
import ast.Op.*
import vm.Code
import vm.Ins.*

object Generator:

  def gen(term: Exp): Code = term match

    // Integer constant
    case Number(n) =>
      List(Ldi(n))

    // Arithmetic expressions
    case BinaryExpression(Plus, e1, e2) =>
      gen(e1) ::: List(Push) ::: gen(e2) ::: List(Add)

    case BinaryExpression(Minus, e1, e2) =>
      gen(e1) ::: List(Push) ::: gen(e2) ::: List(Sub)

    case BinaryExpression(Multiply, e1, e2) =>
      gen(e1) ::: List(Push) ::: gen(e2) ::: List(Mul)

    case BinaryExpression(Divide, e1, e2) =>
      gen(e1) ::: List(Push) ::: gen(e2) ::: List(Div)

    // Conditional: ifz test then e1 else e2
    case IfZ(test, e1, e2) =>
      gen(test) ::: List(Test(gen(e1), gen(e2)))

    // Not supported in this first part of the TP
    case _ =>
      throw new Exception(s"Unsupported expression: $term")
