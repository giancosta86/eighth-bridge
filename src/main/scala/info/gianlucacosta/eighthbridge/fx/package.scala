package info.gianlucacosta.eighthbridge

import info.gianlucacosta.eighthbridge.core.Graph
import info.gianlucacosta.eighthbridge.core.facets.{HasSelected, HasSelectedSettable}
import info.gianlucacosta.eighthbridge.fx.Delta2D._
import info.gianlucacosta.eighthbridge.fx.facets.HasCenterSettable
import info.gianlucacosta.helios.facets.Facet
import info.gianlucacosta.helios.fx.Includes.extendPoint2D
import info.gianlucacosta.helios.reflection._

package object fx {
  type VisualGraph =
    Graph[VisualVertex, VisualLink]

  implicit class VisualGraphExtensions(self: VisualGraph) {
    def selectedVertexes: Set[VisualVertex] =
      self.vertexes.filter(vertex =>
        vertex
          .safeAs[HasSelected]
          .exists(_.selected)
      )

    def selectedLinks: Set[VisualLink] =
      self.links.filter(link =>
        link
          .safeAs[HasSelected]
          .exists(_.selected)
      )

    def selectionEmpty: Boolean =
      self.selectedVertexes.isEmpty && selectedLinks.isEmpty


    def selectAll: VisualGraph =
      self.setSelection(
        self.vertexes,
        self.links
      )

    def deselectAll: VisualGraph =
      self.setSelection(
        Set(),
        Set()
      )

    def setSelection(
                      selectedVertexes: Set[VisualVertex],
                      selectedLinks: Set[VisualLink]
                    ): VisualGraph = {
      val updatedVertexes: Set[VisualVertex] =
        self.vertexes.map(vertex =>
          vertex
            .asInstanceOf[VisualVertex with HasSelectedSettable]
            .setSelected(
              selectedVertexes.contains(vertex)
            )
        )

      val updatedLinks: Set[VisualLink] =
        self.links.map(link =>
          link
            .asInstanceOf[VisualLink with HasSelectedSettable]
            .setSelected(
              selectedLinks.contains(link)
            )
        )

      self
        .updateVertexes(updatedVertexes)
        .updateLinks(updatedLinks)
    }

    def moveSelectedVertexesBy(delta: Delta2D): VisualGraph = {
      val movedVertexes: Set[VisualVertex] =
        self.selectedVertexes.map(vertex =>
          vertex
            .asInstanceOf[VisualVertex with HasCenterSettable]
            .setCenter(
              (vertex.center + delta).nonNegative
            )
        )

      self.updateVertexes(movedVertexes)
    }
  }
}
