package info.gianlucacosta.eighthbridge.fx.controllers.creation

import info.gianlucacosta.eighthbridge.core.facets.HasName
import info.gianlucacosta.eighthbridge.fx.{GraphCanvasController, VisualVertex}
import scalafx.geometry.Point2D

trait CreateVertexWithName
  extends GraphCanvasController {
  /**
   * The first index used when creating vertexes
   */
  protected val firstNameIndex =
    1

  override def addVertex(center: Point2D): Unit = {
    val existingNames: Set[String] =
      graph
        .vertexes
        .collect {
          case vertexWithName: VisualVertex with HasName =>
            vertexWithName.name
        }

    var currentIndex =
      firstNameIndex

    while (true) {
      val currentName =
        getVertexName(currentIndex)

      if (!existingNames.contains(currentName)) {
        val newVertex =
          createNamedVertex(center, currentName)

        graph =
          graph.addVertex(
            newVertex
          )

        return
      }

      currentIndex +=
        1
    }
  }

  /**
   * Given a vertex index, returns the vertex name
   *
   * @param index
   * @return
   */
  protected def getVertexName(index: Int): String =
    s"V${index}"

  /**
   * Actually instantiate the vertex
   *
   * @param center
   * @param name
   * @return
   */
  protected def createNamedVertex(center: Point2D, name: String): VisualVertex with HasName
}
