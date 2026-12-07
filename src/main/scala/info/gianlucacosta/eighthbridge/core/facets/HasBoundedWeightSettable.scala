package info.gianlucacosta.eighthbridge.core.facets

import info.gianlucacosta.eighthbridge.core.{Graph, Link, Vertex}
import info.gianlucacosta.helios.facets.TimestampedFacet
import info.gianlucacosta.helios.mathutils.Numbers

trait HasBoundedWeightSettable extends TimestampedFacet with HasBoundedWeight {
  private var _demand: Weight =
    0

  override def demand: Weight =
    _demand

  private var _weight: Weight =
    _demand

  override def weight: Weight =
    _weight

  private var _capacity: Weight =
    Weight.PositiveInfinity

  override def capacity: Weight =
    _capacity

  def setBoundedWeight(boundedWeight: BoundedWeight): this.type =
    setWeight(
      weight =
        boundedWeight.weight,
      demand =
        boundedWeight.demand,
      capacity =
        boundedWeight.capacity
    )

  def setWeight(
                 weight: Weight = _weight,
                 demand: Weight = _demand,
                 capacity: Weight = _capacity
               ): this.type =
    if (demand != _demand ||
      weight != _weight ||
      capacity != _capacity
    ) {
      require(
        demand <= weight,
        s"It must be demand(${Numbers.smartString(demand)}) <= weight(${Numbers.smartString(weight)})"
      )

      require(
        weight <= capacity,
        s"It must be weight(${Numbers.smartString(weight)}) <= capacity(${Numbers.smartString(capacity)})"
      )

      val result =
        clone()

      result._demand =
        demand

      result._weight =
        weight

      result._capacity =
        capacity

      result
    } else
      this
}


object HasBoundedWeightSettable {
  implicit class MetricGraphExtensions[V <: Vertex, L <: Link with HasBoundedWeightSettable](self: Graph[V, L]) {
    def enforceTriangularity(): (Graph[V, L], Set[WeightChange]) = {
      var resultGraph =
        self

      var weightChanges: Set[WeightChange] =
        Set()

      resultGraph.vertexes.foreach(vi =>
        (resultGraph.vertexes - vi).foreach(vj => {
          resultGraph.getMinLinkBetween(vi, vj).foreach(ij =>
            (resultGraph.vertexes - vi - vj).foreach(vk =>
              resultGraph.getMinLinkBetween(vj, vk).foreach(jk =>
                resultGraph.getMinLinkBetween(vi, vk).foreach(ik =>
                  if (ij.weight + jk.weight < ik.weight) {
                    val newWeight =
                      resultGraph
                        .getMinPathLengthBetween(vi, vk)
                        .get

                    val updatedIk =
                      ik.setWeight(newWeight)

                    val weightChange =
                      WeightChange(updatedIk, ik.weight)

                    resultGraph =
                      resultGraph.updateLink(updatedIk)

                    weightChanges +=
                      weightChange
                  }
                )
              )
            )
          )
        })
      )

      (resultGraph, weightChanges)
    }
  }
}