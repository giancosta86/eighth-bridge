package info.gianlucacosta.eighthbridge.core

import info.gianlucacosta.eighthbridge.core.entities.IntBasedEntity

trait Link extends IntBasedEntity

object Link {
  implicit class LinkExtensions[L <: Link](self: L) {
    def toAnchorString(graph: Graph[_ <: Vertex, L]): String =
        graph
          .getAnchors(self)
          .get
          .toString
  }

  implicit class LinkIterableExtensions[L <: Link](self: Iterable[L]) {
    def toAnchorStrings(graph: Graph[_ <: Vertex, L]): Iterable[String] =
      self
        .map(_.toAnchorString(graph))
  }
}


