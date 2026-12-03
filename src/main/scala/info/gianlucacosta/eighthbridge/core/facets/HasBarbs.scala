package info.gianlucacosta.eighthbridge.core.facets

import info.gianlucacosta.eighthbridge.core.Link
import info.gianlucacosta.helios.facets.Facet

trait HasBarbs extends Link with Facet {
  def barbs: Barbs
}
