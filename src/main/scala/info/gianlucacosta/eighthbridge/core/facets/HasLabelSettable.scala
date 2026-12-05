package info.gianlucacosta.eighthbridge.core.facets

import info.gianlucacosta.helios.facets.TimestampedFacet

trait HasLabelSettable extends TimestampedFacet with HasLabel {
  private var _label: String =
    ""

  override def label: String =
    _label

  def setLabel(label: String): this.type =
    if (label != _label) {
      val result =
        clone()

      result._label =
        label

      result
    } else
      this
}
