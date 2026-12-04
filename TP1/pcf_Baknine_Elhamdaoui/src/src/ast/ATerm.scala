package ast

enum ATerm:
  case Number(value: Int)
  case BinaryExpression(op: Op, e1: ATerm, e2: ATerm)
  case IfZ(test: ATerm, e1: ATerm, e2: ATerm)
  case Var(name: String, index: Int)          // indice de De Bruijn
  case Let(name: String, value: ATerm, body: ATerm)
  case Fun(param: String, body: ATerm)
  case App(function: ATerm, arg: ATerm)
  case FixFun(name: String, param: String, body: ATerm)  // piste noire