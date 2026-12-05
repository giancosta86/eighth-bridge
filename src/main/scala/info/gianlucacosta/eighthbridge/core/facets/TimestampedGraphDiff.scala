package info.gianlucacosta.eighthbridge.core.facets

import info.gianlucacosta.eighthbridge.core.{Graph, Link, Vertex}
import info.gianlucacosta.helios.facets.HasTimestamp

case class TimestampedGraphDiff[V <: Vertex with HasTimestamp, L <: Link with HasTimestamp](
                                                                                             updatedVertexes: Set[V],
                                                                                             updatedLinks: Set[L],
                                                                                             addedVertexes: Set[V],
                                                                                             addedLinks: Set[L],
                                                                                             removedVertexes: Set[V],
                                                                                             removedLinks: Set[L]
                                                                                           ) {
  def isEmpty: Boolean =
    updatedVertexes.isEmpty &&
      updatedLinks.isEmpty &&
      addedVertexes.isEmpty &&
      addedLinks.isEmpty &&
      removedVertexes.isEmpty &&
      removedLinks.isEmpty

  def nonEmpty: Boolean =
    !isEmpty

  override def toString: String =
    s"~(${updatedVertexes.size}; ${updatedLinks.size}) +(${addedVertexes.size}; ${addedLinks.size}) -(${removedVertexes.size}; ${removedLinks.size})"
}

object TimestampedGraphDiff {
  def forSingleGraph[
    V <: Vertex
      with HasTimestamp,
    L <: Link
      with HasTimestamp
  ](graph: Graph[V, L]):
  TimestampedGraphDiff[V, L] =
    TimestampedGraphDiff(
      updatedVertexes =
        Set(),
      updatedLinks =
        Set(),
      addedVertexes =
        graph.vertexes,
      addedLinks =
        graph.links,
      removedVertexes =
        Set(),
      removedLinks =
        Set()
    )
}