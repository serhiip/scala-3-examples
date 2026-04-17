package features

object EnumsDemo:

  enum Direction:
    case North, East, South, West

    def turnRight: Direction = this match
      case North => East
      case East  => South
      case South => West
      case West  => North

  enum HttpStatus(val code: Int, val reason: String):
    case Ok              extends HttpStatus(200, "OK")
    case NotFound        extends HttpStatus(404, "Not Found")
    case InternalError   extends HttpStatus(500, "Internal Server Error")

    def isSuccess: Boolean = code >= 200 && code < 300

  enum Shape:
    case Circle(radius: Double)
    case Rectangle(width: Double, height: Double)
    case Triangle(base: Double, height: Double)

    def area: Double = this match
      case Circle(r)          => math.Pi * r * r
      case Rectangle(w, h)    => w * h
      case Triangle(b, h)     => 0.5 * b * h

  enum Tree[+A]:
    case Leaf
    case Node(value: A, left: Tree[A], right: Tree[A])

    def size: Int = this match
      case Leaf             => 0
      case Node(_, l, r)    => 1 + l.size + r.size

  @main def runEnumsDemo(): Unit =
    println(s"values          : ${Direction.values.toList}")
    println(s"turn right from North twice: ${Direction.North.turnRight.turnRight}")

    HttpStatus.values.foreach: status =>
      println(s"${status.code} ${status.reason} success=${status.isSuccess}")

    val shapes: List[Shape] = List(Shape.Circle(2.0), Shape.Rectangle(3, 4), Shape.Triangle(5, 6))
    shapes.foreach(s => println(f"${s}%-35s area=${s.area}%.2f"))

    val tree: Tree[Int] = Tree.Node(1, Tree.Node(2, Tree.Leaf, Tree.Leaf), Tree.Node(3, Tree.Leaf, Tree.Leaf))
    println(s"tree size       : ${tree.size}")
