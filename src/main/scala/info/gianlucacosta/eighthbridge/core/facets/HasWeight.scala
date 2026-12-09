package info.gianlucacosta.eighthbridge.core.facets

import info.gianlucacosta.eighthbridge.core.undirected.Edge
import info.gianlucacosta.eighthbridge.core.{Graph, Link, Vertex}
import info.gianlucacosta.helios.facets.Facet
import info.gianlucacosta.helios.mathutils.Numbers

trait HasWeight extends Facet {
  def weight: Weight

  override def toString: String =
    Numbers.smartString(weight)
}

object HasWeight {
  implicit class WeightedIterableExtensions(self: Iterable[HasWeight]) {
    def totalWeight: Weight =
      self
        .toList
        .map(_.weight)
        .sum
  }

  implicit class WeightedGraphExtensions[V <: Vertex, L <: Link with HasWeight](self: Graph[V, L]) {
    //TODO! Use this function, as well as getMaxLinkBetween, all over the algorithms!
    def getMinLinkBetween(source: V, target: V): Option[L] =
      self
        .getLinksBetween(source, target)
        .toList
        .sortBy(_.weight)
        .headOption

    def getMinWeightBetween(source: V, target: V): Weight =
      self
        .getMinLinkBetween(source, target)
        .map(_.weight)
        .getOrElse(Weight.PositiveInfinity)

    def getMaxLinkBetween(source: V, target: V): Option[L] =
      self
        .getLinksBetween(source, target)
        .toList
        .sortBy(_.weight)
        .lastOption

    def getMaxWeightBetween(source: V, target: V): Weight =
      self
        .getMaxLinkBetween(source, target)
        .map(_.weight)
        .getOrElse(Weight.NegativeInfinity)

    def getMinPathLengthBetween(startVertex: V, stopVertex: V): Option[Weight] = {
      if (!self.vertexes.contains(startVertex) || !self.vertexes.contains(stopVertex)) {
        return None
      }

      if (startVertex == stopVertex) {
        return Some(0)
      }

      var shortestPathVertexes: Set[V] =
        Set(startVertex)

      var fringe: Set[V] =
        self.vertexes - startVertex

      var closestShortestPathVertexByVertex: Map[V, V] =
        fringe
          .map(_ -> startVertex)
          .toMap

      var shortestPathLengthByVertex: Map[V, Weight] =
        Map[V, Weight](startVertex -> 0) ++
          fringe.map(vertex =>
            vertex ->
              self
                .getMinWeightBetween(startVertex, vertex)
          )
            .toMap

      while(true) {
        val (nextPathVertex, nextShortestPathLength) =
          fringe.map(vertex =>
            vertex -> shortestPathLengthByVertex(vertex)
          )
            .toList
            .minBy(_._2)

        if (nextPathVertex == stopVertex) {
          return Some(nextShortestPathLength)
        }

        shortestPathVertexes +=
          nextPathVertex

        fringe =
          fringe - nextPathVertex

        fringe.foreach(vertex => {
          val potentialShortestPathLengthForVertex =
            nextShortestPathLength + self.getMinWeightBetween(nextPathVertex, vertex)

          if (potentialShortestPathLengthForVertex < shortestPathLengthByVertex(vertex)) {
            closestShortestPathVertexByVertex +=
              vertex -> nextPathVertex

            shortestPathLengthByVertex +=
              vertex -> potentialShortestPathLengthForVertex
          }
        })
      }

      throw new Exception("This point should never be reached!")
    }
  }

  implicit class WeightedUndirectedGraphExtensions[V <: Vertex, E <: Edge with HasWeight](self: Graph[V, E]) {
    def getPrimSst(startVertex: V): Option[Set[E]] = {
      if (!self.vertexes.contains(startVertex)) {
        return None
      }

      if (self.isolatedVertexes.nonEmpty) {
        return None
      }

      var treeVertexes: Set[V] =
        Set(startVertex)

      var treeEdges: Set[E] =
        Set()

      var fringe: Set[V] =
        self.vertexes - startVertex

      var closestTreeVertexByVertex: Map[V, V] =
        fringe
          .map(_ -> startVertex)
          .toMap

      var minDistanceFromTreeByVertex: Map[V, Weight] =
        fringe
          .map(vertex =>
            vertex ->
              self.getMinWeightBetween(vertex, startVertex)
          )
          .toMap

      while (fringe.nonEmpty) {
        val (nextTreeVertex, nextTreeEdge) =
          fringe
            .map(vertex => {
              val closestTreeVertex =
                closestTreeVertexByVertex(vertex)

              self
                .getMinLinkBetween(vertex, closestTreeVertex)
                .map(vertex -> _)
            })
            .collect {
              case Some((vertex, bestEdge)) =>
                vertex -> bestEdge
            }
            .minBy(_._2.weight)

        treeVertexes +=
          nextTreeVertex

        treeEdges +=
          nextTreeEdge

        fringe -=
          nextTreeVertex

        fringe.foreach(vertex => {
          val minDistanceFromNextTreeVertex =
            self.getMinWeightBetween(vertex, nextTreeVertex)

          if (minDistanceFromNextTreeVertex < minDistanceFromTreeByVertex(vertex)) {
            closestTreeVertexByVertex +=
              vertex -> nextTreeVertex

            minDistanceFromTreeByVertex +=
              vertex -> minDistanceFromNextTreeVertex
          }
        })
      }

      Some(treeEdges)
    }
  }
}
