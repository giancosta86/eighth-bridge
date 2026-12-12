package info.gianlucacosta.eighthbridge.core

import info.gianlucacosta.eighthbridge.core.directed.{Arc, DirectedAnchors}
import info.gianlucacosta.eighthbridge.core.facets.TimestampedGraphDiff
import info.gianlucacosta.eighthbridge.core.undirected.{Edge, UndirectedAnchors, UnionFind}
import info.gianlucacosta.helios.collections.MapUtils._
import info.gianlucacosta.helios.facets.HasTimestamp

import scala.annotation.tailrec
import scala.language.implicitConversions

sealed abstract class Graph[
  V <: Vertex,
  L <: Link
] protected (
   val vertexes: Set[V],
   val linksByAnchors: Map[Anchors[V], Set[L]],
   anchorsCreator: (V, V) => Anchors[V]
 ) {
  val isDirected: Boolean

  @transient
  lazy val vertexesById: Map[Vertex#Id, V] =
    vertexes
      .map(vertex =>
        vertex.id -> vertex
      )
      .toMap

  def getVertexById(id: Vertex#Id): Option[V] =
    vertexesById.get(id)

  @transient
  lazy val isEmpty: Boolean =
    vertexes.isEmpty

  @transient
  lazy val nonEmpty: Boolean =
    vertexes.nonEmpty

  protected def copy(
                  updatedVertexes: Set[V] =
                    vertexes,
                  updatedLinksByAnchors: Map[Anchors[V], Set[L]] =
                    linksByAnchors
                  ): Graph[V, L]

  def addVertexes(vertexesToAdd: Set[V]): Graph[V, L] =
    copy(
      updatedVertexes =
        vertexes ++ vertexesToAdd
    )

  def addVertexes(vertexesToAdd: V*): Graph[V, L] =
    addVertexes(vertexesToAdd.toSet)

  def addVertex(vertexToAdd: V): Graph[V, L] =
    copy(
      updatedVertexes =
        vertexes + vertexToAdd
    )

  def updateVertex(updatedVertex: V): Graph[V, L] =
    copy(
      updatedVertexes =
        vertexes.update(updatedVertex),
      updatedLinksByAnchors =
        linksByAnchors.map {
          case (anchors, links) =>
            anchors.update(updatedVertex) -> links
        }
    )

  def updateVertexes(updatedVertexes: Set[V]): Graph[V, L] =
    updatedVertexes.foldLeft(this)((cumulatedGraph, vertex) =>
      cumulatedGraph.updateVertex(vertex)
    )

  def updateVertexes(updatedVertexes: V*): Graph[V, L] =
    updateVertexes(updatedVertexes.toSet)

  def removeVertexes(vertexesToRemove: Set[V]): Graph[V, L] =
    copy(
      updatedVertexes =
        vertexes -- vertexesToRemove,
      updatedLinksByAnchors =
        linksByAnchors.filterKeys(anchors =>
          (anchors.toSet & vertexesToRemove).isEmpty
        )
    )

  def removeVertexes(vertexesToRemove: V*): Graph[V, L] =
    removeVertexes(vertexesToRemove.toSet)

  def removeVertex(vertexToRemove: V): Graph[V, L] =
    removeVertexes(Set(vertexToRemove))

  @transient
  lazy val links: Set[L] =
    linksByAnchors
      .flatMap(_._2)
      .toSet

  @transient
  lazy val linksById: Map[Link#Id, L] =
    links
      .map(link =>
        link.id -> link
      )
      .toMap

  def getLinkById(id: Link#Id): Option[L] =
    linksById.get(id)

  def getLinksBetween(anchors: Anchors[V]): Set[L] =
    linksByAnchors.getOrElse(
      anchors,
      Set()
    )

  def getLinksBetween(firstAnchor: V, secondAnchor: V): Set[L] = {
    val anchors =
      anchorsCreator(firstAnchor, secondAnchor)

    getLinksBetween(anchors)
  }

  def getLinksBetween(anchors: (V, V)): Set[L] =
    getLinksBetween(anchors._1, anchors._2)

  def getAnchorPair(link: L): Option[(V, V)] =
    anchorsByLink
      .get(link)
      .map(_.toPair)

  @transient
  lazy val anchorsByLink: Map[L, Anchors[V]] =
    linksByAnchors
      .flatMap { case (anchors, edges) =>
        edges.map(_ -> anchors)
      }

  def getAnchors(link: L): Option[Anchors[V]] =
    anchorsByLink.get(link)

  def addLink(anchors: Anchors[V], link: L): Graph[V, L] =
    if (anchors.toSet.subsetOf(vertexes))
      copy(
        updatedLinksByAnchors =
          linksByAnchors.safeAdd(anchors -> link)
      )
    else
      this

  def addLink(firstAnchor: V, secondAnchor: V, linkToAdd: L): Graph[V, L] = {
    val anchors =
      anchorsCreator(firstAnchor, secondAnchor)

    addLink(anchors, linkToAdd)
  }

  def addLink(anchorPair: (V, V), linkToAdd: L): Graph[V, L] = {
    val anchors =
      anchorsCreator(
        anchorPair._1,
        anchorPair._2
      )

    addLink(anchors, linkToAdd)
  }

  def updateLink(updatedLink: L): Graph[V, L] =
    copy(
      updatedLinksByAnchors =
        linksByAnchors.mapValues(
          _.update(updatedLink)
        )
    )

  def updateLinks(updatedLinks: Set[L]): Graph[V, L] =
    updatedLinks.foldLeft(this)((cumulatedGraph, link) =>
        cumulatedGraph.updateLink(link)
      )

  def updateLinks(updatedLinks: L*): Graph[V, L] =
    updateLinks(updatedLinks.toSet)

  def removeLinks(linksToRemove: Set[L]): Graph[V, L] =
    copy(
      updatedLinksByAnchors =
        linksByAnchors
          .mapValues(
            _ -- linksToRemove
          )
          .filter { case (_, links) =>
            links.nonEmpty
          }
    )

  def removeLinks(linksToRemove: L*): Graph[V, L] =
    removeLinks(linksToRemove.toSet)

  def removeLink(linkToRemove: L): Graph[V, L] =
    removeLinks(Set(linkToRemove))

  @transient
  lazy val neighborsByVertex: Map[V, Set[V]] =
    linksByAnchors
      .keys
      .flatMap(anchors => {
        val vertexPair =
          anchors.toPair

        Set(
          vertexPair,
          vertexPair.swap
        )
      })
      .groupBy {
        case (first, _) =>
          first
      }
      .mapValues(
        _.map {
            case (_, second) =>
              second
          }
          .toSet
      )

  def getNeighbors(vertex: V): Set[V] =
    neighborsByVertex.getOrElse(
      vertex,
      Set()
    )

  @transient
  lazy val connectedVertexes: Set[V] =
    neighborsByVertex.keySet

  @transient
  lazy val isolatedVertexes: Set[V] =
    vertexes -- connectedVertexes

  @transient
  lazy val connectedLinksByVertex: Map[V, Set[L]] =
    linksByAnchors
      .toList
      .flatMap {
        case (anchors, link) =>
          val vertexPair =
            anchors.toPair

          Set(
            vertexPair._1 -> link,
            vertexPair._2 -> link
          )
      }
      .groupBy(_._1)
      .mapValues(
        _
          .flatMap(_._2)
          .toSet
      )

  def getConnectedLinks(vertex: V): Set[L] =
    connectedLinksByVertex.getOrElse(
      vertex,
      Set()
    )

  override def equals(obj: Any): Boolean = {
    obj match {
      case other: AnyRef =>
        eq(other)

      case _ =>
        false
    }
  }

  override def hashCode(): Int =
    System.identityHashCode(this)

  override def toString: String =
    s"<V: ${vertexes.size}; L: ${links.size}>"
}

object Graph {
  implicit def autoUpcast[
    ParentVertex <: Vertex,
    ParentLink <: Link,
    ChildVertex <: ParentVertex,
    ChildLink <: ParentLink](
       self: Graph[ChildVertex, ChildLink]
   ): Graph[ParentVertex, ParentLink] =
    self.asInstanceOf[Graph[ParentVertex, ParentLink]]

  implicit def autocastToUndirectedGraph[V <: Vertex, E <: Edge](graph: Graph[V, E]): UndirectedGraph[V, E] =
    graph.asInstanceOf[UndirectedGraph[V, E]]

  implicit def autocastToDirectedGraph[V <: Vertex, A <: Arc](graph: Graph[V, A]): DirectedGraph[V, A] =
    graph.asInstanceOf[DirectedGraph[V, A]]

  implicit class GraphExtensions[V <: Vertex, L <: Link](self: Graph[V, L]) {
    def downcast[ChildVertex <: V, ChildLink <: L]: Graph[ChildVertex, ChildLink] =
      self.asInstanceOf[Graph[ChildVertex, ChildLink]]
  }

  implicit class TimestampedGraphExtensions[
    V <: Vertex with HasTimestamp,
    L <: Link with HasTimestamp](
                                  self: Graph[V, L]
                                ) {
    def getDiffSince(referenceGraph: Graph[V, L]): TimestampedGraphDiff[V, L] = {
      val addedVertexes =
        self.vertexes -- referenceGraph.vertexes

      val addedLinks =
        self.links -- referenceGraph.links

      val removedVertexes =
        referenceGraph.vertexes -- self.vertexes

      val removedLinks =
        referenceGraph.links -- self.links

      val keptVertexes =
        self.vertexes -- addedVertexes

      val updatedVertexes =
        keptVertexes
          .filter(vertex => {
            val referenceVertex =
              referenceGraph.vertexesById(vertex.id)

            vertex.isNewerThan(referenceVertex)
          })

      val keptLinks =
        self.links -- addedLinks

      val updatedLinks =
        keptLinks
          .filter(link => {
            val referenceLink =
              referenceGraph.linksById(link.id)

            link.isNewerThan(referenceLink)
          })

      TimestampedGraphDiff(
        updatedVertexes =
          updatedVertexes,

        updatedLinks =
          updatedLinks,

        addedVertexes =
          addedVertexes,

        addedLinks =
          addedLinks,

        removedVertexes =
          removedVertexes,

        removedLinks =
          removedLinks
      )
    }
  }
}

object UndirectedGraph {
  implicit def autoUpcast[
    ParentVertex <: Vertex,
    ParentEdge <: Edge,
    ChildVertex <: ParentVertex,
    ChildEdge <: ParentEdge](
                              self: UndirectedGraph[ChildVertex, ChildEdge]
                            ): UndirectedGraph[ParentVertex, ParentEdge] =
    self.asInstanceOf[UndirectedGraph[ParentVertex, ParentEdge]]

  implicit class UndirectedGraphExtensions[V <: Vertex, E <: Edge](self: UndirectedGraph[V, E]) {
    def downcast[ChildVertex <: V, ChildEdge <: E]: UndirectedGraph[ChildVertex, ChildEdge] =
      self.asInstanceOf[UndirectedGraph[ChildVertex, ChildEdge]]
  }
}

class UndirectedGraph[V <: Vertex, E <: Edge] protected (
                                                     vertexes: Set[V],
                                                     edgesByAnchors: Map[Anchors[V], Set[E]]
                                                     ) extends Graph[V, E](
  vertexes =
    vertexes,
  linksByAnchors =
    edgesByAnchors,
  anchorsCreator =
    (one, another) =>
      new UndirectedAnchors(one, another)
) {
  def this() =
    this(
      vertexes =
        Set[V](),
      edgesByAnchors =
        Map[Anchors[V], Set[E]]()
    )
  override val isDirected: Boolean =
    false

  override protected def copy(updatedVertexes: Set[V], updatedLinksByAnchors: Map[Anchors[V], Set[E]]): Graph[V, E] =
    new UndirectedGraph(
      vertexes =
        updatedVertexes,
      updatedLinksByAnchors
    )

  @transient
  lazy val isCyclic: Boolean = {
    var unionFind =
      new UnionFind[V, E](this)

    links
      .view
      .takeWhile(_ =>
        !unionFind.hasCycles
      )
      .foreach(link =>
        unionFind =
          unionFind.add(link)
      )

    unionFind.hasCycles
  }

  @transient
  lazy val isComplete: Boolean =
    vertexes
      .forall(
        getNeighbors(_).size == vertexes.size - 1
      )
}

object DirectedGraph {
  implicit def autoUpcast[
    ParentVertex <: Vertex,
    ParentArc <: Arc,
    ChildVertex <: ParentVertex,
    ChildArc <: ParentArc](
                              self: DirectedGraph[ChildVertex, ChildArc]
                            ): DirectedGraph[ParentVertex, ParentArc] =
    self.asInstanceOf[DirectedGraph[ParentVertex, ParentArc]]

  implicit class DirectedGraphExtensions[V <: Vertex, A <: Arc](self: DirectedGraph[V, A]) {
    def downcast[ChildVertex <: V, ChildArc <: A]: DirectedGraph[ChildVertex, ChildArc] =
      self.asInstanceOf[DirectedGraph[ChildVertex, ChildArc]]
  }
}

class DirectedGraph[V <: Vertex, A <: Arc] protected (
                                            vertexes: Set[V],
                                            arcsByAnchors: Map[Anchors[V], Set[A]]
                                          )
extends Graph[V, A](
  vertexes =
    vertexes,
  linksByAnchors =
    arcsByAnchors,
  anchorsCreator =
    (source, target) =>
      new DirectedAnchors(source, target)
) {
  def this() =
    this(
      vertexes =
        Set[V](),
      arcsByAnchors =
        Map[Anchors[V], Set[A]]()
    )

  override val isDirected: Boolean =
    true

  override protected def copy(updatedVertexes: Set[V], updatedLinksByAnchors: Map[Anchors[V], Set[A]]): Graph[V, A] =
    new DirectedGraph(
      vertexes =
        updatedVertexes,
      arcsByAnchors =
        updatedLinksByAnchors
    )

  @transient
  lazy val successorsByVertex: Map[V, Set[V]] =
    linksByAnchors
      .keySet
      .groupBy(_.first)
      .mapValues(
        _.map(_.second)
      )

  /**
   * Returns the set of vertexes that are target of any link exiting the given vertex.
   */
  def getSuccessors(vertex: V): Set[V] =
    successorsByVertex.getOrElse(
      vertex,
      Set()
    )

  @transient
  lazy val exitingLinksByVertex: Map[V, Set[A]] =
    linksByAnchors
      .groupBy { case (anchors, _) =>
        anchors.first
      }
      .mapValues(
        _.flatMap({
            case (_, links) => links
          })
          .toSet
      )

  /**
   * Returns the set of links whose source is the given vertex.
   */
  def getExitingLinks(vertex: V): Set[A] =
    exitingLinksByVertex.getOrElse(
      vertex,
      Set()
    )

  @transient
  lazy val predecessorsByVertex: Map[V, Set[V]] =
    linksByAnchors
      .keySet
      .groupBy(_.second)
      .mapValues(
        _.map(_.first)
      )

  /**
   * Returns the set of vertexes that are source of any link entering the given vertex.
   */
  def getPredecessors(vertex: V): Set[V] =
    predecessorsByVertex.getOrElse(
      vertex,
      Set()
    )

  @transient
  lazy val enteringLinksByVertex: Map[V, Set[A]] =
    linksByAnchors
      .view
      .groupBy { case (anchors, _) =>
        anchors.second
      }
      .mapValues(
        _.flatMap({
            case (_, links) => links
          })
          .toSet
      )

  /**
   * Returns the set of links whose target is the given vertex.
   */
  def getEnteringLinks(vertex: V): Set[A] =
    enteringLinksByVertex.getOrElse(
      vertex,
      Set()
    )

  /**
   * The vertexes having no entering links
   */
  @transient
  lazy val rootVertexes: Set[V] =
    vertexes -- enteringLinksByVertex.keySet

  /**
   * The vertexes having no exiting links
   */
  @transient
  lazy val leafVertexes: Set[V] =
    vertexes -- exitingLinksByVertex.keySet


  /**
   * Takes an initial value and applies the given <b>VertexFoldProcessor</b> to every vertex
   * in the graph, starting from the root vertexes, with the following rules:
   *
   * <ul>
   * <li>Each node will be processed <b>only</b> if all of its <i>predecessors</i> have been processed</li>
   *
   * <li>Any cycle in the graph will immediately return None</li>
   * </ul>
   */
  def fold[T](initialValue: T)(vertexFoldProcessor: (T, V) => T): Option[T] = {
    /*
     * At the beginning of the algorithm, no vertex has been processed;
     * consequently, the fringe - i.e., the buffer of vertexes to process -
     * coincides with the root vertexes, having no predecessors by definition.
     */
    fold(
      cumulatedResult =
        initialValue,
      vertexFoldProcessor =
        vertexFoldProcessor,
      processedVertexes =
        Set(),
      fringe =
        rootVertexes.toList
    )
  }

  @tailrec
  private def fold[T](
                       cumulatedResult: T,
                       vertexFoldProcessor: (T, V) => T,
                       processedVertexes: Set[V],
                       fringe: List[V]
                     ): Option[T] = {
    fringe match {
      /*
       * If the fringe contains at least one vertex to consider, the algorithm can go on.
       */
      case currentVertex :: fringeTail =>
        val currentPredecessors =
          getPredecessors(currentVertex)

        /*
         * If all the predecessors of the current vertex have already been explored,
         * such vertex conceptually behaves now like a root vertex and can be processed.
         */
        if (currentPredecessors.subsetOf(processedVertexes)) {
          val newCumulatedValue =
            vertexFoldProcessor(
              cumulatedResult,
              currentVertex
            )

          val currentSuccessors =
            getSuccessors(currentVertex)

          /*
           * The next step can occur, remembering that the current vertex has been processed
           * in particular, the fringe tail, after losing the current node,
           * can now include all the node's successors, except the ones already in the fringe.
           */
          fold(
            cumulatedResult =
              newCumulatedValue,
            vertexFoldProcessor =
              vertexFoldProcessor,
            processedVertexes =
              processedVertexes + currentVertex,
            fringe =
              (fringeTail ++ currentSuccessors).distinct
          )
        } else {
          /*
           * If the current vertex has at least a predecessor that was not already explored,
           * which is the case when a vertex is the target of links from 2 or more distinct sources,
           * it must be removed from the fringe: it will be re-added later, after processing
           * one of its predecessors, as seen in the tail call above - provided the graph has no cycles.
           */
          fold(
            cumulatedResult =
              cumulatedResult,
            vertexFoldProcessor =
              vertexFoldProcessor,
            processedVertexes =
              processedVertexes,
            fringe =
              fringeTail
          )
        }

        /*
         * When the fringe is empty, there are no more vertexes that can be considered.
         */
      case Nil =>
        /*
         * If all the vertexes in the graph have been explored, the algorithm has succeeded;
         * otherwise, it means that we are stuck in a cycle.
         */
        if (processedVertexes.size == vertexes.size)
          Some(cumulatedResult)
        else
          None
    }
  }

  @transient
  lazy val isCyclic: Boolean =
    fold[Unit](())(
      (_, _) => ()
    )
      .isEmpty
}