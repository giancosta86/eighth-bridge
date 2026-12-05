package info.gianlucacosta.eighthbridge.core.facets

import info.gianlucacosta.helios.mathutils.Numbers

trait HasBoundedWeight extends HasWeight {
  def demand: Weight

  def capacity: Weight

  def boundedWeight: BoundedWeight =
    BoundedWeight(
      weight =
        weight,
      demand =
        demand,
      capacity =
        capacity
    )

  override def toString: String =
    if (capacity < Weight.PositiveInfinity)
      s"${Numbers.smartString(weight)};${Numbers.smartString(capacity)}"
    else
      super.toString
}
