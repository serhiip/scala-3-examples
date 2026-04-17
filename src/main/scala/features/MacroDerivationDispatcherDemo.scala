package features

import cats.effect.{IO, IOApp}
import cats.syntax.all.*

import io.github.serhiip.constellations.Dispatcher
import io.github.serhiip.constellations.common.{FunctionCall, Struct, Value}
import io.github.serhiip.constellations.dispatcher.ValueEncoder

object MacroDerivationDispatcherDemo extends IOApp.Simple:

  final case class WeatherReport(city: String, temperatureC: Double, condition: String) derives ValueEncoder

  trait Calculator[F[_]]:
    /** Add two numbers. */
    def add(a: Int, b: Int): F[Int]

    /** Multiply two numbers. */
    def multiply(a: Int, b: Int): F[Int]

  trait WeatherService[F[_]]:
    /** Look up the current weather in a city. */
    def getWeather(city: String): F[WeatherReport]

    /** Greet someone with an optional honorific. */
    def greet(name: String, title: Option[String]): F[String]

  final class CalculatorLive[F[_]: cats.Applicative] extends Calculator[F]:
    def add(a: Int, b: Int): F[Int]      = (a + b).pure[F]
    def multiply(a: Int, b: Int): F[Int] = (a * b).pure[F]

  final class WeatherServiceLive[F[_]: cats.Applicative] extends WeatherService[F]:
    def getWeather(city: String): F[WeatherReport] =
      WeatherReport(city, 21.5, "Sunny").pure[F]

    def greet(name: String, title: Option[String]): F[String] =
      title.fold(s"Hello, $name!")(t => s"Hello, $t $name!").pure[F]

  def run: IO[Unit] =
    val dispatcher: Dispatcher[IO] =
      Dispatcher.generate[IO](CalculatorLive[IO](), WeatherServiceLive[IO]())

    val calls: List[FunctionCall] = List(
      FunctionCall("Calculator_add",             Struct("a" -> Value.number(5),  "b" -> Value.number(3))),
      FunctionCall("Calculator_multiply",        Struct("a" -> Value.number(4),  "b" -> Value.number(6))),
      FunctionCall("WeatherService_get_weather", Struct("city" -> Value.string("Kyiv"))),
      FunctionCall("WeatherService_greet",       Struct("name" -> Value.string("Ada"), "title" -> Value.string("Lady"))),
      FunctionCall("WeatherService_greet",       Struct("name" -> Value.string("World")))
    )

    for
      _     <- IO.println("== function declarations generated at compile-time ==")
      decls <- dispatcher.getFunctionDeclarations
      _     <- decls.traverse_(d => IO.println(s"- ${d.name} ${d.parameters.fold("")(_.toString)}"))
      _     <- IO.println("\n== dispatching ==")
      _     <- calls.traverse_(dispatchAndPrint(dispatcher, _))
    yield ()

  private def dispatchAndPrint(dispatcher: Dispatcher[IO], call: FunctionCall): IO[Unit] =
    dispatcher.dispatch(call).flatMap {
      case Dispatcher.Result.Response(response) => IO.println(s"${call.name} -> ${response.response}")
      case Dispatcher.Result.HumanInTheLoop     => IO.println(s"${call.name} -> human-in-the-loop")
    }
