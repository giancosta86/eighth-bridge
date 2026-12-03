package info.gianlucacosta.eighthbridge.fx.facets

import info.gianlucacosta.helios.facets.Facet
import scalafx.geometry.Dimension2D

trait HasDimension extends Facet {
  def dimension: Dimension2D
}
