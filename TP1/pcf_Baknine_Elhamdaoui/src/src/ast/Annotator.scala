package ast

class AnnotationException(msg: String) extends Exception(msg)

object Annotator:
  def annotate(exp: Exp, env: List[String] = Nil): ATerm = exp match
    case Exp.Number(n) => ATerm.Number(n)
    case Exp.Var(x) =>
      val i = env.indexOf(x)
      if i < 0 then throw AnnotationException(s"Unbound variable: $x")
      ATerm.Var(x, i)
    case Exp.BinaryExpression(op, a, b) =>
      ATerm.BinaryExpression(op, annotate(a, env), annotate(b, env))
    case Exp.IfZ(t, a, b) =>
      ATerm.IfZ(annotate(t, env), annotate(a, env), annotate(b, env))
    case Exp.Let(x, v, body) =>
      ATerm.Let(x, annotate(v, env), annotate(body, x :: env))
    case Exp.Fun(x, body) =>
      ATerm.Fun(x, annotate(body, x :: env))
    case Exp.App(f, a) =>
      ATerm.App(annotate(f, env), annotate(a, env))
    // piste noire : fix f (fun x -> b)  ==>  FixFun
    case Exp.Fix(f, Exp.Fun(x, b)) =>
      ATerm.FixFun(f, x, annotate(b, x :: f :: env))
    case Exp.Fix(f, _) =>
      throw AnnotationException(s"fix $f: body must be a function (not compilable)")