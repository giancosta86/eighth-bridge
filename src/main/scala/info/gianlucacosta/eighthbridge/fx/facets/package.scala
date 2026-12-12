package info.gianlucacosta.eighthbridge.fx

import info.gianlucacosta.eighthbridge.core.{Graph, Link, Vertex}
import info.gianlucacosta.helios.facets.SettableFacet._

package object facets {
  //TODO! Move this to EighthBridge's core!
  implicit class GraphExtensions[SourceV <: Vertex, SourceL <: Link](
     self: Graph[SourceV, SourceL]
   ) {
    def mapWithFacetsTo[TargetV <: Vertex, TargetL <: Link](
       targetGraph: Graph[TargetV, TargetL],
       targetVertexCreator: (SourceV) => TargetV,
       targetLinkCreator: (SourceV, SourceV, SourceL) => TargetL
     ): Graph[TargetV, TargetL] = {
      require(targetGraph.isDirected == self.isDirected)

      require(targetGraph.isEmpty)

      var result =
        targetGraph

      var targetVertexBySourceVertex: Map[SourceV, TargetV] =
        Map()

      self.vertexes.foreach(sourceVertex => {
        val targetVertex =
          targetVertexCreator(sourceVertex)
            .copyFacetsFrom(sourceVertex)

        targetVertexBySourceVertex +=
          sourceVertex -> targetVertex

        result =
          result.addVertex(targetVertex)
      })

      self.links.foreach(sourceLink => {
        val (firstSourceAnchor, secondSourceAnchor): (SourceV, SourceV) =
          self.anchorsByLink(sourceLink).toPair

        val targetAnchors =
          (
            targetVertexBySourceVertex(firstSourceAnchor),
            targetVertexBySourceVertex(secondSourceAnchor)
          )

        val targetLink: TargetL =
          targetLinkCreator(firstSourceAnchor, secondSourceAnchor, sourceLink)
            .copyFacetsFrom(sourceLink)

        result =
          result.addLink(targetAnchors, targetLink)
      })

      result
    }
  }
}
