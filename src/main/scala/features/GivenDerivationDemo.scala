package features

import scala.compiletime.{constValue, erasedValue, summonInline}
import scala.deriving.Mirror

object GivenDerivationDemo:

  trait Show[A]:
    def show(value: A): String

  object Show:
    def apply[A](using instance: Show[A]): Show[A] = instance

    given Show[String] with
      def show(value: String): String = s"\"$value\""

    given Show[Int] with
      def show(value: Int): String = value.toString

    given Show[Double] with
      def show(value: Double): String = value.toString

    given Show[Boolean] with
      def show(value: Boolean): String = value.toString

    given [A](using inner: Show[A]): Show[List[A]] with
      def show(value: List[A]): String = value.map(inner.show).mkString("[", ", ", "]")

    given [A](using inner: Show[A]): Show[Option[A]] with
      def show(value: Option[A]): String = value match
        case Some(v) => s"Some(${inner.show(v)})"
        case None    => "None"

    inline given derived[A](using mirror: Mirror.Of[A]): Show[A] =
      inline mirror match
        case product: Mirror.ProductOf[A] => productShow[A](using product)
        case sum: Mirror.SumOf[A]         => sumShow[A](using sum)

    final class ProductShow[A](typeName: String, labels: List[String], shows: List[Show[?]]) extends Show[A]:
      def show(value: A): String =
        val fields = value.asInstanceOf[Product].productIterator.toList
        val pairs  = labels.zip(fields).zip(shows).map { case ((label, field), instance) =>
          s"$label=${instance.asInstanceOf[Show[Any]].show(field)}"
        }
        pairs.mkString(s"$typeName(", ", ", ")")

    final class SumShow[A](shows: List[Show[?]], mirror: Mirror.SumOf[A]) extends Show[A]:
      def show(value: A): String =
        val ordinal = mirror.ordinal(value)
        shows(ordinal).asInstanceOf[Show[Any]].show(value)

    private inline def productShow[A](using mirror: Mirror.ProductOf[A]): Show[A] =
      ProductShow[A](
        typeName = constValue[mirror.MirroredLabel],
        labels = labelsOf[mirror.MirroredElemLabels],
        shows = showsOf[mirror.MirroredElemTypes]
      )

    private inline def sumShow[A](using mirror: Mirror.SumOf[A]): Show[A] =
      SumShow[A](showsOf[mirror.MirroredElemTypes], mirror)

    private inline def labelsOf[T <: Tuple]: List[String] =
      inline erasedValue[T] match
        case _: EmptyTuple => Nil
        case _: (h *: t)   => constValue[h].asInstanceOf[String] :: labelsOf[t]

    private inline def showsOf[T <: Tuple]: List[Show[?]] =
      inline erasedValue[T] match
        case _: EmptyTuple => Nil
        case _: (h *: t)   => summonInline[Show[h]] :: showsOf[t]

  extension [A](value: A)(using instance: Show[A])
    def show: String = instance.show(value)

  final case class Address(street: String, zip: String) derives Show
  final case class Person(name: String, age: Int, address: Address, tags: List[String]) derives Show

  enum Role derives Show:
    case Admin(permissions: List[String])
    case Guest(since: Int)
    case Anonymous

  @main def runGivenDerivationDemo(): Unit =
    val person = Person(
      name    = "Ada",
      age     = 36,
      address = Address("1 Analytical Engine St", "00001"),
      tags    = List("pioneer", "mathematician")
    )
    println(person.show)

    val roles: List[Role] = List(
      Role.Admin(List("read", "write")),
      Role.Guest(2026),
      Role.Anonymous
    )
    roles.foreach(role => println(role.show))
