package ast


enum Exp:
  case Number(value: Int)
  case App(function: Exp, arg: Exp)
  case BinaryExpression(op: Op, exp1: Exp, exp2: Exp)
  case Fun(param: String, body: Exp)
  case IfZ(test: Exp, exp1: Exp, exp2: Exp)
  case Var(name: String)
  case Let(name: String, value: Exp, body: Exp)
  case Fix(name: String, body: Exp) // nouveau


enum ATerm :
  case Number(value: Int)
  case App(function: ATerm, arg: ATerm)
  case BinaryExpression(op: Op, exp1: ATerm, exp2: ATerm)
  case Fun(param: String, body: ATerm)
  case IfZ(test: ATerm, exp1: ATerm, exp2: ATerm)
  case Var(name: String, index: Int)
  case Let(name: String, value: ATerm, body: ATerm)
  case Fix(name: String, body: ATerm)

enum Op:
  case Plus, Minus, Multiply, Divide


object Op:
  def parse(op: String): Op = op match { 
    case "+" => Plus
    case "-" => Minus
    case "*" => Multiply
    case "/" => Divide
    case other => throw new IllegalArgumentException(s"Unknown operator: $other")
  }

