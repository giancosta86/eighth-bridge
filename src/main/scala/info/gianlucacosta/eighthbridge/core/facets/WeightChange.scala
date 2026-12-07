package info.gianlucacosta.eighthbridge.core.facets

import info.gianlucacosta.eighthbridge.core.{Graph, Link, Vertex}
import info.gianlucacosta.helios.mathutils.Numbers

case class WeightChange(
                                                   link: Link with HasWeight,
                                                   previousWeight: Weight
                                                 ) {
  override def toString: String =
    s"${Numbers.smartString(previousWeight)} -> ${Numbers.smartString(link.weight)}"
}
