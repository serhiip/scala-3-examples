package features

import cats.Applicative
import cats.data.{NonEmptyChain, Validated, ValidatedNec}
import cats.syntax.all.*

object ValidatedSemigroupDemo:

  final case class User(name: String, age: Int, email: String)

  type V[A] = ValidatedNec[String, A]

  private def validateName(raw: String): V[String] =
    Validated.condNec(raw.trim.nonEmpty, raw, "name must not be blank")

  private def validateAge(raw: Int): V[Int] =
    Validated.condNec(raw >= 0, raw, s"age must be non-negative, got $raw")

  private def validateEmail(raw: String): V[String] =
    Validated.condNec(raw.contains('@'), raw, s"'$raw' is not a valid email")

  def validate(name: String, age: Int, email: String): V[User] =
    Applicative[V]
      .pure(User.apply.curried)
      .ap(validateName(name))
      .ap(validateAge(age))
      .ap(validateEmail(email))

  def validate2(name: String, age: Int, email: String): V[User] =
    User.apply.curried.pure[V] <*> validateName(name) <*> validateAge(age) <*> validateEmail(email)

  @main def runValidatedSemigroupDemo(): Unit =
    val ok       = validate("Ada", 36, "ada@lovelace.dev")
    val bad      = validate("", -3, "not-an-email")
    val ok2      = validate2("Grace", 85, "grace@hopper.dev")
    val bad2     = validate2("", -1, "nope")
    val chained  = validateName("").combine(validateName(" ")).combine(validateEmail("oops"))

    println(s"ok      : $ok")
    println(s"bad     : $bad")
    println(s"ok2     : $ok2")
    println(s"bad2    : $bad2")
    println(s"chained : $chained")

    val inferred: Validated[NonEmptyChain[String], String] = chained
    println(s"inferred: $inferred")
