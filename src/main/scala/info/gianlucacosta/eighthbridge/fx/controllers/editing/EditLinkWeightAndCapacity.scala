package info.gianlucacosta.eighthbridge.fx.controllers.editing

import info.gianlucacosta.eighthbridge.core.facets.{HasWeightBoundedSettable, Weight}
import info.gianlucacosta.eighthbridge.fx.VisualLink
import info.gianlucacosta.eighthbridge.fx.controllers.primitive.EditLink
import info.gianlucacosta.helios.fx.dialogs.InputDialogs

trait EditLinkWeightAndCapacity extends EditLink {
  override type L <:
    VisualLink with HasWeightBoundedSettable

  def minValueForCapacity: Weight =
    0

  def maxValueForCapacity: Weight =
    Weight.MaxValue

  protected val enforceLimitedCapacity: Boolean

  private def askForNewCapacity(link: L): Option[Weight] =
    InputDialogs.askForDouble(
      message = "Capacity:",
      initialValue = link.capacity,
      minValue = minValueForCapacity,
      maxValue = maxValueForCapacity,
      header = "Edit link..."
    )

  override protected def doEditLink(link: L): Option[L] = {
    val updatedCapacity: Option[Weight] =
      if (enforceLimitedCapacity)
        askForNewCapacity(link)
      else {
        InputDialogs.askYesNoCancel(
          message =
            "Should the link have limited capacity?",
          header =
            "Edit link..."
        ).flatMap(limitedCapacityRequested =>
          if (limitedCapacityRequested) {
            askForNewCapacity(link)
          } else
            Some(Weight.PositiveInfinity)
        )
      }

    updatedCapacity
      .flatMap(newCapacity => {
        InputDialogs.askForDouble(
            message = "Weight:",
            initialValue = link.weight,
            minValue = link.demand,
            maxValue = newCapacity,
            header = "Edit link..."
          )
          .map(newWeight =>
            link.setWeight(
              weight =
                newWeight,
              capacity =
                newCapacity
            )
          )
      })
  }
}
