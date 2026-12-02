package info.gianlucacosta.eighthbridge.fx.controllers.primitive

import info.gianlucacosta.eighthbridge.fx.{GraphCanvasController, VisualVertex}

trait SingleLink extends GraphCanvasController {
  override def addLink(sourceVertex: VisualVertex, targetVertex: VisualVertex): Unit =
    if (graph.getLinksBetween(sourceVertex, targetVertex).isEmpty) {
      super.addLink(sourceVertex, targetVertex)
    }
}