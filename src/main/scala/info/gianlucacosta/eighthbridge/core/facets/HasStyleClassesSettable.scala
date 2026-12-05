package info.gianlucacosta.eighthbridge.core.facets

import info.gianlucacosta.helios.facets.TimestampedFacet

trait HasStyleClassesSettable extends TimestampedFacet with HasStyleClasses {
  private var _styleClasses: Set[String] =
    Set()

  override def styleClasses: Set[String] =
    _styleClasses

  def setStyleClasses(styleClasses: Set[String]): this.type =
    if (styleClasses != _styleClasses) {
      val result =
        clone()

      result._styleClasses =
        styleClasses

      result
    } else
      this
}
