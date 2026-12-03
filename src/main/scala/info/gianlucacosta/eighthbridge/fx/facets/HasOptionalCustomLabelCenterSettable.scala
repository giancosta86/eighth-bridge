package info.gianlucacosta.eighthbridge.fx.facets

import info.gianlucacosta.helios.facets.TimestampedFacet
import scalafx.geometry.Point2D

trait HasOptionalCustomLabelCenterSettable extends TimestampedFacet with HasOptionalCustomLabelCenter {
  private var _customLabelCenter: Option[Point2D] =
    None

  override def customLabelCenter: Option[Point2D] =
    _customLabelCenter

  def setCustomLabelCenter(customLabelCenter: Option[Point2D]): this.type =
    if (customLabelCenter != _customLabelCenter) {
      val result =
        clone()

      result._customLabelCenter =
        customLabelCenter

      result
    } else
      this
}
