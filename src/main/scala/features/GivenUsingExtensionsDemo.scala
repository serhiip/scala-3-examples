package features

object GivenUsingExtensionsDemo:

  trait JsonLike[A]:
    def render(value: A): String

  object JsonLike:
    def apply[A](using instance: JsonLike[A]): JsonLike[A] = instance

  given JsonLike[Int] with
    def render(value: Int): String = value.toString

  given JsonLike[String] with
    def render(value: String): String = s"\"$value\""

  given JsonLike[Boolean] with
    def render(value: Boolean): String = if value then "true" else "false"

  given [A](using inner: JsonLike[A]): JsonLike[List[A]] with
    def render(value: List[A]): String = value.map(inner.render).mkString("[", ",", "]")

  extension [A](value: A)(using instance: JsonLike[A])
    def asJson: String = instance.render(value)

  extension (sentence: String)
    def wordCount: Int       = sentence.trim.split("\\s+").count(_.nonEmpty)
    def shout: String        = sentence.toUpperCase + "!"
    def wrapIn(c: Char): String = s"$c$sentence$c"

  def summarize[A: JsonLike](value: A): String =
    s"summary=${value.asJson} (type=${value.getClass.getSimpleName})"

  @main def runGivenUsingExtensionsDemo(): Unit =
    println(42.asJson)
    println("hello".asJson)
    println(List(1, 2, 3).asJson)
    println(List("a", "b").asJson)
    println(summarize(true))

    val sentence = "scala 3 givens and extensions"
    println(s"words : ${sentence.wordCount}")
    println(s"shout : ${sentence.shout}")
    println(s"wrap  : ${sentence.wrapIn('*')}")
