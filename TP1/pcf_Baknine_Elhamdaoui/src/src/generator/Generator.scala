package generator

import ast.*
import Ins.*

object Generator:
  def gen(t: ATerm): Code = t match
    case ATerm.Number(n) => List(Ldi(n))

    case ATerm.BinaryExpression(op, a, b) =>
      val i = op match
        case Op.Plus     => Add
        case Op.Minus    => Sub
        case Op.Multiply => Mul
        case Op.Divide   => Div
      gen(a) ::: Push :: gen(b) ::: List(i)

    case ATerm.IfZ(c, a, b) => gen(c) ::: List(Test(gen(a), gen(b)))

    case ATerm.Var(_, i) => List(Search(i))

    case ATerm.Let(_, v, body) =>
      gen(v) ::: Pushenv :: Extend :: gen(body) ::: List(Popenv)

    case ATerm.Fun(_, body) => List(Mkclos(gen(body) ::: List(Return)))

    case ATerm.App(f, a) => gen(f) ::: Push :: gen(a) ::: List(Apply)

    case ATerm.FixFun(_, _, body) => List(Mkfixclos(gen(body) ::: List(Return)))