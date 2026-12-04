package vm

import generator.Ins
import Ins.*
import Value.*

import scala.annotation.tailrec

enum Value:
  case IntVal(n: Int)
  case Closure(c: List[Ins], e: List[Value])
  case RecClosure(c: List[Ins], e: List[Value])   // fermeture réflexive

type Env = List[Value]
// Adresse de retour empilée par Apply (évite d'empiler un List[Ins] ambigu avec Env)
case class Ret(c: List[Ins], e: Env)

type Elem = Value | Env | Ret

object VM:
  def execute(c: List[Ins]): Value =
    execute(IntVal(0), List(), List(), c)

  @tailrec
  def execute(a: Value, s: List[Elem], e: Env, c: List[Ins]): Value = (a, s, e, c) match
    case (_, _, _, List()) => a
    case (_, _, _, Push :: c) => execute(a, a :: s, e, c)
    case (_, _, _, Ldi(n) :: c) => execute(IntVal(n), s, e, c)
    case (IntVal(n), (m: Value) :: s, _, Add :: c) => (m: @unchecked) match
      case IntVal(m) => execute(IntVal(m + n), s, e, c)
    case (IntVal(n), (m: Value) :: s, _, Sub :: c) => (m: @unchecked) match
      case IntVal(m) => execute(IntVal(m - n), s, e, c)
    case (IntVal(n), (m: Value) :: s, _, Mul :: c) => (m: @unchecked) match
      case IntVal(m) => execute(IntVal(m * n), s, e, c)
    case (IntVal(n), (m: Value) :: s, _, Div :: c) => (m: @unchecked) match
      case IntVal(m) => execute(IntVal(m / n), s, e, c)
    case (IntVal(0), _, _, Test(i, _) :: c) => execute(a, s, e, i ::: c)
    case (IntVal(_), _, _, Test(_, j) :: c) => execute(a, s, e, j ::: c)

    // --- piste bleue ---
    case (_, _, _, Search(n) :: c) => execute(e(n), s, e, c)
    case (_, _, _, Extend :: c)    => execute(a, s, a :: e, c)
    case (_, _, _, Pushenv :: c)   => execute(a, e :: s, e, c)
    case (_, _, _, Popenv :: c)    =>
      execute(a, s.tail, s.head.asInstanceOf[Env], c)

    // --- piste rouge ---
    case (_, _, _, Mkclos(code) :: c)    => execute(Closure(code, e), s, e, c)
    case (_, Closure(code, ce) :: s, _, Apply :: c) =>
      execute(a, Ret(c, e) :: s, a :: ce, code)
    case (_, _, _, Return :: _) =>
      val Ret(c2, e2) = s.head.asInstanceOf[Ret]
      execute(a, s.tail, e2, c2)

    // --- piste noire ---
    case (_, _, _, Mkfixclos(code) :: c) => execute(RecClosure(code, e), s, e, c)
    case (_, (rc @ RecClosure(code, ce)) :: s, _, Apply :: c) =>
      execute(a, Ret(c, e) :: s, a :: rc :: ce, code)

    case state => throw Exception(s"unexpected VM state $state")

@main
def test(): Unit =
  println(VM.execute(List(Ldi(1), Push, Ldi(2), Add, Test(List(Ldi(1)), List(Ldi(2))))))