package info.gianlucacosta.eighthbridge.core.facets

import info.gianlucacosta.helios.facets.Facet

trait HasStyleClasses extends Facet {
  def styleClasses: Set[String]
}
