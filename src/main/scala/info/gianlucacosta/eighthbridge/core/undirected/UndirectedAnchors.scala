package info.gianlucacosta.eighthbridge.core.undirected

import info.gianlucacosta.eighthbridge.core.facets.HasName
import info.gianlucacosta.eighthbridge.core.facets.HasName.NamedPairExtensions
import info.gianlucacosta.eighthbridge.core.{Anchors, Vertex}
import info.gianlucacosta.helios.facets.Facet
import info.gianlucacosta.helios.reflection._

class UndirectedAnchors[V <: Vertex](oneVertex: V, anotherVertex: V)
  extends Anchors[V](oneVertex, anotherVertex) {

  override def update(updatedVertex: V): this.type =
    new UndirectedAnchors[V](
      oneVertex =
        oneVertex.update(updatedVertex),

      anotherVertex =
        anotherVertex.update(updatedVertex)
    )
      .asInstanceOf[this.type]

  override protected def actualEquals(other: Anchors[V]): Boolean =
    toSet == other.toSet

  override def toString: String = {
    oneVertex.safeAs[HasName].flatMap(oneVertexNamed =>
      anotherVertex.safeAs[HasName].map(anotherVertexNamed =>
        (oneVertexNamed, anotherVertexNamed)
          .sortedNamePair
      )
    ).getOrElse(
      toPair
    )
      .toString()
  }
}