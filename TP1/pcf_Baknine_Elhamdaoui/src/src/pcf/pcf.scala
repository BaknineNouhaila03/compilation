package pcf

import ast.*
import evaluator.{Evaluator, Value as EValue}
import generator.{Code, Generator}
import parser.AbstractParser
import typer.{Typer, Type}
import vm.{VM, Value as VMValue}
import java.io.{FileInputStream, InputStream}

object pcf:
  def main(args: Array[String]): Unit =
    val (in, _) =
      if args.length == 0 || args(0).charAt(0) == '-'
      then (System.in, None)
      else (new FileInputStream(args(0)), Some(args(0)))
    val verbose = args.length == 0 || args.contains("-v")
    if args.contains("-i") then println(s"==> ${interpret(in)}")
    else compile(verbose, in)

  def analyze(in: InputStream): (Exp, Type) =
    val exp = AbstractParser.analyze(in)
    (exp, Typer.eval(exp, Map()))

  def interpret(in: InputStream): String =
    val (exp, a) = analyze(in)
    s"${Evaluator.eval(exp)}:$a"

  def compile(verbose: Boolean, in: InputStream): Unit =
    val (exp, _) = analyze(in)
    val aterm = Annotator.annotate(exp)
    if verbose then println(s"Annotated: $aterm")
    val code = Generator.gen(aterm)
    if verbose then println(s"Code: $code")
    if !check(verbose, exp, code) then throw Exception("Implementation Error")
    println("OK: l'interpréteur et la VM donnent le même résultat")

  def check(verbose: Boolean, exp: Exp, code: Code): Boolean =
    val v1 = Evaluator.eval(exp)
    if verbose then println(s"==> $v1")
    val v2 = VM.execute(code)
    if verbose then println(s"VM> $v2")
    (v1, v2) match
      case (EValue.IntVal(a), VMValue.IntVal(b)) => a == b
      case (EValue.Closure(_, _, _), VMValue.Closure(_, _) | VMValue.RecClosure(_, _)) => true
      case _ => false