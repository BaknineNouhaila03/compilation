package generator

type Code = List[Ins]

enum Ins:
  case Push
  case Ldi(n: Int)
  case Add, Sub, Mul, Div
  case Test(i: Code, j: Code)
  // piste bleue
  case Search(n: Int)   // a := e(n)
  case Extend           // e := a :: e
  case Pushenv          // s := e :: s
  case Popenv           // e := tête de s (dépilée)
  // piste rouge
  case Mkclos(c: Code)  // a := Closure(c, e)
  case Apply
  case Return
  // piste noire
  case Mkfixclos(c: Code) // a := RecClosure(c, e)