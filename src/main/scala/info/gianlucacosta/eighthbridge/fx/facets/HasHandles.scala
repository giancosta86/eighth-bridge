package info.gianlucacosta.eighthbridge.fx.facets

import info.gianlucacosta.eighthbridge.core.Link
import info.gianlucacosta.eighthbridge.fx.LinkHandle
import info.gianlucacosta.helios.facets.Facet

trait HasHandles extends Link with Facet {
  def handles: List[LinkHandle]
}
