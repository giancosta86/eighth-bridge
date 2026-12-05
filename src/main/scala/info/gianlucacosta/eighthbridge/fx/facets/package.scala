package info.gianlucacosta.eighthbridge.fx

import info.gianlucacosta.eighthbridge.core.{Graph, Link, Vertex}
import info.gianlucacosta.helios.facets.SettableFacet._

package object facets {
  //TODO! Move this to EighthBridge's core!
  implicit class GraphExtensions[SourceV <: Vertex, SourceL <: Link](
     self: Graph[SourceV, SourceL]
   ) {
    def mapWithFacetsTo[TargetV <: Vertex, TargetL <: Link](
       targetVertexCreator: (SourceV) => TargetV,
       targetLinkCreator: (SourceV, SourceV, SourceL) => TargetL
     ): Graph[TargetV, TargetL] = {
      var targetGraph: Graph[TargetV, TargetL] = (
        if (self.isDirected)
          Graph.createDirected()
        else
          Graph.createUndirected()
        ).asInstanceOf[Graph[TargetV, TargetL]]

      var targetVertexBySourceVertex: Map[SourceV, TargetV] =
        Map()

      self.vertexes.foreach(sourceVertex => {
        val targetVertex =
          targetVertexCreator(sourceVertex)
            .copyFacetsFrom(sourceVertex)

        targetVertexBySourceVertex +=
          sourceVertex -> targetVertex

        targetGraph =
          targetGraph.addVertex(targetVertex)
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

        targetGraph =
          targetGraph.addLink(targetAnchors, targetLink)
      })

      targetGraph
    }
  }
}
