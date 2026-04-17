package features

import cats.Functor
import cats.syntax.all.*
import cats.data.EitherT

object TypeLambdasDemo:

  type ErrorOr = [A] =>> Either[String, A]

  type StringMap = [V] =>> Map[String, V]

  def describeSize[F[_]: Functor](fa: F[List[Int]]): F[String] =
    fa.map(list => s"list of size ${list.size}")

  @main def runTypeLambdasDemo(): Unit =
    val success: ErrorOr[List[Int]] = Right(List(1, 2, 3, 4))
    val failure: ErrorOr[List[Int]] = Left("nothing here")
    val scores: StringMap[List[Int]] = Map("alice" -> List(10, 20), "bob" -> List.empty)
    
    EitherT.apply[[A] =>> Either[String, A], Int, Float](42.asLeft.asRight)

    println(s"success     : ${describeSize(success)}")
    println(s"failure     : ${describeSize(failure)}")
    println(s"scores      : ${describeSize(scores)}")
