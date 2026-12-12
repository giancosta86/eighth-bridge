package info.gianlucacosta.eighthbridge.fx.linknodes.labeled

import info.gianlucacosta.eighthbridge.core.bottomright.Point2DExtension
import info.gianlucacosta.eighthbridge.core.facets.HasLabel
import info.gianlucacosta.eighthbridge.fx.facets.{HasHandles, HasOptionalCustomLabelCenterSettable}
import info.gianlucacosta.eighthbridge.fx.linknodes.plain.PlainLinkNode
import info.gianlucacosta.eighthbridge.fx.{Delta2D, GraphCanvas, VisualLink}
import info.gianlucacosta.helios.facets.Facet
import info.gianlucacosta.helios.fx.geometry.Segment
import scalafx.Includes._
import scalafx.beans.binding.Bindings
import scalafx.geometry.Point2D
import info.gianlucacosta.helios.reflection._

class LabeledLinkNode(graphCanvas: GraphCanvas, initialLink: VisualLink with HasLabel with HasOptionalCustomLabelCenterSettable)
  extends PlainLinkNode(graphCanvas, initialLink) {
  override type L <:
    VisualLink with HasLabel with HasOptionalCustomLabelCenterSettable

  private val firstHandlePoint =
    Bindings.createObjectBinding[Option[Point2D]](
      () =>
        link()
          .safeAs[HasHandles]
          .flatMap(
            _
              .handles
              .headOption
              .map(_.center)
          ),

      link
    )

  private val labelAnchorPoint =
    Bindings.createObjectBinding[Point2D](
      () => {
        val sourcePoint =
          sourceVertexNode.vertex().center

        val targetPoint =
          firstHandlePoint().getOrElse {
            targetVertexNode.vertex().center
          }

        Segment(sourcePoint, targetPoint)
          .center
      },

      sourceVertexNode.vertex,
      firstHandlePoint,
      targetVertexNode.vertex
    )

  private val label =
    new LinkLabel(
      initialCenter =
        initialLink
          .customLabelCenter
          .getOrElse(labelAnchorPoint()),
      onDrag =
        handleDragOnLabel,
      onSecondaryDoubleClick =
        handleSecondaryDoubleClickOnLabel
    ) {
      text <==
        Bindings.createStringBinding(
          () =>
            link().label,

          link
        )

      center <==
        Bindings.createObjectBinding[Point2D](
          () =>
            link()
              .customLabelCenter
              .getOrElse(labelAnchorPoint()),

          link,
          labelAnchorPoint
        )
    }


  private val labelConnector = {
    new LabelConnector {
      startX <==
        Bindings.createDoubleBinding(
          () =>
            labelAnchorPoint().x,

          labelAnchorPoint
        )

      startY <==
        Bindings.createDoubleBinding(
          () =>
            labelAnchorPoint().y,

          labelAnchorPoint
        )

      endX <==
        Bindings.createDoubleBinding(
          () =>
            label.center().x,

          label.center
        )

      endY <==
        Bindings.createDoubleBinding(
          () =>
            label.center().y,

          label.center
        )

      visible <==
        Bindings.createBooleanBinding(
          () =>
            LabeledLinkNode.this.hover() && link().customLabelCenter.isDefined,

          LabeledLinkNode.this.hover,
          link
        )
    }
  }

  children.add(labelConnector)
  children.add(label)

  private def handleDragOnLabel(delta: Delta2D): Unit = {
    val actualCenter: Point2D =
      link()
        .customLabelCenter
        .getOrElse(labelAnchorPoint())

    controller.dragLinkLabel(link(), actualCenter, delta)
  }

  private def handleSecondaryDoubleClickOnLabel(): Unit = {
    controller.resetLinkLabelCenter(link())
  }

  override def bottomRight: Point2D =
    label.bottomRight
      .mergeToBottomRight(super.bottomRight)
}
