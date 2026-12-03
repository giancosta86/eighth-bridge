package info.gianlucacosta.eighthbridge.fx.facets

import info.gianlucacosta.helios.facets.Facet
import scalafx.geometry.Point2D

trait HasOptionalCustomLabelCenter extends Facet {
  def customLabelCenter: Option[Point2D]
}
