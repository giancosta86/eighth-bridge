package info.gianlucacosta.eighthbridge.fx

import info.gianlucacosta.eighthbridge.core.Vertex
import info.gianlucacosta.eighthbridge.fx.facets.HasCenter
import info.gianlucacosta.helios.facets.TimestampedPrototype

trait VisualVertex extends TimestampedPrototype
  with Vertex
  with HasCenter
