package info.gianlucacosta.eighthbridge.fx.facets

import info.gianlucacosta.eighthbridge.core.Vertex
import info.gianlucacosta.helios.facets.Facet
import scalafx.geometry.Point2D

trait HasCenter extends Vertex with Facet {
  def center: Point2D
}
